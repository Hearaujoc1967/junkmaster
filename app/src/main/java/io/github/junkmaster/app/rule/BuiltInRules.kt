package io.github.junkmaster.app.rule

import io.github.junkmaster.app.model.ScanCategory

/**
 * 内置规则表（M2）。每条规则都有非空 consequenceId，且 ConsequenceCatalog 均有对应中文文案。
 *
 * 说明：部分规则（卸载残留、空目录、L3、未分类）由 Finder 按 preferCategory 直接构造，
 * 其 matcher 为 MATCH_NONE，不会在通用路径匹配中误命中；但仍保留完整规则 / 后果文案。
 */
object BuiltInRules {

    // ---- L1 安全 ----
    val APP_CACHE = CleanRule(
        id = "l1.app_cache",
        title = "Caché externa de apps",
        category = ScanCategory.APP_CACHE,
        consequenceId = ConsequenceCatalog.APP_CACHE,
        matcher = PathMatcher(allSubstrings = setOf("/android/data/"), anySegments = setOf("cache")),
        description = "Caché regenerable en /sdcard/Android/data/<pkg>/cache"
    )

    val CODE_CACHE = CleanRule(
        id = "l1.code_cache",
        title = "code_cache",
        category = ScanCategory.CODE_CACHE,
        consequenceId = ConsequenceCatalog.CODE_CACHE,
        matcher = PathMatcher(allSubstrings = setOf("/android/data/"), anySegments = setOf("code_cache")),
        description = "Caché de optimización en /sdcard/Android/data/<pkg>/code_cache"
    )

    val TEMP_FILE = CleanRule(
        id = "l1.temp_file",
        title = "Archivos temporales .tmp",
        category = ScanCategory.TEMP_FILE,
        consequenceId = ConsequenceCatalog.TEMP_FILE,
        matcher = PathMatcher(
            suffixes = setOf(
                ".tmp", ".temp", ".part", ".partial", ".crdownload", ".download",
                ".tmpl", ".dctmp", "~"
            )
        ),
        description = "Temporales .tmp / .temp / .part / .crdownload y descargas incompletas"
    )

    val THUMBNAIL = CleanRule(
        id = "l1.thumbnail",
        title = "Miniaturas",
        category = ScanCategory.THUMBNAIL,
        consequenceId = ConsequenceCatalog.THUMBNAIL,
        matcher = PathMatcher(anySegments = setOf(".thumbnails", "thumbnails")),
        description = "Carpetas de miniaturas .thumbnails"
    )

    val EMPTY_DIR = CleanRule(
        id = "l1.empty_dir",
        title = "Carpetas vacías",
        category = ScanCategory.EMPTY_DIR,
        consequenceId = ConsequenceCatalog.EMPTY_DIR,
        matcher = PathMatcher.MATCH_NONE,
        description = "Carpetas vacías según EmptyDirFinder (se revisan antes de borrar)"
    )

    val CRASH_LOG = CleanRule(
        id = "l1.crash_log",
        title = "Registros de fallos / ANR",
        category = ScanCategory.CRASH_LOG,
        consequenceId = ConsequenceCatalog.CRASH_LOG,
        matcher = PathMatcher(anySegments = setOf("anr", "tombstones", "traces")),
        description = "Diagnósticos ANR traces / tombstones"
    )

    // ---- L2 需确认 ----
    val SYSTEM_LOG = CleanRule(
        id = "l2.system_log",
        title = "Registros del sistema",
        category = ScanCategory.SYSTEM_LOG,
        consequenceId = ConsequenceCatalog.SYSTEM_LOG,
        matcher = PathMatcher(anySegments = setOf("log", "logs")),
        description = "Registros del sistema y apps (confirmar uno por uno)"
    )

    val CORPSE = CleanRule(
        id = "l2.corpse",
        title = "Restos de apps desinstaladas",
        category = ScanCategory.CORPSE,
        consequenceId = ConsequenceCatalog.CORPSE,
        matcher = PathMatcher.MATCH_NONE,
        description = "App no instalada + más de 30 días + resto conocido + revisión antes de borrar"
    )

    val CHAT_CACHE = CleanRule(
        id = "l2.chat_cache",
        title = "Adjuntos de chat en caché",
        category = ScanCategory.CHAT_CACHE,
        consequenceId = ConsequenceCatalog.CHAT_CACHE,
        matcher = PathMatcher(allSubstrings = setOf("/android/media/")),
        description = "Imágenes, voz y adjuntos en Android/media de apps de chat (confirmar uno por uno)"
    )

    // ---- 仅报告（恒不删） ----
    val DOWNLOAD_LARGE = CleanRule(
        id = "report.download_large",
        title = "Archivos grandes en Download",
        category = ScanCategory.DOWNLOAD_LARGE,
        consequenceId = ConsequenceCatalog.DOWNLOAD_LARGE,
        matcher = PathMatcher(anySegments = setOf("download", "downloads")),
        description = "Archivos grandes en Download: solo informa tamaño y ruta"
    )

    val OLD_APK = CleanRule(
        id = "report.old_apk",
        title = "APK antiguos",
        category = ScanCategory.OLD_APK,
        consequenceId = ConsequenceCatalog.OLD_APK,
        matcher = PathMatcher(suffixes = setOf(".apk", ".apks", ".xapk")),
        description = "Instaladores antiguos: solo se informan, no se borran"
    )

    /**
     * 第七轮反馈第 4 条：超过 1 个月未改动的大文件索引。
     * 判定不靠路径匹配（任何目录都可能有大文件），由 LargeFileIndex 按「体积 + 天数」决定，
     * 因此 matcher 为 MATCH_NONE，不会在通用路径匹配中被误命中。
     */
    val LARGE_OLD = CleanRule(
        id = "report.large_old",
        title = "Archivos grandes de más de 30 días",
        category = ScanCategory.LARGE_FILE_OLD,
        consequenceId = ConsequenceCatalog.LARGE_OLD,
        matcher = PathMatcher.MATCH_NONE,
        description = "Archivos >= 50 MB sin cambios en 30 días: solo se listan"
    )

    // ---- L3 / 兜底 ----
    val L3 = CleanRule(
        id = "l3.protected",
        title = "Rutas protegidas L3",
        category = ScanCategory.L3_PROTECTED,
        consequenceId = ConsequenceCatalog.L3_FORBIDDEN,
        matcher = PathMatcher.MATCH_NONE,
        description = "Prohibido: /data/data, /system, DCIM/Pictures/Camera, Android/obb, databases, shared_prefs, credenciales"
    )

    val UNKNOWN = CleanRule(
        id = "fallback.unknown",
        title = "Sin clasificar",
        category = ScanCategory.UNKNOWN,
        consequenceId = ConsequenceCatalog.UNKNOWN,
        matcher = PathMatcher.MATCH_NONE,
        description = "No coincide con ninguna regla: prohibido por precaución"
    )

    val all: List<CleanRule> = listOf(
        APP_CACHE, CODE_CACHE, TEMP_FILE, THUMBNAIL, EMPTY_DIR, CRASH_LOG,
        SYSTEM_LOG, CORPSE, CHAT_CACHE,
        DOWNLOAD_LARGE, OLD_APK, LARGE_OLD,
        L3, UNKNOWN
    )

    val byId: Map<String, CleanRule> = all.associateBy { it.id }
}
