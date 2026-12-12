package io.github.junkmaster.app.rule

import io.github.junkmaster.app.model.CleanConsequence
import io.github.junkmaster.app.model.RiskLevel

/**
 * 中文后果文案目录（计划第 3 节示例）。纯 JVM，供 UI 与纯 JVM 单测共用。
 * 每条 BuiltInRules 规则的 consequenceId 都在此有非空文案。
 */
object ConsequenceCatalog {
    // ---- L1 ----
    const val APP_CACHE = "cons.app_cache"
    const val CODE_CACHE = "cons.code_cache"
    const val TEMP_FILE = "cons.temp_file"
    const val THUMBNAIL = "cons.thumbnail"
    const val EMPTY_DIR = "cons.empty_dir"
    const val CRASH_LOG = "cons.crash_log"
    // ---- L2 ----
    const val CORPSE = "cons.corpse"
    const val CHAT_CACHE = "cons.chat_cache"
    const val SYSTEM_LOG = "cons.system_log"
    // ---- REPORT_ONLY ----
    const val DOWNLOAD_LARGE = "cons.download_large"
    const val OLD_APK = "cons.old_apk"
    const val LARGE_OLD = "cons.large_old"
    // ---- L3 / 兜底 ----
    const val L3_FORBIDDEN = "cons.l3_forbidden"
    const val UNKNOWN = "cons.unknown"

