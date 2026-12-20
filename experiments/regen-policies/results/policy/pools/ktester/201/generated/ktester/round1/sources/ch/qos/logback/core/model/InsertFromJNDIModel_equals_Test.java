package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class InsertFromJNDIModel_equals_Test {

    private InsertFromJNDIModel reference;

    /**
     * Simple holder for a single equality test scenario.
     */
    private static final class EqualityScenario {

        private final String description;

        private final InsertFromJNDIModel referenceSetup;

        private final InsertFromJNDIModel otherSetup;

        private final boolean expected;

        EqualityScenario(String description, InsertFromJNDIModel referenceSetup, InsertFromJNDIModel otherSetup, boolean expected) {
            this.description = description;
            this.referenceSetup = referenceSetup;
            this.otherSetup = otherSetup;
            this.expected = expected;
        }

        String description() {
            return description;
        }

        InsertFromJNDIModel referenceSetup() {
            return referenceSetup;
        }

        InsertFromJNDIModel otherSetup() {
            return otherSetup;
        }

        boolean expected() {
            return expected;
        }
    }

    /**
     * Scenario for a subclass of InsertFromJNDIModel (different runtime class).
     */
    private static class SubInsert extends InsertFromJNDIModel {
        // No extra behaviour – just a different concrete class.
    }

    @BeforeEach
    void setupBeforeEach() {
        reference = new InsertFromJNDIModel();
        reference.setAs("myAs");
        reference.setEnvEntryName("myEnv");
        reference.setScopeStr("myScope");
        // Ensure the superclass state is identical for the normal tests.
        // (If Model has a field called "name", we set it to a constant value.)
        setSuperField(reference, "name", "modelName");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up instance references
        reference = null;
    }

    /**
     * Sets a (possibly private) field declared in the superclass of the given object.
     *
     * @param target    the object whose superclass field should be modified
     * @param fieldName the name of the field in the superclass
     * @param value     the value to set
     */
    private static void setSuperField(Object target, String fieldName, Object value) {
        try {
            Field field = target.getClass().getSuperclass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (NoSuchFieldException e) {
            // If the superclass does not have the requested field we simply ignore it.
            // The test that relies on this field will effectively be a no‑op.
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Creates a fresh {@link InsertFromJNDIModel} with the same field values as {@code reference}
     * and (optionally) a different superclass state.
     *
     * @param differentSuperState if {@code true} the superclass field "name" is set to a different value
     * @return a new model instance
     */
    private InsertFromJNDIModel createComparableModel(boolean differentSuperState) {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setAs(reference.getAs());
        model.setEnvEntryName(reference.getEnvEntryName());
        model.setScopeStr(reference.getScopeStr());
        if (differentSuperState) {
            setSuperField(model, "name", "differentName");
        } else {
            setSuperField(model, "name", "modelName");
        }
        return model;
    }

    /**
     * Supplies scenarios for the "Super Equality Failure" group.
     */
    private static Stream<EqualityScenario> superEqualityFailureScenarios() {
        InsertFromJNDIModel ref = new InsertFromJNDIModel();
        ref.setAs("myAs");
        ref.setEnvEntryName("myEnv");
        ref.setScopeStr("myScope");
        setSuperField(ref, "name", "modelName");
        InsertFromJNDIModel other = new InsertFromJNDIModel();
        other.setAs("myAs");
        other.setEnvEntryName("myEnv");
        other.setScopeStr("myScope");
        // Different superclass state -> super.equals should return false
        setSuperField(other, "name", "differentName");
        return Stream.of(new EqualityScenario("Super part differs while subclass fields match", ref, other, false));
    }

    /**
     * Scenarios where all fields are null (but superclass is equal).
     */
    private static Stream<EqualityScenario> allFieldsNullScenarios() {
        InsertFromJNDIModel ref = new InsertFromJNDIModel();
        ref.setAs(null);
        ref.setEnvEntryName(null);
        ref.setScopeStr(null);
        setSuperField(ref, "name", "modelName");
        InsertFromJNDIModel other = new InsertFromJNDIModel();
        other.setAs(null);
        other.setEnvEntryName(null);
        other.setScopeStr(null);
        setSuperField(other, "name", "modelName");
        return Stream.of(new EqualityScenario("All three fields are null and superclass state is identical", ref, other, true));
    }

    /**
     * Scenarios for single‑field differences.
     */
    private static Stream<EqualityScenario> singleFieldDifferenceScenarios() {
        InsertFromJNDIModel base = new InsertFromJNDIModel();
        base.setAs("myAs");
        base.setEnvEntryName("myEnv");
        base.setScopeStr("myScope");
        setSuperField(base, "name", "modelName");
        // as differs
        InsertFromJNDIModel diffAs = new InsertFromJNDIModel();
        diffAs.setAs("different");
        diffAs.setEnvEntryName("myEnv");
        diffAs.setScopeStr("myScope");
        setSuperField(diffAs, "name", "modelName");
        // envEntryName differs
        InsertFromJNDIModel diffEnv = new InsertFromJNDIModel();
        diffEnv.setAs("myAs");
        diffEnv.setEnvEntryName("different");
        diffEnv.setScopeStr("myScope");
        setSuperField(diffEnv, "name", "modelName");
        // scopeStr differs
        InsertFromJNDIModel diffScope = new InsertFromJNDIModel();
        diffScope.setAs("myAs");
        diffScope.setEnvEntryName("myEnv");
        diffScope.setScopeStr("different");
        setSuperField(diffScope, "name", "modelName");
        // as null vs non‑null
        InsertFromJNDIModel diffAsNull = new InsertFromJNDIModel();
        diffAsNull.setAs(null);
        diffAsNull.setEnvEntryName("myEnv");
        diffAsNull.setScopeStr("myScope");
        setSuperField(diffAsNull, "name", "modelName");
        return Stream.of(new EqualityScenario("Only 'as' differs", base, diffAs, false), new EqualityScenario("Only 'envEntryName' differs", base, diffEnv, false), new EqualityScenario("Only 'scopeStr' differs", base, diffScope, false), new EqualityScenario("'as' null in other while non‑null in reference", base, diffAsNull, false));
    }

    /**
     * Scenarios for multiple‑field differences.
     */
    private static Stream<EqualityScenario> multipleFieldsDifferenceScenarios() {
        InsertFromJNDIModel base = new InsertFromJNDIModel();
        base.setAs("myAs");
        base.setEnvEntryName("myEnv");
        base.setScopeStr("myScope");
        setSuperField(base, "name", "modelName");
        // two fields differ
        InsertFromJNDIModel twoDiff = new InsertFromJNDIModel();
        twoDiff.setAs("diff");
        twoDiff.setEnvEntryName("diff");
        twoDiff.setScopeStr("myScope");
        setSuperField(twoDiff, "name", "modelName");
        // mixed null / non‑null differences
        InsertFromJNDIModel mixed = new InsertFromJNDIModel();
        mixed.setAs(null);
        mixed.setEnvEntryName(null);
        mixed.setScopeStr("myScope");
        setSuperField(mixed, "name", "modelName");
        return Stream.of(new EqualityScenario("Two fields differ (as & envEntryName)", base, twoDiff, false), new EqualityScenario("Mixed null / non‑null differences", base, mixed, false));
    }

    @Test
    void equals_sameReference_returnsTrue() {
        assertTrue(reference.equals(reference), "Object should be equal to itself");
    }

    @Test
    void equals_null_returnsFalse() {
        assertFalse(reference.equals(null), "Object should not be equal to null");
    }

    @Test
    void equals_differentClass_returnsFalse() {
        assertFalse(reference.equals("a string"), "Object should not be equal to an instance of a different class");
    }

    @Test
    void equals_allFieldsEqual_returnsTrue() {
        InsertFromJNDIModel other = new InsertFromJNDIModel();
        other.setAs("myAs");
        other.setEnvEntryName("myEnv");
        other.setScopeStr("myScope");
        assertTrue(reference.equals(other), "Objects with identical field values should be equal");
        assertTrue(other.equals(reference), "Equality should be symmetric");
    }

    @Test
    void equals_differentAs_returnsFalse() {
        InsertFromJNDIModel other = new InsertFromJNDIModel();
        other.setAs("differentAs");
        other.setEnvEntryName("myEnv");
        other.setScopeStr("myScope");
        assertFalse(reference.equals(other), "Objects with different 'as' values should not be equal");
    }

    @Test
    void equals_differentEnvEntryName_returnsFalse() {
        InsertFromJNDIModel other = new InsertFromJNDIModel();
        other.setAs("myAs");
        other.setEnvEntryName("differentEnv");
        other.setScopeStr("myScope");
        assertFalse(reference.equals(other), "Objects with different 'envEntryName' values should not be equal");
    }

    @Test
    void equals_differentScopeStr_returnsFalse() {
        InsertFromJNDIModel other = new InsertFromJNDIModel();
        other.setAs("myAs");
        other.setEnvEntryName("myEnv");
        other.setScopeStr("differentScope");
        assertFalse(reference.equals(other), "Objects with different 'scopeStr' values should not be equal");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("superEqualityFailureScenarios")
    void equals_superEqualityFailure(EqualityScenario scenario) {
        assertEquals(scenario.expected(), scenario.referenceSetup().equals(scenario.otherSetup()), scenario.description());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("allFieldsNullScenarios")
    void equals_allFieldsNull(EqualityScenario scenario) {
        assertEquals(scenario.expected(), scenario.referenceSetup().equals(scenario.otherSetup()), scenario.description());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("singleFieldDifferenceScenarios")
    void equals_singleFieldDifference(EqualityScenario scenario) {
        assertEquals(scenario.expected(), scenario.referenceSetup().equals(scenario.otherSetup()), scenario.description());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("multipleFieldsDifferenceScenarios")
    void equals_multipleFieldsDifference(EqualityScenario scenario) {
        assertEquals(scenario.expected(), scenario.referenceSetup().equals(scenario.otherSetup()), scenario.description());
    }

    @Test
    void equals_subclassInstance_returnsFalse() {
        SubInsert sub = new SubInsert();
        sub.setAs(reference.getAs());
        sub.setEnvEntryName(reference.getEnvEntryName());
        sub.setScopeStr(reference.getScopeStr());
        setSuperField(sub, "name", "modelName");
        assertFalse(reference.equals(sub), "An instance of a subclass should not be considered equal (class check fails)");
    }
}
