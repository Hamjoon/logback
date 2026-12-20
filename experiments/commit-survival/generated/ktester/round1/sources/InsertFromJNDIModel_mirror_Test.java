package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class InsertFromJNDIModel_mirror_Test {

    /**
     * Simple data holder used by the parameterised test.
     */
    private static final class MirrorScenario {

        final InsertFromJNDIModel source;

        // may be {@code null} for self‑mirroring
        final InsertFromJNDIModel initialTarget;

        final InsertFromJNDIModel expectedAfterMirror;

        final String description;

        MirrorScenario(InsertFromJNDIModel source, InsertFromJNDIModel initialTarget, InsertFromJNDIModel expectedAfterMirror, String description) {
            this.source = source;
            this.initialTarget = initialTarget;
            this.expectedAfterMirror = expectedAfterMirror;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Subclass used for the “subclass case” test.
     */
    private static class MyInsertFromJNDIModel extends InsertFromJNDIModel {
        // No extra behaviour – just a concrete subclass.
    }

    /**
     * Simple factory for {@link InsertFromJNDIModel} instances.
     */
    private static InsertFromJNDIModel modelOf(String as, String envEntryName, String scopeStr) {
        InsertFromJNDIModel m = new InsertFromJNDIModel();
        m.setAs(as);
        m.setEnvEntryName(envEntryName);
        m.setScopeStr(scopeStr);
        return m;
    }

    /**
     * Supplies the various mirroring scenarios described in the JSON file.
     */
    private static Stream<MirrorScenario> mirrorScenariosProvider() {
        return Stream.of(// 1. Standard case – all non‑null values
        new MirrorScenario(modelOf("user", "java:comp/env/jdbc/MyDS", "global"), modelOf("old", "oldEnv", "oldScope"), modelOf("user", "java:comp/env/jdbc/MyDS", "global"), "Standard case: non‑null values"), // 2. All null fields
        new MirrorScenario(modelOf(null, null, null), modelOf("x", "y", "z"), modelOf(null, null, null), "All fields null"), // 3. Self‑mirroring (no‑op) – target will be the same instance as source
        new MirrorScenario(modelOf("self", "selfEnv", "selfScope"), // indicates source == target
        null, modelOf("self", "selfEnv", "selfScope"), "Self‑mirroring (source == target)"), // 4. Partial‑null case
        new MirrorScenario(modelOf("admin", null, "session"), modelOf("oldAs", "oldEnv", "oldScope"), modelOf("admin", null, "session"), "Partial‑null: envEntryName is null"), // 5. Empty‑string case
        new MirrorScenario(modelOf("", "", ""), modelOf("a", "b", "c"), modelOf("", "", ""), "Empty‑string values"), // 6. Special‑character case
        new MirrorScenario(modelOf("!@#$", "java:comp/env/jdbc/特殊", "local\nnew"), modelOf("x", "y", "z"), modelOf("!@#$", "java:comp/env/jdbc/特殊", "local\nnew"), "Special characters, Unicode and escape sequences"), // 7. Subclass case
        new MirrorScenario(new MyInsertFromJNDIModel() {

            {
                setAs("sub");
                setEnvEntryName("java:comp/env/jdbc/SubDS");
                setScopeStr("local");
            }
        }, modelOf("old", "oldEnv", "oldScope"), modelOf("sub", "java:comp/env/jdbc/SubDS", "local"), "Subclass of InsertFromJNDIModel"), // 8. Overwrite case (target initially different)
        new MirrorScenario(modelOf("source", "java:comp/env/jdbc/SourceDS", "global"), modelOf("old", "oldEnv", "oldScope"), modelOf("source", "java:comp/env/jdbc/SourceDS", "global"), "Overwrite existing target values"));
    }

    /**
     * Verify that {@code mirror} copies all relevant fields from the source
     * {@link InsertFromJNDIModel} to the target instance and also invokes the
     * superclass implementation (which is exercised indirectly by checking that
     * the target's state matches the source after the call).
     */
    @Test
    void testMirrorCopiesFields() {
        // GIVEN: a source model with distinct values
        InsertFromJNDIModel source = new InsertFromJNDIModel();
        source.setAs("myAs");
        source.setEnvEntryName("myEnvEntry");
        source.setScopeStr("myScope");
        // AND: a target model with different initial values
        InsertFromJNDIModel target = new InsertFromJNDIModel();
        target.setAs("otherAs");
        target.setEnvEntryName("otherEnvEntry");
        target.setScopeStr("otherScope");
        // WHEN: the target mirrors the source
        target.mirror(source);
        // THEN: all fields must be equal to those of the source
        assertEquals(source.getAs(), target.getAs(), "The 'as' property should be copied from source to target");
        assertEquals(source.getEnvEntryName(), target.getEnvEntryName(), "The 'envEntryName' property should be copied from source to target");
        assertEquals(source.getScopeStr(), target.getScopeStr(), "The 'scopeStr' property should be copied from source to target");
        // Additionally, the equals contract of Model (inherited) should hold
        // after mirroring because the two objects now contain the same data.
        assertEquals(source, target, "After mirroring, source and target should be equal according to Model's equals implementation");
    }

    /**
     * Verify that {@code mirror} throws a {@link ClassCastException} when the
     * supplied {@link Model} is not an {@link InsertFromJNDIModel}.
     */
    @Test
    void testMirrorThrowsClassCastExceptionWhenModelIsDifferent() {
        // GIVEN: a source model that is NOT an InsertFromJNDIModel
        Model otherModel = new Model() {

            @Override
            protected void mirror(Model that) {
                // No‑op for this anonymous subclass
            }

            @Override
            protected Model makeNewInstance() {
                return this;
            }
        };
        InsertFromJNDIModel target = new InsertFromJNDIModel();
        // WHEN / THEN: invoking mirror with an incompatible type should fail
        assertThrows(ClassCastException.class, () -> target.mirror(otherModel), "mirror should throw ClassCastException when the argument is not an InsertFromJNDIModel");
    }

    /**
     * Parameterized test that executes all mirroring scenarios except the
     * ones that involve {@code null} arguments or self‑mirroring (handled separately).
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("mirrorScenariosProvider")
    void testMirrorVariousScenarios(MirrorScenario scenario) {
        InsertFromJNDIModel source = scenario.source;
        InsertFromJNDIModel target = scenario.initialTarget;
        // For the self‑mirroring case the target is the same instance as source.
        if (target == null) {
            target = source;
        }
        // WHEN: perform mirroring
        target.mirror(source);
        // THEN: target's state must match the expected model
        assertEquals(scenario.expectedAfterMirror.getAs(), target.getAs(), "as field mismatch for scenario: " + scenario.description);
        assertEquals(scenario.expectedAfterMirror.getEnvEntryName(), target.getEnvEntryName(), "envEntryName field mismatch for scenario: " + scenario.description);
        assertEquals(scenario.expectedAfterMirror.getScopeStr(), target.getScopeStr(), "scopeStr field mismatch for scenario: " + scenario.description);
    }

    /**
     * Verify that passing {@code null} to {@code mirror} results in a
     * {@link NullPointerException}. The method performs an unchecked cast,
     * so the NPE is thrown before any field access.
     */
    @Test
    void testMirrorNullArgumentThrowsNPE() {
        InsertFromJNDIModel target = new InsertFromJNDIModel();
        assertThrows(NullPointerException.class, () -> target.mirror(null), "mirror(null) should throw NullPointerException");
    }

    /**
     * Verify copy‑independence: after mirroring, later modifications to the source
     * must not affect the already‑mirrored target.
     */
    @Test
    void testMirrorCopyIndependence() {
        // GIVEN: source with initial values
        InsertFromJNDIModel source = modelOf("first", "java:comp/env/jdbc/FirstDS", "session");
        InsertFromJNDIModel target = modelOf("old", "oldEnv", "oldScope");
        // WHEN: mirror the source into the target
        target.mirror(source);
        // AND: mutate the source after mirroring
        source.setAs("second");
        source.setEnvEntryName("java:comp/env/jdbc/SecondDS");
        source.setScopeStr("request");
        // THEN: target must retain the original (mirrored) values
        assertEquals("first", target.getAs(), "Target's 'as' should remain unchanged after source mutation");
        assertEquals("java:comp/env/jdbc/FirstDS", target.getEnvEntryName(), "Target's 'envEntryName' should remain unchanged after source mutation");
        assertEquals("session", target.getScopeStr(), "Target's 'scopeStr' should remain unchanged after source mutation");
    }
}
