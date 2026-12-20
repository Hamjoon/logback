package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Objects;
import java.util.stream.Stream;
import java.util.function.Supplier;

class InsertFromJNDIModel_hashCode_Test {

    private InsertFromJNDIModel modelA;

    private InsertFromJNDIModel modelB;

    @BeforeEach
    void setupBeforeEach() {
        // Create two fresh instances for each test
        modelA = new InsertFromJNDIModel();
        modelB = new InsertFromJNDIModel();
        // Initialise them with identical values
        modelA.setAs("myAs");
        modelA.setEnvEntryName("myEnv");
        modelA.setScopeStr("myScope");
        modelB.setAs("myAs");
        modelB.setEnvEntryName("myEnv");
        modelB.setScopeStr("myScope");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the pattern consistent
        modelA = null;
        modelB = null;
    }

    /**
     * Supplies different ways of constructing an {@link InsertFromJNDIModel}
     * instance for the consistency test.  Currently only the default constructor
     * is required, but the supplier pattern makes the test easily extensible.
     */
    private static Stream<Supplier<InsertFromJNDIModel>> modelSuppliers() {
        return Stream.of(// fresh instance, no fields set
        InsertFromJNDIModel::new);
    }

    @Test
    @DisplayName("hashCode should be consistent across multiple invocations")
    void hashCode_isConsistent() {
        int first = modelA.hashCode();
        int second = modelA.hashCode();
        assertEquals(first, second, "hashCode must return the same value on repeated calls");
    }

    @Test
    @DisplayName("Two equal objects must have the same hashCode")
    void equalObjects_haveSameHashCode() {
        assertEquals(modelA, modelB, "Objects with identical state should be equal");
        assertEquals(modelA.hashCode(), modelB.hashCode(), "Equal objects must produce identical hashCode values");
    }

    @Test
    @DisplayName("Changing a field should affect the hashCode")
    void hashCode_changesWhenFieldChanges() {
        int originalHash = modelA.hashCode();
        // Change one field
        modelA.setAs("differentAs");
        int newHash = modelA.hashCode();
        assertNotEquals(originalHash, newHash, "Altering a field that participates in hashCode computation must change the hashCode");
    }

    @Test
    @DisplayName("All three fields participate in the hashCode calculation")
    void hashCode_allFieldsParticipate() {
        int baseHash = modelA.hashCode();
        // Change envEntryName only
        modelA.setEnvEntryName("differentEnv");
        int hashAfterEnvChange = modelA.hashCode();
        assertNotEquals(baseHash, hashAfterEnvChange, "Changing envEntryName should affect the hashCode");
        // Reset and change scopeStr only
        // back to original
        modelA.setEnvEntryName("myEnv");
        modelA.setScopeStr("differentScope");
        int hashAfterScopeChange = modelA.hashCode();
        assertNotEquals(baseHash, hashAfterScopeChange, "Changing scopeStr should affect the hashCode");
    }

    @ParameterizedTest(name = "[{index}] hashCode deterministic for model created by {0}")
    @MethodSource("modelSuppliers")
    @DisplayName("hashCode is deterministic for freshly created instances")
    void hashCode_consistency(Supplier<InsertFromJNDIModel> modelSupplier) {
        // GIVEN a newly created model (no state modifications)
        InsertFromJNDIModel model = modelSupplier.get();
        // WHEN hashCode is invoked twice
        int first = model.hashCode();
        int second = model.hashCode();
        // THEN the two results must be identical
        assertEquals(first, second, "Two successive calls to model.hashCode() must return the same integer value");
    }
}
