package com.irrationalways.springmigrate.rules;

import junit.framework.TestCase;

import java.util.List;

public class MigrationRuleRegistryTest extends TestCase {

    public void testAllRulesHaveRequiredFields() {
        List<MigrationRule> rules = MigrationRuleRegistry.getAllRules();
        assertFalse("Registry should not be empty", rules.isEmpty());

        for (MigrationRule rule : rules) {
            assertNotNull("Rule ID must not be null", rule.id());
            assertFalse("Rule ID must not be empty", rule.id().isBlank());
            assertNotNull("Rule title must not be null", rule.title());
            assertFalse("Rule title must not be empty", rule.title().isBlank());
            assertNotNull("Rule description must not be null", rule.description());
            assertNotNull("Rule category must not be null", rule.category());
            assertNotNull("Rule severity must not be null", rule.severity());
            assertNotNull("Rule version range must not be null", rule.applicableTo());
        }
    }

    public void testUniqueRuleIds() {
        List<MigrationRule> rules = MigrationRuleRegistry.getAllRules();
        long uniqueIds = rules.stream().map(MigrationRule::id).distinct().count();
        assertEquals("All rule IDs must be unique", rules.size(), uniqueIds);
    }

    public void testBreakingRulesSubset() {
        List<MigrationRule> breaking = MigrationRuleRegistry.getBreakingRules();
        assertFalse("Should have breaking rules", breaking.isEmpty());
        assertTrue("Breaking rules should be a subset of all rules",
                breaking.size() <= MigrationRuleRegistry.getAllRules().size());
        for (MigrationRule rule : breaking) {
            assertEquals(MigrationRule.Severity.BREAKING, rule.severity());
        }
    }

    public void testRuleCount() {
        assertEquals("Expected 13 migration rules", 13, MigrationRuleRegistry.getAllRules().size());
    }
}
