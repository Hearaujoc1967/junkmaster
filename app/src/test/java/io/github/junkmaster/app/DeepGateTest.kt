package io.github.junkmaster.app

import io.github.junkmaster.app.scan.DeepDenyReason
import io.github.junkmaster.app.scan.DeepGate
import io.github.junkmaster.app.shizuku.BindResult
import io.github.junkmaster.app.shizuku.ShizukuStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 「进入深度确认」放行判定（第六轮反馈第 5 条）。
 *
 * 原实现非 ok 时 UI 什么都不做，用户点按钮零反馈；
 * 这里保证每种不可用状态都能给出**可区分的原因**与可直接展示的补充说明。
 */
class DeepGateTest {

    @Test
    fun readyAllowsEntry() {
        val r = DeepGate.decide(3, ShizukuStatus.READY, BindResult.ok("Conectado"))
        assertTrue(r.ok)
        assertEquals(DeepDenyReason.OK, r.reason)
    }

    @Test
    fun emptySelectionIsRejectedFirst() {
        // 即使 Shizuku 已就绪，没有勾选也不该进入确认页
        val r = DeepGate.decide(0, ShizukuStatus.READY)
        assertFalse(r.ok)
        assertEquals(DeepDenyReason.NO_SELECTION, r.reason)
    }

    @Test
    fun serviceNotRunningIsDistinguishedFromBinding() {
        val r = DeepGate.decide(2, ShizukuStatus.NOT_INSTALLED)
        assertEquals(DeepDenyReason.SERVICE_NOT_RUNNING, r.reason)
    }

    @Test
    fun permissionStatesAreDistinct() {
        assertEquals(
            DeepDenyReason.NEED_PERMISSION,
            DeepGate.decide(1, ShizukuStatus.NEED_PERMISSION).reason
        )
        assertEquals(
            DeepDenyReason.DENIED,
            DeepGate.decide(1, ShizukuStatus.DENIED).reason
        )
        assertEquals(
            DeepDenyReason.LOST,
            DeepGate.decide(1, ShizukuStatus.LOST).reason
        )
    }

    @Test
    fun inFlightBindIsNotReportedAsFailure() {
        val r = DeepGate.decide(1, ShizukuStatus.NOT_RUNNING, BindResult.ok("Vinculación iniciada, esperando la conexión de UserService"))
        assertEquals(DeepDenyReason.BINDING, r.reason)
        assertTrue("mientras vincula debe incluir la explicación", r.detail.contains("esperando"))
    }

    @Test
    fun failedBindCarriesOriginalReason() {
        val r = DeepGate.decide(
            1,
            ShizukuStatus.NOT_RUNNING,
            BindResult.fail("Servicio Shizuku no iniciado: inícielo primero en Shizuku")
        )
        assertEquals(DeepDenyReason.BIND_FAILED, r.reason)
        assertTrue("el motivo del fallo debe llegar tal cual al usuario", r.detail.contains("inícielo"))
    }

    @Test
    fun porterModeFallsBackToBindFailed() {
        val r = DeepGate.decide(1, ShizukuStatus.PORTER)
        assertFalse(r.ok)
        assertEquals(DeepDenyReason.BIND_FAILED, r.reason)
        assertTrue(r.detail.isNotBlank())
    }
}
