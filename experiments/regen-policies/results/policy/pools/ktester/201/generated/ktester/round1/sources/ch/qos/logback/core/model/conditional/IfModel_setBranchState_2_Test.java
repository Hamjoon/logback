package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class IfModel_setBranchState_2_Test {

    /**
     * Instance of the class under test, created before each test method.
     */
    private IfModel ifModel;

    /**
     * Creates a fresh {@link IfModel} before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        ifModel = new IfModel();
        // Ensure a clean state; the default constructor sets branchState to {@code null}.
        // optional – guarantees a known starting point.
        ifModel.resetBranchState();
    }

    /**
     * Clears the reference after each test to help garbage collection.
     */
    @AfterEach
    void teardownAfterEach() {
        ifModel = null;
    }

    /**
     * Provides the basic true/false → BranchState mapping.
     */
    private static Stream<Arguments> booleanToBranchStateProvider() {
        return Stream.of(Arguments.of(true, IfModel.BranchState.IF_BRANCH), Arguments.of(false, IfModel.BranchState.ELSE_BRANCH));
    }

    /**
     * Provides the same mapping together with the opposite value for overwrite tests.
     */
    private static Stream<Arguments> overwriteProvider() {
        return Stream.of(Arguments.of(true, false, IfModel.BranchState.IF_BRANCH), Arguments.of(false, true, IfModel.BranchState.ELSE_BRANCH));
    }

    /**
     * Verifies that passing {@code true} sets the branch state to {@link IfModel.BranchState#IF_BRANCH}.
     */
    @Test
    void setBranchState_true_mapsToIfBranch() {
        // Given: a fresh IfModel instance (already prepared in @BeforeEach)
        // When
        ifModel.setBranchState(true);
        // Then
        assertEquals(IfModel.BranchState.IF_BRANCH, ifModel.getBranchState(), "Branch state should be IF_BRANCH when boolean argument is true");
    }

    /**
     * Verifies that passing {@code false} sets the branch state to {@link IfModel.BranchState#ELSE_BRANCH}.
     */
    @Test
    void setBranchState_false_mapsToElseBranch() {
        // Given: a fresh IfModel instance (already prepared in @BeforeEach)
        // When
        ifModel.setBranchState(false);
        // Then
        assertEquals(IfModel.BranchState.ELSE_BRANCH, ifModel.getBranchState(), "Branch state should be ELSE_BRANCH when boolean argument is false");
    }

    /**
     * Ensures that a previous state is overwritten by a subsequent call.
     */
    @Test
    void setBranchState_overwritesPreviousState() {
        // Given: set an initial state
        ifModel.setBranchState(true);
        assertEquals(IfModel.BranchState.IF_BRANCH, ifModel.getBranchState(), "Pre‑condition: state should be IF_BRANCH");
        // When: change the state with a different boolean value
        ifModel.setBranchState(false);
        // Then
        assertEquals(IfModel.BranchState.ELSE_BRANCH, ifModel.getBranchState(), "Branch state should be updated to ELSE_BRANCH after calling setBranchState(false)");
    }

    @ParameterizedTest(name = "setBranchState({0}) → {1}")
    @MethodSource("booleanToBranchStateProvider")
    void setBranchState_mapsCorrectly(boolean flag, IfModel.BranchState expected) {
        // When
        ifModel.setBranchState(flag);
        // Then
        assertEquals(expected, ifModel.getBranchState(), () -> "Branch state should be " + expected + " when boolean argument is " + flag);
    }

    @ParameterizedTest(name = "idempotent call with {0}")
    @MethodSource("booleanToBranchStateProvider")
    void setBranchState_idempotent(boolean flag, IfModel.BranchState expected) {
        // First call
        ifModel.setBranchState(flag);
        assertEquals(expected, ifModel.getBranchState(), "Pre‑condition: first call must set the expected state.");
        // Second call with the same flag
        ifModel.setBranchState(flag);
        assertEquals(expected, ifModel.getBranchState(), "Calling setBranchState(" + flag + ") twice should keep the state unchanged.");
    }

    @ParameterizedTest(name = "after reset, setBranchState({0}) → {1}")
    @MethodSource("booleanToBranchStateProvider")
    void setBranchState_afterReset(boolean flag, IfModel.BranchState expected) {
        // Simulate a previous usage
        ifModel.setBranchState(!flag);
        // Reset to null
        ifModel.resetBranchState();
        // Verify that the internal field is indeed null (using reflection because the field is package‑private)
        try {
            Field f = IfModel.class.getDeclaredField("branchState");
            f.setAccessible(true);
            assertNull(f.get(ifModel), "branchState should be null after resetBranchState()");
        } catch (ReflectiveOperationException e) {
            fail("Reflection failed while checking branchState field", e);
        }
        // When
        ifModel.setBranchState(flag);
        // Then
        assertEquals(expected, ifModel.getBranchState(), "After reset, branch state must be set according to the boolean argument.");
    }

    @Test
    void setBranchState_rapidSequence_trueFalseTrue_resultsInIfBranch() {
        // true
        ifModel.setBranchState(true);
        assertEquals(IfModel.BranchState.IF_BRANCH, ifModel.getBranchState(), "State after first true should be IF_BRANCH");
        // false
        ifModel.setBranchState(false);
        assertEquals(IfModel.BranchState.ELSE_BRANCH, ifModel.getBranchState(), "State after false should be ELSE_BRANCH");
        // true again
        ifModel.setBranchState(true);
        assertEquals(IfModel.BranchState.IF_BRANCH, ifModel.getBranchState(), "Final state after true → false → true sequence should be IF_BRANCH");
    }

    @Test
    void setBranchState_doesNotAlterCondition() {
        // Arrange: set a condition string first
        String condition = "${env}";
        ifModel.setCondition(condition);
        assertEquals(condition, ifModel.getCondition(), "Pre‑condition: condition must be set correctly.");
        // Act: change branch state
        ifModel.setBranchState(true);
        // Assert: condition unchanged, branch state updated
        assertEquals(condition, ifModel.getCondition(), "Calling setBranchState must not modify the previously set condition.");
        assertEquals(IfModel.BranchState.IF_BRANCH, ifModel.getBranchState(), "Branch state should be IF_BRANCH after calling setBranchState(true).");
    }
}
