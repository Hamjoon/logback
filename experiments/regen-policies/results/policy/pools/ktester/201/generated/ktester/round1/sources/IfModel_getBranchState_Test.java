package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;

class IfModel_getBranchState_Test {

    private IfModel ifModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid cross‑test pollution.
        ifModel = new IfModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – not strictly required but keeps the
        // intent clear.
        ifModel = null;
    }

    @Test
    @DisplayName("Default branch state is null")
    void defaultBranchStateIsNull() {
        // Given – a newly constructed IfModel (handled in @BeforeEach)
        // When
        BranchState state = ifModel.getBranchState();
        // Then
        assertNull(state, "BranchState should be null for a freshly created IfModel");
    }

    @Test
    @DisplayName("setBranchState(BranchState) stores the supplied state")
    void setBranchStateWithEnum() {
        // Given
        BranchState expected = BranchState.IF_BRANCH;
        // When
        ifModel.setBranchState(expected);
        BranchState actual = ifModel.getBranchState();
        // Then
        assertEquals(expected, actual, "getBranchState() should return the value previously set via setBranchState(BranchState)");
    }

    @Test
    @DisplayName("setBranchState(boolean) maps true → IF_BRANCH, false → ELSE_BRANCH")
    void setBranchStateWithBoolean() {
        // When true is supplied
        ifModel.setBranchState(true);
        BranchState trueState = ifModel.getBranchState();
        // Then
        assertEquals(BranchState.IF_BRANCH, trueState, "true should map to BranchState.IF_BRANCH");
        // When false is supplied
        ifModel.setBranchState(false);
        BranchState falseState = ifModel.getBranchState();
        // Then
        assertEquals(BranchState.ELSE_BRANCH, falseState, "false should map to BranchState.ELSE_BRANCH");
    }

    @Test
    @DisplayName("resetBranchState() clears the stored branch state")
    void resetBranchStateClearsState() {
        // Given a non‑null state
        ifModel.setBranchState(BranchState.IF_BRANCH);
        assertNotNull(ifModel.getBranchState(), "Precondition: branch state must be non‑null");
        // When
        ifModel.resetBranchState();
        // Then
        assertNull(ifModel.getBranchState(), "resetBranchState() should clear the branch state, making getBranchState() return null");
    }
}