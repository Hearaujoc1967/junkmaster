package io.github.junkmaster.app.ui.scan

import androidx.lifecycle.ViewModel
import io.github.junkmaster.app.scan.ScanProgress
import io.github.junkmaster.app.scan.ScanRunner
import kotlinx.coroutines.flow.StateFlow

/** La pantalla solo se conecta a ScanRunner: salir y volver no reinicia el escaneo. */
class ScanProgressViewModel : ViewModel() {

    val progress: StateFlow<ScanProgress> = ScanRunner.progress
    val done: StateFlow<Boolean> = ScanRunner.done

    fun start() = ScanRunner.startIfIdle()

    fun cancel() = ScanRunner.cancel()
}
