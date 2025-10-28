package com.ghostprint.ui.service

import com.ghostprint.ui.data.LogEvent
import com.ghostprint.ui.data.LogEventDao
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import java.util.ArrayDeque
import java.util.concurrent.atomic.AtomicInteger

/**
 * LogPipeline batches LogEvent inserts to reduce DB I/O pressure.
 * - Maintains a ring buffer for in‑memory snapshotting.
 * - Uses a channel to queue events for background persistence.
 */
object LogPipeline {
    private const val RING_SIZE = 2048
    private val ring = ArrayDeque<LogEvent>(RING_SIZE)
    private val ringSize = AtomicInteger(0)

    // Channel for DB writes (large buffer to avoid backpressure)
    private val dbChannel = Channel<LogEvent>(capacity = 8192)

    // Dedicated IO scope
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun start(daoProvider: () -> LogEventDao) {
        scope.launch {
            val dao = daoProvider()
            val batch = mutableListOf<LogEvent>()

            while (isActive) {
                // Block until at least one event is available
                val first = dbChannel.receive()
                batch.clear()
                batch.add(first)

                // Try to drain up to 499 more within 100ms
                withTimeoutOrNull(100) {
                    repeat(499) {
                        val item = dbChannel.tryReceive().getOrNull() ?: return@repeat
                        batch.add(item)
                    }
                }

                // Persist batch
                try {
                    dao.insertAll(batch)
                } catch (t: Throwable) {
                    // Log or handle DB errors gracefully
                    t.printStackTrace()
                }
            }
        }
    }

    fun stop() {
        scope.cancel()
        if (!dbChannel.isClosedForSend) {
            dbChannel.close()
        }
    }

    fun enqueue(event: LogEvent) {
        // Maintain in‑memory ring buffer
        synchronized(ring) {
            if (ringSize.get() >= RING_SIZE) {
                ring.removeFirst()
                ringSize.decrementAndGet()
            }
            ring.addLast(event)
            ringSize.incrementAndGet()
        }

        // Dispatch to any live stream observers
        LogStream.dispatch(event)

        // Queue for DB persistence (non‑blocking)
        dbChannel.trySend(event)
    }

    fun snapshot(): List<LogEvent> {
        synchronized(ring) {
            return ring.toList().asReversed()
        }
    }
}