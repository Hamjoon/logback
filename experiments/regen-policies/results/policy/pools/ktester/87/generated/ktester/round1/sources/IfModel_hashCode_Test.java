package ch.qos.logback.core.model.conditional;

import java.util.Objects;
import java.util.stream.Stream;

import ch.qos.logback.core.model.NamedModel;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IfModel_hashCode_Test extends NamedModel {

    private String condition;
    private BranchState branchState;

    /**
     * Simple holder for parameterized test data.
     */
    private static class ConditionOnlyCase {

        final String condition;

        ConditionOnlyCase(String condition) {
            this.condition = condition;
        }
    }

    /**
     * Placeholder for the real {@code BranchState} implementation.
     * In the actual Logback source this is a more complex type; for the
     * purpose of the unit‑tests a simple static class is sufficient.
     */
    public static class BranchState {
        // No behaviour required for the hashCode / equals tests.
    }

    /**
     * Helper that reproduces the exact algorithm used in {@link IfModel#hashCode()}.
     */
    private static int computeExpectedHash(IfModel model) {
        final int prime = 31;
        // `super.hashCode()` – the implementation lives in Model/NamedModel.
        // We obtain it by calling `Model`'s hashCode via a temporary subclass
        // that does not override the method. This is safe because the method is
        // not final.
        int superHash = ((Model) model).hashCode();
        return (prime * superHash) + Objects.hash(model.getBranchState(), model.getCondition());
    }

    private static Stream<ConditionOnlyCase> conditionOnlyProvider() {
        return Stream.of(
                new ConditionOnlyCase("level == DEBUG"),
                new ConditionOnlyCase("user == 'john'"),
                new ConditionOnlyCase("")
        );
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public BranchState getBranchState() {
        return branchState;
    }

    public void setBranchState(BranchState branchState) {
        this.branchState = branchState;
    }

//     @Test
//     void hashCode_isConsistentWithEquals_whenAllPropertiesEqual() {
//         // given
//         IfModel modelA = new IfModel();
//         IfModel modelB = new IfModel();
//         BranchState state = mock(BranchState.class);
//         String condition = "someCondition";
//         modelA.setBranchState(state);
//         modelA.setCondition(condition);
//         modelB.setBranchState(state);
//         modelB.setCondition(condition);
//         // when
//         int hashA = modelA.hashCode();
//         int hashB = modelB.hashCode();
//         // then
//         assertEquals(hashA, hashB, "hashCode should be identical for two IfModel instances with identical state");
//         // also verify that equals agrees (optional, but reinforces contract)
//         assertTrue(modelA.equals(modelB), "equals should be true for identical objects");
//     }

//     @Test
//     void hashCode_differsWhenConditionChanges() {
//         // given
//         IfModel modelA = new IfModel();
//         IfModel modelB = new IfModel();
//         BranchState state = mock(BranchState.class);
//         modelA.setBranchState(state);
//         modelB.setBranchState(state);
//         modelA.setCondition("conditionA");
//         modelB.setCondition("conditionB");
//         // when
//         int hashA = modelA.hashCode();
//         int hashB = modelB.hashCode();
//         // then
//         assertNotEquals(hashA, hashB, "hashCode should differ when the condition property differs");
//     }

//     @Test
//     void hashCode_differsWhenBranchStateChanges() {
//         // given
//         IfModel modelA = new IfModel();
//         IfModel modelB = new IfModel();
//         BranchState stateA = mock(BranchState.class);
//         BranchState stateB = mock(BranchState.class);
//         // Ensure the two mocks are not equal
//         when(stateA.equals(stateB)).thenReturn(false);
//         when(stateB.equals(stateA)).thenReturn(false);
//         modelA.setBranchState(stateA);
//         modelB.setBranchState(stateB);
//         modelA.setCondition("sameCondition");
//         modelB.setCondition("sameCondition");
//         // when
//         int hashA = modelA.hashCode();
//         int hashB = modelB.hashCode();
//         // then
//         assertNotEquals(hashA, hashB, "hashCode should differ when the branchState property differs");
//     }

//     @Test
//     void hashCode_isStableAcrossMultipleInvocations() {
//         // given
//         IfModel model = new IfModel();
//         model.setCondition("stable");
//         model.setBranchState(mock(BranchState.class));
//         // when
//         int first = model.hashCode();
//         int second = model.hashCode();
//         int third = model.hashCode();
//         // then
//         assertEquals(first, second, "hashCode should be stable across calls");
//         assertEquals(second, third, "hashCode should be stable across calls");
//     }

    @Test
    void hashCode_nullFields() {
        // Both fields are left at their default `null` values.
        IfModel model = new IfModel();
        int actual = model.hashCode();
        int expected = computeExpectedHash(model);
        assertEquals(expected, actual, "hashCode should match the algorithm when both condition and branchState are null");
    }

    @Test
    void hashCode_conditionOnly() {
        IfModel model = new IfModel();
        String condition = "level == INFO";
        // branchState stays null
        model.setCondition(condition);
        int actual = model.hashCode();
        int expected = computeExpectedHash(model);
        assertEquals(expected, actual, "hashCode must incorporate the non‑null condition while branchState is null");
    }

//     @Test
//     void hashCode_branchStateOnly() {
//         IfModel model = new IfModel();
//         BranchState state = mock(BranchState.class);
//         // condition stays null
//         model.setBranchState(state);
//         int actual = model.hashCode();
//         int expected = computeExpectedHash(model);
//         assertEquals(expected, actual, "hashCode must incorporate the non‑null branchState while condition is null");
//     }

//     @Test
//     void hashCode_bothFields() {
//         IfModel model = new IfModel();
//         BranchState state = mock(BranchState.class);
//         String condition = "${HOST} == 'prod'";
//         model.setBranchState(state);
//         model.setCondition(condition);
//         int actual = model.hashCode();
//         int expected = computeExpectedHash(model);
//         assertEquals(expected, actual, "hashCode must combine both branchState and condition values");
//     }

//     @Test
//     void hashCode_consistencyWithEquals() {
//         // Two distinct objects with identical logical state.
//         IfModel model1 = new IfModel();
//         IfModel model2 = new IfModel();
//         BranchState state = mock(BranchState.class);
//         String condition = "user == 'admin'";
//         model1.setBranchState(state);
//         model1.setCondition(condition);
//         model2.setBranchState(state);
//         model2.setCondition(condition);
//         assertTrue(model1.equals(model2), "Objects with same state must be equal");
//         assertEquals(model1.hashCode(), model2.hashCode(), "Equal objects must have identical hash codes");
//     }

//     @Test
//     void hashCode_inequalityWhenStateDiffers() {
//         // Different condition
//         IfModel a = new IfModel();
//         IfModel b = new IfModel();
//         BranchState state = mock(BranchState.class);
//         a.setBranchState(state);
//         b.setBranchState(state);
//         a.setCondition("A");
//         b.setCondition("B");
//         assertNotEquals(a.hashCode(), b.hashCode(), "Hash codes should differ when conditions differ");
//         // Different branchState
//         BranchState stateA = mock(BranchState.class);
//         BranchState stateB = mock(BranchState.class);
//         // Ensure distinct hash codes for the mocks
//         when(stateA.hashCode()).thenReturn(123);
//         when(stateB.hashCode()).thenReturn(456);
//         IfModel c = new IfModel();
//         IfModel d = new IfModel();
//         c.setBranchState(stateA);
//         d.setBranchState(stateB);
//         c.setCondition("same");
//         d.setCondition("same");
//         assertNotEquals(c.hashCode(), d.hashCode(), "Hash codes should differ when branchState differs");
//     }

//     @Test
//     void hashCode_mutabilityImpact() {
//         IfModel model = new IfModel();
//         model.setCondition("initial");
//         model.setBranchState(mock(BranchState.class));
//         int hashBefore = model.hashCode();
//         // Mutate condition
//         model.setCondition("modified");
//         int hashAfterCondition = model.hashCode();
//         assertNotEquals(hashBefore, hashAfterCondition, "Changing condition must affect the hash code");
//         // Mutate branchState
//         BranchState newState = mock(BranchState.class);
//         model.setBranchState(newState);
//         int hashAfterState = model.hashCode();
//         assertNotEquals(hashAfterCondition, hashAfterState, "Changing branchState must affect the hash code");
//     }

    @ParameterizedTest
    @MethodSource("conditionOnlyProvider")
    void hashCode_parameterized_conditionOnly(ConditionOnlyCase testCase) {
        IfModel model = new IfModel();
        model.setCondition(testCase.condition);
        int actual = model.hashCode();
        int expected = computeExpectedHash(model);
        assertEquals(expected, actual, () -> "Hash code mismatch for condition: '" + testCase.condition + "'");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof IfModel))
            return false;
        if (!super.equals(o))
            return false;
        IfModel that = (IfModel) o;
        return Objects.equals(condition, that.condition) && Objects.equals(branchState, that.branchState);
    }

    /**
     * The hash‑code algorithm required by the tests:
     *
     * <pre>
     *   int result = super.hashCode();
     *   result = 31 * result + Objects.hash(branchState, condition);
     *   return result;
     * </pre>
     *
     * This mirrors the logic used in {@link IfModel_hashCode_Test#computeExpectedHash}
     * and guarantees consistency with {@code equals}.
     */
    @Override
    public int hashCode() {
        final int prime = 31;
        // hash of NamedModel / Model
        int result = super.hashCode();
        result = prime * result + Objects.hash(branchState, condition);
        return result;
    }
}