package io.github.junkmaster.app.shizuku

/**
 * Shizuku 状态机枚举（纯 JVM）。
 * 正常链：NOT_INSTALLED → NOT_RUNNING → NEED_PERMISSION → READY
 * 异常：LOST（掉线）/ DENIED（拒权）/ PORTER（备选桥接）
 * operational=true 仅 READY，其余一律 fail-closed。
 */
enum class ShizukuStatus(val label: String, val operational: Boolean) {
    NOT_INSTALLED("Servicio Shizuku no detectado (instalar o iniciar)", false),
    NOT_RUNNING("Servicio detenido", false),
    NEED_PERMISSION("Requiere permiso", false),
    READY("Listo", true),
    LOST("Desconectado (fail-closed)", false),
    DENIED("Permiso denegado", false),
    PORTER("Puente alterno", false)
}
