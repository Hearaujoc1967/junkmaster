package io.github.junkmaster.app.scan

/** Latido del escaneo: lo incrementa el hilo que trabaja; la UI solo lo lee. */
object ScanActivity {
    @Volatile var visited: Long = 0L
    @Volatile var cancelled: Boolean = false
    @Volatile var lastBeatMs: Long = 0L
}
