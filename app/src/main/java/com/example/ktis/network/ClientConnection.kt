package com.example.ktis.network

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.Socket


/*
 * ============================================================
 * ClientConnection
 * ============================================================
 *
 * یه اتصال socket.
 *
 * هم Host ازش استفاده می‌کنه (برای هر کلاینت) هم
 * Client (برای اتصال به Host).
 *
 * خوندن و نوشتن توی coroutine های جدا انجام می‌شه.
 */
class ClientConnection(
    private val socket: Socket,
    private val scope: CoroutineScope,
    private val onMessage: (String) -> Unit,
    private val onClosed: () -> Unit = {}
) {

    private val reader: BufferedReader =
        BufferedReader(
            InputStreamReader(socket.getInputStream())
        )

    private val writer: BufferedWriter =
        BufferedWriter(
            OutputStreamWriter(socket.getOutputStream())
        )

    private var readJob: Job? = null

    private val writeLock = Any()

    /*
     * شروع خوندن از socket.
     */
    fun start() {

        readJob = scope.launch(Dispatchers.IO) {

            try {

                val buffer = CharArray(4096)

                while (isActive && !socket.isClosed) {

                    val line = reader.readLine()
                        ?: break

                    if (line.isNotEmpty()) {
                        withContext(Dispatchers.Main) {
                            onMessage(line)
                        }
                    }
                }

            } catch (_: Exception) {

                // اتصال قطع شد

            } finally {

                close()

                withContext(Dispatchers.Main) {
                    onClosed()
                }
            }
        }
    }

    /*
     * فرستادن یه پیام.
     *
     * writeLock برای جلوگیری از تداخل چند رشته‌ایه.
     */
    fun send(message: String) {

        scope.launch(Dispatchers.IO) {

            try {

                synchronized(writeLock) {
                    writer.write(message)
                    writer.newLine()
                    writer.flush()
                }

            } catch (_: Exception) {

                close()
            }
        }
    }

    /*
     * بستن اتصال.
     */
    fun close() {

        readJob?.cancel()

        try {
            socket.close()
        } catch (_: Exception) {
        }
    }

    fun isClosed(): Boolean {
        return socket.isClosed
    }
}