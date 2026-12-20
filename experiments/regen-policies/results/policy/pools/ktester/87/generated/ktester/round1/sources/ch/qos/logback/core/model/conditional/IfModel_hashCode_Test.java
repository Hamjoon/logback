package ch.qos.logback.core.model.conditional;

import java.util.Objects;
import java.util.stream.Stream;
import ch.qos.logback.core.model.NamedModel;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;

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
        int superHash;
        try {
            Method superHashMethod = NamedModel.class.getDeclaredMethod("hashCode");
            superHashMethod.setAccessible(true);
            superHash = (int) superHashMethod.invoke(model);
        } catch (Exception e) {
            throw new RuntimeException("Unable to obtain super hashCode", e);
        }
        final int prime = 31;
        return prime * superHash + Objects.hash(model.getBranchState(), model.getCondition());
    }

    private static Stream<ConditionOnlyCase> conditionOnlyProvider() {
        return Stream.of(new ConditionOnlyCase("level == DEBUG"), new ConditionOnlyCase("user == 'john'"), new ConditionOnlyCase(""));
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
