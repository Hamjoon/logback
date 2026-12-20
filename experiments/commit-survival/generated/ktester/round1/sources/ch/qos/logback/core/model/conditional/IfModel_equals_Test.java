package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;

class IfModel_equals_Test {

    private IfModel modelA;

    private IfModel modelB;

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances before each test
        modelA = new IfModel();
        modelB = new IfModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly necessary)
        modelA = null;
        modelB = null;
    }

    /* --------------------------------------------------------------------- */
    private static BranchState trueState() {
        BranchState[] values = BranchState.values();
        return values.length > 0 ? values[0] : null;
    }

    private static BranchState falseState() {
        BranchState[] values = BranchState.values();
        return values.length > 1 ? values[1] : null;
    }

    @Test
    void equals_isReflexive() {
        assertTrue(modelA.equals(modelA), "An object must be equal to itself");
    }

    @Test
    void equals_returnsFalseWhenComparedWithNull() {
        assertFalse(modelA.equals(null), "An object must not be equal to null");
    }

    @Test
    void equals_returnsFalseWhenComparedWithDifferentClass() {
        assertFalse(modelA.equals("some string"), "An object must not be equal to an instance of a different class");
    }

    @Test
    void equals_considersSuperEquals() {
        // Assuming Model's equals checks some internal state; we rely on the default behaviour.
        // Two freshly created models without any state set should be equal according to super.equals().
        assertTrue(modelA.equals(modelB), "Two freshly created identical models should be equal");
    }

    @Test
    void equals_returnsTrueWhenAllRelevantFieldsMatch() {
        modelA.setCondition("condition");
        modelA.setBranchState(trueState());
        modelB.setCondition("condition");
        modelB.setBranchState(trueState());
        assertTrue(modelA.equals(modelB), "Models with identical condition and branchState must be equal");
    }

    @Test
    void equals_returnsFalseWhenConditionDiffers() {
        modelA.setCondition("conditionA");
        modelA.setBranchState(trueState());
        // different
        modelB.setCondition("conditionB");
        modelB.setBranchState(trueState());
        assertFalse(modelA.equals(modelB), "Models with different conditions must not be equal");
    }

    @Test
    void equals_returnsFalseWhenBranchStateDiffers() {
        modelA.setCondition("sameCondition");
        modelA.setBranchState(trueState());
        modelB.setCondition("sameCondition");
        // different
        modelB.setBranchState(falseState());
        assertFalse(modelA.equals(modelB), "Models with different branchState must not be equal");
    }

    @Test
    void equals_isSymmetric() {
        modelA.setCondition("cond");
        modelA.setBranchState(trueState());
        modelB.setCondition("cond");
        modelB.setBranchState(trueState());
        assertTrue(modelA.equals(modelB) && modelB.equals(modelA), "Equality must be symmetric");
    }

    @Test
    void equals_isTransitive() {
        IfModel modelC = new IfModel();
        modelA.setCondition("cond");
        modelA.setBranchState(trueState());
        modelB.setCondition("cond");
        modelB.setBranchState(trueState());
        modelC.setCondition("cond");
        modelC.setBranchState(trueState());
        assertTrue(modelA.equals(modelB), "A equals B");
        assertTrue(modelB.equals(modelC), "B equals C");
        assertTrue(modelA.equals(modelC), "A equals C (transitivity)");
    }
}
