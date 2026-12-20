package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// No mocks are actually needed, but kept to match the template
@ExtendWith(MockitoExtension.class)
class IfModel_setBranchState_2_Test {

    private IfModel ifModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        ifModel = new IfModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        ifModel = null;
    }

    @Test
    @DisplayName("setBranchState(true) should set branchState to IF_BRANCH")
    void setBranchState_true_setsIfBranch() {
        // given
        assertNull(ifModel.getBranchState(), "Initial branchState should be null");
        // when
        ifModel.setBranchState(true);
        // then
        assertEquals(IfModel.BranchState.IF_BRANCH, ifModel.getBranchState(), "branchState must be IF_BRANCH after passing true");
    }

    @Test
    @DisplayName("setBranchState(false) should set branchState to ELSE_BRANCH")
    void setBranchState_false_setsElseBranch() {
        // given
        assertNull(ifModel.getBranchState(), "Initial branchState should be null");
        // when
        ifModel.setBranchState(false);
        // then
        assertEquals(IfModel.BranchState.ELSE_BRANCH, ifModel.getBranchState(), "branchState must be ELSE_BRANCH after passing false");
    }

    @Test
    @DisplayName("Calling setBranchState(boolean) twice updates the state accordingly")
    void setBranchState_multipleCalls_updatesState() {
        // first call with true
        ifModel.setBranchState(true);
        assertEquals(IfModel.BranchState.IF_BRANCH, ifModel.getBranchState(), "First call with true should set IF_BRANCH");
        // second call with false
        ifModel.setBranchState(false);
        assertEquals(IfModel.BranchState.ELSE_BRANCH, ifModel.getBranchState(), "Second call with false should set ELSE_BRANCH");
    }

    /**
     * Parameterized test for the single‑argument behaviour.
     *
     * @param booleanProxy the boolean argument passed to {@code setBranchState}
     * @param expectedState the expected {@link IfModel.BranchState} after the call
     */
    @ParameterizedTest(name = "setBranchState({0}) → expected {1}")
    @CsvSource({ "true, IF_BRANCH", "false, ELSE_BRANCH" })
    @DisplayName("setBranchState(boolean) should map true/false to the correct BranchState")
    void setBranchState_singleArgument_mapsToCorrectState(boolean booleanProxy, IfModel.BranchState expectedState) {
        // given: a fresh IfModel with no branch state set
        assertNull(ifModel.getBranchState(), "Initial branchState should be null before any call");
        // when: invoke the method with the supplied boolean
        ifModel.setBranchState(booleanProxy);
        // then: the internal branchState must match the expected enum constant
        assertEquals(expectedState, ifModel.getBranchState(), "branchState must be " + expectedState + " after passing " + booleanProxy);
    }

    /**
     * Test that a sequence of two calls (true then false) ends with ELSE_BRANCH.
     */
    @Test
    @DisplayName("setBranchState(true) followed by setBranchState(false) results in ELSE_BRANCH")
    void setBranchState_trueThenFalse_resultsInElseBranch() {
        // first call with true
        ifModel.setBranchState(true);
        assertEquals(IfModel.BranchState.IF_BRANCH, ifModel.getBranchState(), "After first call with true the state should be IF_BRANCH");
        // second call with false
        ifModel.setBranchState(false);
        assertEquals(IfModel.BranchState.ELSE_BRANCH, ifModel.getBranchState(), "After second call with false the state should be ELSE_BRANCH");
    }

    /**
     * Test that a sequence of two calls (false then true) ends with IF_BRANCH.
     */
    @Test
    @DisplayName("setBranchState(false) followed by setBranchState(true) results in IF_BRANCH")
    void setBranchState_falseThenTrue_resultsInIfBranch() {
        // first call with false
        ifModel.setBranchState(false);
        assertEquals(IfModel.BranchState.ELSE_BRANCH, ifModel.getBranchState(), "After first call with false the state should be ELSE_BRANCH");
        // second call with true
        ifModel.setBranchState(true);
        assertEquals(IfModel.BranchState.IF_BRANCH, ifModel.getBranchState(), "After second call with true the state should be IF_BRANCH");
    }

    /**
     * Additional sanity test: calling the method repeatedly with the same value
     * does not change the state after the first assignment.
     */
    @Test
    @DisplayName("Repeated calls with the same boolean keep the branchState unchanged")
    void setBranchState_repeatedSameValue_keepsState() {
        // set to IF_BRANCH
        ifModel.setBranchState(true);
        assertEquals(IfModel.BranchState.IF_BRANCH, ifModel.getBranchState(), "Initial true call should set IF_BRANCH");
        // repeat with true again
        ifModel.setBranchState(true);
        assertEquals(IfModel.BranchState.IF_BRANCH, ifModel.getBranchState(), "Repeated true call should keep IF_BRANCH");
        // now switch to ELSE_BRANCH
        ifModel.setBranchState(false);
        assertEquals(IfModel.BranchState.ELSE_BRANCH, ifModel.getBranchState(), "Switching to false should set ELSE_BRANCH");
        // repeat false again
        ifModel.setBranchState(false);
        assertEquals(IfModel.BranchState.ELSE_BRANCH, ifModel.getBranchState(), "Repeated false call should keep ELSE_BRANCH");
    }
}