package io.github.junkmaster.app

import io.github.junkmaster.app.model.DeleteMode
import io.github.junkmaster.app.model.RiskLevel
import io.github.junkmaster.app.rule.BuiltInRules
import io.github.junkmaster.app.rule.ConsequenceCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 纯 JVM 单测：每条内置规则都有 consequenceId 且文案齐全；三级默认值正确 */
class BuiltInRulesTest {

    @Test
    fun allRulesHaveNonBlankConsequenceId() {
        assertTrue(BuiltInRules.all.isNotEmpty())
        BuiltInRules.all.forEach { rule ->
            assertTrue("la regla ${rule.id} no tiene consequenceId", rule.consequenceId.isNotBlank())
        }
    }

    @Test
    fun allConsequenceIdsHaveCatalogText() {
        val missing = ConsequenceCatalog.missingFor(
            BuiltInRules.all.map { it.id to it.consequenceId }
        )
        assertTrue("reglas sin texto de consecuencias: $missing", missing.isEmpty())
    }

    @Test
    fun ruleIdsAreUnique() {
        assertEquals(BuiltInRules.all.size, BuiltInRules.all.map { it.id }.toSet().size)
    }

    @Test
    fun l1RulesAreDirectDeleteAndDefaultChecked() {
        BuiltInRules.all.filter { it.riskLevel == RiskLevel.L1_SAFE }.forEach {
            assertEquals(DeleteMode.DIRECT_DELETE, it.deleteMode)
            assertTrue(it.riskLevel.defaultChecked)
            assertTrue(it.riskLevel.safe)
        }
    }

    @Test
    fun l2RulesAreNotDefaultChecked() {
        BuiltInRules.all.filter { it.riskLevel == RiskLevel.L2_CONFIRM }.forEach {
            assertFalseDefaultChecked(it.riskLevel)
        }
    }

    @Test
    fun reportOnlyRulesNeverDelete() {
        BuiltInRules.all.filter { it.deleteMode == DeleteMode.REPORT_ONLY }.forEach {
            assertTrue("${it.id} debe ser siempre REPORT_ONLY", !it.deleteMode.canDelete)
        }
    }

    @Test
    fun l3IsHardForbidden() {
        assertEquals(RiskLevel.L3_FORBIDDEN, BuiltInRules.L3.riskLevel)
        assertTrue(!BuiltInRules.L3.riskLevel.isDeletable)
        assertEquals(DeleteMode.FORBIDDEN, BuiltInRules.L3.deleteMode)
    }

    private fun assertFalseDefaultChecked(level: RiskLevel) {
        assertTrue("$level debe venir sin marcar", !level.defaultChecked)
    }
}
