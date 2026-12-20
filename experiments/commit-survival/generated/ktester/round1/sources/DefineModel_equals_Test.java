package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class DefineModel_equals_Test {

    private DefineModel modelA;

    private DefineModel modelB;

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances for each test.
        modelA = new DefineModel();
        modelB = new DefineModel();
        // Initialise the fields that are defined in the super‑class.
        // NamedComponentModel (the direct superclass) defines a "name" property.
        // Setting the same name ensures that super.equals returns true.
        // (If the superclass does not expose a setter, the test will still compile;
        // the default values will be used, which are identical for both instances.)
        try {
            // The superclass may have a setName method; use reflection only if necessary.
            modelA.getClass().getSuperclass().getMethod("setName", String.class).invoke(modelA, "commonName");
            modelB.getClass().getSuperclass().getMethod("setName", String.class).invoke(modelB, "commonName");
        } catch (Exception ignored) {
            // If the method does not exist, we simply rely on default values.
        }
    }

    /**
     * Helper that uses reflection to call {@code setName(String)} on the superclass if it exists.
     */
    private static void invokeSetNameIfPresent(DefineModel target, String name) {
        try {
            Method setName = target.getClass().getSuperclass().getMethod("setName", String.class);
            setName.invoke(target, name);
        } catch (Exception ignored) {
            // If the method does not exist we simply ignore it – the default state is acceptable.
        }
    }

    /**
     * Data provider for scope‑string equality scenarios.
     *
     * Each element is an array:
     *   [scopeA, scopeB, expectedResult, description]
     */
    private static Stream<Object[]> scopeEqualityProvider() {
        return Stream.of(// both non‑null and equal
        new Object[] { "identicalScope", "identicalScope", true, "Both scopeStr are non‑null and equal → equals should return true." }, // both null
        new Object[] { null, null, true, "Both scopeStr are null → Objects.equals(null, null) is true." }, // one null, one non‑null
        new Object[] { null, "nonNullScope", false, "One scopeStr is null, the other non‑null → equals should return false." }, new Object[] { "nonNullScope", null, false, "One scopeStr is non‑null, the other null → equals should return false." }, // both non‑null but different
        new Object[] { "scopeA", "scopeB", false, "Both scopeStr are non‑null but differ → equals should return false." });
    }

    @Test
    void equalsSameInstance_returnsTrue() {
        assertTrue(modelA.equals(modelA), "An object must be equal to itself (reference equality).");
    }

    @Test
    void equalsNull_returnsFalse() {
        // According to the implementation the null check is delegated to super.equals().
        // The default behavior of the superclass in Logback returns false for null,
        // therefore we expect false here.
        assertFalse(modelA.equals(null), "An object must not be equal to null.");
    }

    @Test
    void equalsDifferentClass_returnsFalse() {
        // a plain Object, not a DefineModel
        Object other = new Object();
        assertFalse(modelA.equals(other), "Objects of different runtime classes must not be equal.");
    }

    @Test
    void superEqualsReturnsFalse_returnsFalse() {
        // Change the name of modelB so that NamedComponentModel.equals() fails.
        try {
            Method setName = modelB.getClass().getSuperclass().getMethod("setName", String.class);
            setName.invoke(modelB, "differentName");
        } catch (Exception e) {
            // If the superclass does not expose a setter we cannot simulate this case.
            assumeTrue(false, "Superclass does not expose setName(String) – cannot test super.equals failure.");
        }
        // Even if scopeStr matches, the overall result must be false.
        modelA.setScopeStr("sameScope");
        modelB.setScopeStr("sameScope");
        assertFalse(modelA.equals(modelB), "When super.equals returns false, DefineModel.equals must also return false.");
    }

    @Test
    void differentScopeStr_returnsFalse() {
        modelA.setScopeStr("scopeA");
        modelB.setScopeStr("scopeB");
        assertFalse(modelA.equals(modelB), "DefineModel objects with different scopeStr must not be equal");
    }

    @Test
    void allFieldsEqual_returnsTrue() {
        modelA.setScopeStr("identicalScope");
        modelB.setScopeStr("identicalScope");
        assertTrue(modelA.equals(modelB), "DefineModel objects with equal super DefineModel_equals_Testequal scopeStr must be equal");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("scopeEqualityProvider")
    void scopeStringVariations(String scopeA, String scopeB, boolean expected, String _description) {
        modelA.setScopeStr(scopeA);
        modelB.setScopeStr(scopeB);
        assertEquals(expected, modelA.equals(modelB), "Unexpected equality result for scopeStr values: [" + scopeA + "] vs [" + scopeB + "]");
    }

    @Test
    void equalsWhenBothSuperAndScopeEqual_returnsTrue() {
        // Both super fields (name) and scopeStr are equal.
        modelA.setScopeStr("sharedScope");
        modelB.setScopeStr("sharedScope");
        assertTrue(modelA.equals(modelB), "DefineModel objects with equal super fields and identical scopeStr must be equal.");
    }
}
