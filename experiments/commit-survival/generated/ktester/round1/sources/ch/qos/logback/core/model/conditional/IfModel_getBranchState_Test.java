package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;

class IfModel_getBranchState_Test {

    private IfModel ifModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        ifModel = new IfModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the GC and make sure no stray state leaks between tests.
        ifModel = null;
    }

    static Stream<BranchState> enumBranchStateProvider() {
        // The current Logback implementation defines only IF_BRANCH and ELSE_BRANCH.
        // If additional values are added in the future they can be included here.
        return Stream.of(BranchState.IF_BRANCH, BranchState.ELSE_BRANCH);
    }

    @Test
    @DisplayName("Default branch state should be null")
    void defaultBranchStateIsNull() {
        // given – a newly created IfModel (handled in @BeforeEach)
        // when
        BranchState state = ifModel.getBranchState();
        // then
        assertNull(state, "BranchState of a fresh IfModel should be null");
    }

    @Test
    @DisplayName("Branch state set via enum setter is returned correctly")
    void branchStateSetByEnumIsReturned() {
        // given
        BranchState expected = BranchState.IF_BRANCH;
        // when
        ifModel.setBranchState(expected);
        BranchState actual = ifModel.getBranchState();
        // then
        assertEquals(expected, actual, "getBranchState() should return the value set by setBranchState(BranchState)");
    }

    @Test
    @DisplayName("Branch state set via boolean setter is returned (non‑null)")
    void branchStateSetByBooleanIsReturned() {
        // given
        // The boolean version maps true → IF_BRANCH, false → ELSE_BRANCH.
        boolean proxy = true;
        // when
        ifModel.setBranchState(proxy);
        BranchState actual = ifModel.getBranchState();
        // then
        assertNotNull(actual, "getBranchState() should not be null after setBranchState(boolean)");
    }

    @Test
    @DisplayName("Branch state is cleared after reset")
    void branchStateIsClearedAfterReset() {
        // given
        ifModel.setBranchState(BranchState.ELSE_BRANCH);
        assertNotNull(ifModel.getBranchState(), "Precondition: branchState must be non‑null");
        // when
        ifModel.resetBranchState();
        BranchState afterReset = ifModel.getBranchState();
        // then
        assertNull(afterReset, "BranchState should be null after resetBranchState() is invoked");
    }

    /**
     * Scenario: set true, then false – the final state must be FALSE.
     */
    @Test
    @DisplayName("Repeated boolean sets: true then false yields FALSE")
    void repeatedBooleanSetResultsInFalse() {
        // when
        ifModel.setBranchState(true);
        ifModel.setBranchState(false);
        BranchState finalState = ifModel.getBranchState();
        // then
        assertEquals(BranchState.ELSE_BRANCH, finalState, "After setting true then false, the final BranchState should be ELSE_BRANCH");
    }

    /**
     * Scenario: set a specific enum value then reset – the state must be null.
     */
    @Test
    @DisplayName("Set enum then reset yields null")
    void setEnumThenResetYieldsNull() {
        // when
        ifModel.setBranchState(BranchState.IF_BRANCH);
        ifModel.resetBranchState();
        BranchState afterReset = ifModel.getBranchState();
        // then
        assertNull(afterReset, "After setting a BranchState and resetting, getBranchState() should return null");
    }

    /**
     * Direct set with {@code BranchState.FALSE} – verify identity.
     */
    @Test
    @DisplayName("Direct set with FALSE returns FALSE")
    void directSetWithFalseReturnsFalse() {
        // when
        ifModel.setBranchState(BranchState.ELSE_BRANCH);
        BranchState actual = ifModel.getBranchState();
        // then
        assertEquals(BranchState.ELSE_BRANCH, actual, "When setBranchState(BranchState.ELSE_BRANCH) is invoked, getBranchState() should return ELSE_BRANCH");
    }
}