    private val entries: List<CleanConsequence> = listOf(
        CleanConsequence(
            id = APP_CACHE,
            summary = "El primer inicio será más lento y se volverán a descargar recursos; no afecta sesión, ajustes ni chats; no se puede recuperar, pero se regenera solo",
            detail = "Solo borra la caché regenerable del directorio cache externo de la app. La próxima vez que se abra volverá a descargar o generar recursos, con una breve pausa; cuenta, ajustes, bases de datos y chats no se ven afectados.",
            impact = "Solo afecta la caché temporal de esa app, no los datos del usuario",
            riskLevel = RiskLevel.L1_SAFE
        ),
        CleanConsequence(
            id = CODE_CACHE,
            summary = "Se borra la caché de código y optimización; el primer inicio tardará un poco más al regenerarla; no afecta cuenta ni datos; no se puede recuperar, pero se regenera solo",
            detail = "code_cache guarda archivos compilados en tiempo de ejecución; al borrarlos el sistema los reconstruye cuando hacen falta. No toca sesiones, ajustes ni datos persistentes.",
            impact = "Solo afecta la caché de optimización de esa app",
            riskLevel = RiskLevel.L1_SAFE
        ),
        CleanConsequence(
            id = TEMP_FILE,
            summary = "Se borran archivos temporales; algunas apps pueden tener que regenerarlos; no afecta datos reales; no se puede recuperar, pero se regenera solo",
            detail = "Los archivos .tmp y fragmentos de descarga temporales son descartables. Si la app los necesita, los volverá a crear; no se borran documentos ni medios reales.",
            impact = "Solo archivos temporales, sin datos reales",
            riskLevel = RiskLevel.L1_SAFE
        ),
        CleanConsequence(
            id = THUMBNAIL,
            summary = "Se borran miniaturas; la galería o el administrador de archivos tardará un poco más la primera vez al regenerarlas; las imágenes originales no se afectan; no se puede recuperar, pero se regenera solo",
            detail = "Las miniaturas son una caché derivada de la imagen original; el sistema las vuelve a generar. Fotos, videos y documentos originales no se borran.",
            impact = "Solo caché de miniaturas, los originales están a salvo",
            riskLevel = RiskLevel.L1_SAFE
        ),
        CleanConsequence(
            id = EMPTY_DIR,
            summary = "Se eliminan carpetas vacías, sin ningún archivo; la app las recrea cuando las necesita; no se puede recuperar, pero se regenera solo",
            detail = "Solo se borran carpetas confirmadas como vacías. Antes de borrar se revisa carpeta por carpeta que sigan vacías; no hay contenido de archivos.",
            impact = "Solo carpetas vacías, sin contenido de archivos",
            riskLevel = RiskLevel.L1_SAFE
        ),
        CleanConsequence(
            id = CRASH_LOG,
            summary = "Se borran registros de diagnóstico de fallos y ANR; no afecta el funcionamiento ni los datos; no se puede recuperar, pero se regenera solo",
            detail = "Los tombstones y trazas ANR solo sirven para depurar errores. Al borrarlos no cambia la funcionalidad ni los datos del usuario; los fallos futuros generarán registros nuevos.",
            impact = "Solo registros de diagnóstico",
            riskLevel = RiskLevel.L1_SAFE
        ),
        // ---- L2 ----
        CleanConsequence(
            id = CORPSE,
            summary = "Los restos de desinstalación pueden contener partidas guardadas o archivos exportados, que podrían perderse para siempre; si reinstalas la app no se recuperan solos; no se puede recuperar",
            detail = "Criterios: paquete no instalado, modificado hace más de 30 días, nombre de carpeta residual conocido y nueva comprobación antes de borrar. Una vez borrados, las partidas, exportaciones y datos sin conexión no se recuperan automáticamente.",
            impact = "Puede incluir partidas guardadas o archivos exportados no regenerables",
            riskLevel = RiskLevel.L2_CONFIRM
        ),
        CleanConsequence(
            id = CHAT_CACHE,
            summary = "La caché de audios y adjuntos podría perderse para siempre y los archivos pueden haber caducado; los mensajes de texto no se afectan; no se puede recuperar",
            detail = "Al borrar la caché de imágenes, audios y archivos de las apps de chat, si el servidor ya eliminó los archivos no se podrán volver a descargar; mensajes de texto, contactos y datos de cuenta no se afectan.",
            impact = "Caché de audios, imágenes y adjuntos; el historial de texto está a salvo",
            riskLevel = RiskLevel.L2_CONFIRM
        ),
        CleanConsequence(
            id = SYSTEM_LOG,
            summary = "Se borran registros del sistema; solo afecta el análisis de errores, no el funcionamiento del sistema ni los datos del usuario; no se puede recuperar, pero se regenera solo",
            detail = "Los registros del sistema y de las apps solo sirven para diagnóstico. Tras borrarlos el sistema seguirá generando nuevos; no afecta datos ni ajustes del usuario.",
            impact = "Solo texto de registros",
            riskLevel = RiskLevel.L2_CONFIRM
        ),
        // ---- REPORT_ONLY ----
        CleanConsequence(
            id = DOWNLOAD_LARGE,
            summary = "Habría que volver a descargarlos; esta app es solo informe y nunca los borra; no se puede recuperar (si los borras tú en el administrador de archivos)",
            detail = "Esta app solo informa la ruta y el tamaño de los archivos grandes en Descargas y nunca los agrega a la cola de borrado. Si quieres limpiarlos, hazlo tú desde el administrador de archivos del sistema.",
            impact = "Esta app no realiza ninguna acción de borrado",
            riskLevel = RiskLevel.L2_CONFIRM
        ),
        CleanConsequence(
            id = OLD_APK,
            summary = "Si se borra un APK antiguo habría que volver a descargarlo; esta app es solo informe y nunca los borra; no se puede recuperar (si los borras tú)",
            detail = "Los APK e instaladores antiguos solo se informan, no entran en la cola de borrado. Tú decides por completo si borrarlos.",
            impact = "Esta app no realiza ninguna acción de borrado",
            riskLevel = RiskLevel.L2_CONFIRM
        ),
        CleanConsequence(
            id = LARGE_OLD,
            summary = "Solo muestra un índice y la ruta; esta app no borra nada; tú decides por completo si limpiarlo",
            detail = "Los archivos grandes sin modificar desde hace más de 30 días se resumen en un índice aparte para ayudarte a decidir cuáles ya no necesitas. Los elementos del índice nunca entran en la cola de borrado; las carpetas protegidas (galería, videos, OBB, etc.) aparecen marcadas como prohibidas aunque estén en el índice.",
            impact = "Esta app no realiza ningún borrado; solo muestra tamaño y ruta",
            riskLevel = RiskLevel.L2_CONFIRM
        ),
        // ---- L3 / 兜底 ----
        CleanConsequence(
            id = L3_FORBIDDEN,
            summary = "Las rutas protegidas L3 están prohibidas por código y esta app no las borra; el motivo del bloqueo se ve en la etiqueta Prohibido",
            detail = "/data/data, /system, DCIM/Pictures/Camera, Android/obb, databases, shared_prefs y las rutas de credenciales se validan doblemente en la app y en UserService; en ningún caso se pueden marcar ni borrar.",
            impact = "Sin acción de borrado; solo se muestra el motivo del bloqueo",
            riskLevel = RiskLevel.L3_FORBIDDEN
        ),
        CleanConsequence(
            id = UNKNOWN,
            summary = "Los elementos sin clasificar quedan bloqueados por seguridad y no se borran; no se puede recuperar",
            detail = "Las rutas que no coinciden con ninguna regla conocida se tratan de la forma más conservadora: no entran en la cola de borrado, para evitar borrados por error.",
            impact = "Sin acción de borrado",
            riskLevel = RiskLevel.L3_FORBIDDEN
        )
    )

    private val byIdMap: Map<String, CleanConsequence> = entries.associateBy { it.id }

    fun byId(id: String): CleanConsequence = byIdMap[id] ?: byIdMap.getValue(UNKNOWN)

    fun has(id: String): Boolean = byIdMap.containsKey(id)

    fun all(): List<CleanConsequence> = entries.toList()

    /** 返回缺失 consequenceId 文案的规则 id 列表（空列表 = 全部覆盖）。 */
    fun missingFor(ruleIds: List<Pair<String, String>>): List<String> =
        ruleIds.filter { (_, consequenceId) -> !has(consequenceId) }.map { it.first }
}
