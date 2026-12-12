package io.github.junkmaster.app.scan

import io.github.junkmaster.app.AppServices
import io.github.junkmaster.app.ui.AppSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Escaneo a nivel de app: sigue vivo aunque la pantalla se destruya; la pantalla solo se reconecta. */
object ScanRunner {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _progress = MutableStateFlow(ScanProgress("", 0, 0, 0, false))
    val progress: StateFlow<ScanProgress> = _progress

    private val _done = MutableStateFlow(false)
    val done: StateFlow<Boolean> = _done

    @Volatile var running: Boolean = false

    @Volatile private var session: ScanSession? = null

    /** Arranca solo si no hay un escaneo en curso ni uno terminado sin consumir. */
    @Synchronized
    fun startIfIdle() {
        if (running || _done.value) return
        val current = ScanSession()
        session = current
        running = true
        ScanActivity.visited = 0L
        ScanActivity.cancelled = false
        AppServices.startScanService()
        scope.launch {
            try {
                val result = ScannerEngine(AppServices.sources()).scan(current) { p ->
                    _progress.value = p
                }
                AppSession.scanResult = result
                if (!result.cancelled) runCatching { ResultStore.save(result) }
                AppServices.writeLastScan(result)
                _progress.value = _progress.value.copy(percent = 100, cancelled = result.cancelled)
            } catch (t: Throwable) {
                if (AppSession.scanResult == null) AppSession.scanResult = io.github.junkmaster.app.scan.ScanResult.empty()
                _progress.value = _progress.value.copy(cancelled = true)
            } finally {
                running = false
                _done.value = true
                AppServices.stopScanService()
            }
        }
    }

    fun cancel() {
        session?.cancel()
        ScanActivity.cancelled = true
        _progress.value = _progress.value.copy(cancelled = true)
    }

    /** Llamar al iniciar un escaneo NUEVO desde Inicio (no hace nada si hay uno en curso). */
    @Synchronized
    fun resetIfFinished() {
        if (running) return
        _done.value = false
        _progress.value = ScanProgress("", 0, 0, 0, false)
    }
}
