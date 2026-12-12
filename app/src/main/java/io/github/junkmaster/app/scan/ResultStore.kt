package io.github.junkmaster.app.scan

import io.github.junkmaster.app.AppServices
import io.github.junkmaster.app.clean.CleanReport
import io.github.junkmaster.app.model.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object ResultStore {
    private fun file() = File(AppServices.lastScanFile().parentFile!!.parentFile, "last_result.json")

    fun save(r: ScanResult) {
        val root = JSONObject()
            .put("savedAt", System.currentTimeMillis())
            .put("total", r.totalScanned)
            .put("l1", array(r.l1Items))
            .put("l2", array(r.l2Items))
            .put("l3", array(r.l3Items))
            .put("report", array(r.reportOnlyItems))
        val tmp = File(file().path + ".tmp")
        tmp.writeText(root.toString())
        tmp.renameTo(file())
    }

    fun load(): ScanResult? = runCatching {
        val root = JSONObject(file().readText())
        ScanResult(
            list(root, "l1"), list(root, "l2"), list(root, "l3"), list(root, "report"),
            root.getInt("total"), false
        )
    }.getOrNull()

    fun date(): String? = file().takeIf { it.exists() }?.let {
        java.text.SimpleDateFormat("dd/MM HH:mm", java.util.Locale.getDefault()).format(java.util.Date(it.lastModified()))
    }

    fun remove(items: List<ScanItem>, report: CleanReport) {
        if (report.stoppedEarly || report.failedCount > 0 || report.skippedCount > 0 || report.guardRejectedCount > 0) return
        runCatching {
            val saved = load() ?: return
            val gone = items.map { it.path }.toSet()
            val time = file().lastModified()
            save(saved.copy(l1Items = saved.l1Items.filterNot { it.path in gone }, l2Items = saved.l2Items.filterNot { it.path in gone }))
            file().setLastModified(time)
        }
    }

    private fun array(items: List<ScanItem>) = JSONArray(items.map { i ->
        JSONObject()
            .put("id", i.id).put("path", i.path).put("name", i.displayName)
            .put("size", i.sizeBytes).put("category", i.category.name)
            .put("risk", i.riskLevel.name).put("mode", i.deleteMode.name)
            .put("consequence", i.consequenceId).put("rule", i.ruleId)
            .put("modified", i.lastModifiedMs).put("safe", i.isSafe)
            .put("reason", i.reason).put("checked", i.checked)
            .put("shizuku", i.requiresShizuku)
    })

    private fun list(root: JSONObject, key: String): List<ScanItem> {
        val a = root.getJSONArray(key)
        return (0 until a.length()).map { n ->
            val o = a.getJSONObject(n)
            ScanItem(
                o.getString("id"), o.getString("path"), o.getString("name"), o.getLong("size"),
                ScanCategory.valueOf(o.getString("category")),
                RiskLevel.valueOf(o.getString("risk")),
                DeleteMode.valueOf(o.getString("mode")),
                o.getString("consequence"), o.getString("rule"), o.getLong("modified"),
                o.getBoolean("safe"), o.getString("reason"), o.getBoolean("checked"),
                o.getBoolean("shizuku")
            )
        }.filter { it.requiresShizuku || File(it.path).exists() }
    }
}
