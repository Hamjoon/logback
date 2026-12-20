package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class InsertFromJNDIModel_hashCode_Test {

    private InsertFromJNDIModel modelA;

    private InsertFromJNDIModel modelB;

    /**
     * Simple data holder used by the parameterised tests.
     */
    private static class HashCodeScenario {

        final String description;

        final String as;

        final String envEntryName;

        final String scopeStr;

        HashCodeScenario(String description, String as, String envEntryName, String scopeStr) {
            this.description = description;
            this.as = as;
            this.envEntryName = envEntryName;
            this.scopeStr = scopeStr;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        modelA = new InsertFromJNDIModel();
        modelB = new InsertFromJNDIModel();
        // Initialise both instances with identical state
        modelA.setAs("myAs");
        modelA.setEnvEntryName("myEnvEntry");
        modelA.setScopeStr("myScope");
        modelB.setAs("myAs");
        modelB.setEnvEntryName("myEnvEntry");
        modelB.setScopeStr("myScope");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern clear
        modelA = null;
        modelB = null;
    }

    /**
     * Creates a new {@link InsertFromJNDIModel} and sets the three
     * configurable fields according to the supplied arguments.
     */
    private static InsertFromJNDIModel createModel(String as, String envEntryName, String scopeStr) {
        InsertFromJNDIModel m = new InsertFromJNDIModel();
        if (as != null) {
            m.setAs(as);
        }
        if (envEntryName != null) {
            m.setEnvEntryName(envEntryName);
        }
        if (scopeStr != null) {
            m.setScopeStr(scopeStr);
        }
        return m;
    }

    private static Stream<Arguments> singleFieldScenarios() {
        return Stream.of(Arguments.of(new HashCodeScenario("Only 'as' is non‑null", "myAs", null, null)), Arguments.of(new HashCodeScenario("Only 'envEntryName' is non‑null", null, "myEnv", null)), Arguments.of(new HashCodeScenario("Only 'scopeStr' is non‑null", null, null, "myScope")));
    }

    private static Stream<Arguments> twoFieldScenarios() {
        return Stream.of(Arguments.of(new HashCodeScenario("Fields 'as' and 'envEntryName' are set", "asValue", "envValue", null)), Arguments.of(new HashCodeScenario("Fields 'as' and 'scopeStr' are set", "asValue", null, "scopeValue")), Arguments.of(new HashCodeScenario("Fields 'envEntryName' and 'scopeStr' are set", null, "envValue", "scopeValue")));
    }

    private static Stream<Arguments> emptyStringScenarios() {
        return Stream.of(Arguments.of(new HashCodeScenario("Only 'as' is empty string", "", null, null)), Arguments.of(new HashCodeScenario("Only 'envEntryName' is empty string", null, "", null)), Arguments.of(new HashCodeScenario("Only 'scopeStr' is empty string", null, null, "")));
    }

    private static Stream<Arguments> specialCharScenarios() {
        return Stream.of(Arguments.of(new HashCodeScenario("Unicode characters in 'as'", "äöüß", null, null)), Arguments.of(new HashCodeScenario("XML‑like special characters in 'envEntryName'", null, "<env>&\"", null)), Arguments.of(new HashCodeScenario("Whitespace and tab in 'scopeStr'", null, null, "space and\t tab")), Arguments.of(new HashCodeScenario("All fields contain punctuation / control characters", "!@#$%^&*()", "[]{};:',.<>?", "\n\r")));
    }

    @Test
    void hashCode_isConsistentAcrossInvocations() {
        int first = modelA.hashCode();
        int second = modelA.hashCode();
        assertEquals(first, second, "hashCode should be consistent on repeated calls");
    }

    @Test
    void hashCode_isEqualForEqualObjects() {
        // Objects are equal according to the contract of equals (implementation not shown)
        assertTrue(modelA.equals(modelB), "Objects with identical state should be equal");
        assertEquals(modelA.hashCode(), modelB.hashCode(), "Equal objects must have identical hashCode values");
    }

    @Test
    void hashCode_differsWhenAsChanges() {
        int originalHash = modelA.hashCode();
        modelA.setAs("differentAs");
        int newHash = modelA.hashCode();
        assertNotEquals(originalHash, newHash, "Changing 'as' should affect the hashCode");
    }

    @Test
    void hashCode_differsWhenEnvEntryNameChanges() {
        int originalHash = modelA.hashCode();
        modelA.setEnvEntryName("differentEnvEntry");
        int newHash = modelA.hashCode();
        assertNotEquals(originalHash, newHash, "Changing 'envEntryName' should affect the hashCode");
    }

    @Test
    void hashCode_differsWhenScopeStrChanges() {
        int originalHash = modelA.hashCode();
        modelA.setScopeStr("differentScope");
        int newHash = modelA.hashCode();
        assertNotEquals(originalHash, newHash, "Changing 'scopeStr' should affect the hashCode");
    }

    @Test
    void hashCode_allFieldsNull_isDeterministicAndEqualForIdenticalObjects() {
        InsertFromJNDIModel m1 = createModel(null, null, null);
        InsertFromJNDIModel m2 = createModel(null, null, null);
        int h1 = m1.hashCode();
        // repeat to check consistency
        int h2 = m1.hashCode();
        assertEquals(h1, h2, "hashCode should be consistent across multiple invocations");
        assertEquals(m1.hashCode(), m2.hashCode(), "Two objects with all fields null must have identical hashCode values");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("singleFieldScenarios")
    void hashCode_singleNonNullField_variations(HashCodeScenario scenario) {
        InsertFromJNDIModel m1 = createModel(scenario.as, scenario.envEntryName, scenario.scopeStr);
        InsertFromJNDIModel m2 = createModel(scenario.as, scenario.envEntryName, scenario.scopeStr);
        // identical objects → identical hashCode
        assertEquals(m1.hashCode(), m2.hashCode(), "Identical objects (single field set) must have the same hashCode");
        // change the field to a different value → hashCode must differ
        InsertFromJNDIModel altered = createModel(scenario.as != null ? scenario.as + "_diff" : null, scenario.envEntryName != null ? scenario.envEntryName + "_diff" : null, scenario.scopeStr != null ? scenario.scopeStr + "_diff" : null);
        assertNotEquals(m1.hashCode(), altered.hashCode(), "Changing the only set field must affect the hashCode");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("twoFieldScenarios")
    void hashCode_twoFieldsSet_variations(HashCodeScenario scenario) {
        InsertFromJNDIModel m1 = createModel(scenario.as, scenario.envEntryName, scenario.scopeStr);
        InsertFromJNDIModel m2 = createModel(scenario.as, scenario.envEntryName, scenario.scopeStr);
        assertEquals(m1.hashCode(), m2.hashCode(), "Objects with the same two non‑null fields must have identical hashCode");
        // mutate one of the set fields – hashCode should change
        InsertFromJNDIModel mutated = createModel(scenario.as != null ? scenario.as + "_changed" : null, scenario.envEntryName != null ? scenario.envEntryName + "_changed" : null, scenario.scopeStr != null ? scenario.scopeStr + "_changed" : null);
        assertNotEquals(m1.hashCode(), mutated.hashCode(), "Altering any of the two set fields must change the hashCode");
    }

    @Test
    void hashCode_allThreeFieldsSet_identicalObjectsProduceSameHash() {
        InsertFromJNDIModel m1 = createModel("A", "E", "S");
        InsertFromJNDIModel m2 = createModel("A", "E", "S");
        assertEquals(m1.hashCode(), m2.hashCode(), "Two objects with identical non‑null values for all fields must have the same hashCode");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("emptyStringScenarios")
    void hashCode_emptyStringVariations(HashCodeScenario scenario) {
        InsertFromJNDIModel m1 = createModel(scenario.as, scenario.envEntryName, scenario.scopeStr);
        InsertFromJNDIModel m2 = createModel(scenario.as, scenario.envEntryName, scenario.scopeStr);
        assertEquals(m1.hashCode(), m2.hashCode(), "Empty strings are valid non‑null values and must be incorporated into the hashCode");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("specialCharScenarios")
    void hashCode_specialCharacters_variations(HashCodeScenario scenario) {
        InsertFromJNDIModel m1 = createModel(scenario.as, scenario.envEntryName, scenario.scopeStr);
        InsertFromJNDIModel m2 = createModel(scenario.as, scenario.envEntryName, scenario.scopeStr);
        assertEquals(m1.hashCode(), m2.hashCode(), "Objects containing special characters must produce deterministic hashCodes");
    }

    @Test
    void hashCode_mutationChangesValue() {
        // initial state: only 'as' set
        InsertFromJNDIModel m = createModel("initial", null, null);
        int initialHash = m.hashCode();
        // mutate 'as'
        m.setAs("changed");
        int afterChangeHash = m.hashCode();
        assertNotEquals(initialHash, afterChangeHash, "Changing a field must result in a different hashCode");
        // mutate back to null
        m.setAs(null);
        int backToNullHash = m.hashCode();
        assertNotEquals(afterChangeHash, backToNullHash, "Setting a previously non‑null field back to null must change the hashCode");
    }

    @Test
    void hashCode_multipleInvocationsWithoutStateChange_areDeterministic() {
        InsertFromJNDIModel m = createModel(null, "first", null);
        int first = m.hashCode();
        int second = m.hashCode();
        int third = m.hashCode();
        assertEquals(first, second, "hashCode must be deterministic across calls");
        assertEquals(second, third, "hashCode must be deterministic across calls");
    }
}