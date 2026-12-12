package io.github.junkmaster.app.model

/**
 * 扫描分类 → 风险级别 / 删除模式的固定映射（三级模型单一事实来源）。
 * label 为中文显示名（纯 JVM 常量，供 UI 与单测使用）。
 */
enum class ScanCategory(
    val label: String,
    val riskLevel: RiskLevel,
    val deleteMode: DeleteMode
) {
    // ---- L1 安全：一键直清 ----
    APP_CACHE("Caché externa de apps", RiskLevel.L1_SAFE, DeleteMode.DIRECT_DELETE),
    CODE_CACHE("code_cache", RiskLevel.L1_SAFE, DeleteMode.DIRECT_DELETE),
    TEMP_FILE("Archivos temporales .tmp", RiskLevel.L1_SAFE, DeleteMode.DIRECT_DELETE),
    THUMBNAIL("Miniaturas", RiskLevel.L1_SAFE, DeleteMode.DIRECT_DELETE),
    EMPTY_DIR("Carpetas vacías", RiskLevel.L1_SAFE, DeleteMode.DIRECT_DELETE),
    CRASH_LOG("Registros de fallos / ANR", RiskLevel.L1_SAFE, DeleteMode.DIRECT_DELETE),

    // ---- L2 需确认 ----
    SYSTEM_LOG("Registros del sistema", RiskLevel.L2_CONFIRM, DeleteMode.CONFIRM_DELETE),
    CORPSE("Restos de desinstalación", RiskLevel.L2_CONFIRM, DeleteMode.CONFIRM_DELETE),
    CHAT_CACHE("Caché de adjuntos de chat", RiskLevel.L2_CONFIRM, DeleteMode.CONFIRM_DELETE),

    // ---- 仅报告（恒不删，UI 单独分区） ----
    DOWNLOAD_LARGE("Archivos grandes en Descargas", RiskLevel.L2_CONFIRM, DeleteMode.REPORT_ONLY),
    OLD_APK("APK antiguos", RiskLevel.L2_CONFIRM, DeleteMode.REPORT_ONLY),

    /**
     * 第七轮反馈第 4 条：超过 1 个月未改动的大文件索引。
     * 只做「索引 + 路径」，绝不删除；受保护路径（相册 / 视频 / OBB 等）在索引里
     * 仍然按 L3 标记，只是为了让用户看到它们占了多大空间。
     */
    LARGE_FILE_OLD("Archivos grandes de más de 30 días", RiskLevel.L2_CONFIRM, DeleteMode.REPORT_ONLY),

    // ---- L3 禁止 ----
    L3_PROTECTED("L3 Rutas protegidas", RiskLevel.L3_FORBIDDEN, DeleteMode.FORBIDDEN),
    UNKNOWN("Sin clasificar (bloqueado por seguridad)", RiskLevel.L3_FORBIDDEN, DeleteMode.FORBIDDEN);

    /**
     * 索引 / 仅报告类：这类项的价值在「多大、多久没动过、在哪」，
     * UI 需要额外补一行最后修改时间，帮助用户判断能不能自己动手清理。
     */
    val isIndexLike: Boolean
        get() = this == DOWNLOAD_LARGE || this == OLD_APK || this == LARGE_FILE_OLD
}
