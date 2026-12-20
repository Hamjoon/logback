package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class IfModel_setBranchState_2_Test {

    private IfModel ifModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        ifModel = new IfModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        ifModel = null;
    }

    private static Stream<Arguments> trueCases() {
        // The JSON defines a single case where booleanProxy == true.
        return Stream.of(arguments(true));
    }

    private static Stream<Arguments> falseCases() {
        // The JSON defines a single case where booleanProxy == false.
        return Stream.of(arguments(false));
    }

    @Test
    @DisplayName("setBranchState(true) sets branchState to IF_BRANCH")
    void setBranchState_true_setsIfBranch() {
        // Given: a freshly created IfModel (branchState == null)
        // When
        ifModel.setBranchState(true);
        // Then
        assertEquals(IfModel.BranchState.IF_BRANCH, ifModel.getBranchState(), "branchState should be IF_BRANCH after passing true");
    }

    @Test
    @DisplayName("setBranchState(false) sets branchState to ELSE_BRANCH")
    void setBranchState_false_setsElseBranch() {
        // Given: a freshly created IfModel (branchState == null)
        // When
        ifModel.setBranchState(false);
        // Then
        assertEquals(IfModel.BranchState.ELSE_BRANCH, ifModel.getBranchState(), "branchState should be ELSE_BRANCH after passing false");
    }

    @Test
    @DisplayName("setBranchState(boolean) updates existing state")
    void setBranchState_updatesExistingState() {
        // Given: branchState is initially set to IF_BRANCH
        ifModel.setBranchState(true);
        assertEquals(IfModel.BranchState.IF_BRANCH, ifModel.getBranchState(), "pre‑condition: branchState should be IF_BRANCH");
        // When: we change it to false
        ifModel.setBranchState(false);
        // Then
        assertEquals(IfModel.BranchState.ELSE_BRANCH, ifModel.getBranchState(), "branchState should be updated to ELSE_BRANCH after passing false");
    }

    @Test
    @DisplayName("resetBranchState clears the branchState")
    void resetBranchState_clearsState() {
        // Given: a non‑null branchState
        ifModel.setBranchState(true);
        assertNotNull(ifModel.getBranchState(), "pre‑condition: branchState should not be null");
        // When
        ifModel.resetBranchState();
        // Then
        assertNull(ifModel.getBranchState(), "branchState should be null after reset");
    }

    /* --------------------------------------------------------------
     *  Group: testSetBranchStateTransition
     *  -------------------------------------------------------------- */
    @Test
    @DisplayName("setBranchState(boolean) updates existing state in sequence")
    void setBranchState_transition_updatesState() {
        // The JSON describes two sequential calls:
        // 1. false → ELSE_BRANCH
        // 2. true  → IF_BRANCH
        // Step 1
        ifModel.setBranchState(false);
        assertEquals(IfModel.BranchState.ELSE_BRANCH, ifModel.getBranchState(), "After first call with false, branchState should be ELSE_BRANCH");
        // Step 2
        ifModel.setBranchState(true);
        assertEquals(IfModel.BranchState.IF_BRANCH, ifModel.getBranchState(), "After second call with true, branchState should transition to IF_BRANCH");
    }

    /* --------------------------------------------------------------
     *  Group: testSetBranchStateAfterReset
     *  -------------------------------------------------------------- */
    @Test
    @DisplayName("setBranchState after reset works correctly")
    void setBranchState_afterReset_behaviour() {
        // The JSON defines a two‑step scenario:
        // 1. set true → IF_BRANCH, then reset → null
        // 2. set false → ELSE_BRANCH
        // ---- Part 1: set true and reset ----
        ifModel.setBranchState(true);
        assertEquals(IfModel.BranchState.IF_BRANCH, ifModel.getBranchState(), "Pre‑condition: branchState should be IF_BRANCH after setting true");
        ifModel.resetBranchState();
        assertNull(ifModel.getBranchState(), "branchState should be null after resetBranchState");
        // ---- Part 2: set false after reset ----
        ifModel.setBranchState(false);
        assertEquals(IfModel.BranchState.ELSE_BRANCH, ifModel.getBranchState(), "After reset, setting false should result in ELSE_BRANCH");
    }
}
