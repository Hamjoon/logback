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
        // Create a fresh instance for each test to avoid state leakage.
        ifModel = new IfModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference; not strictly required but keeps the pattern clear.
        ifModel = null;
    }

    @Test
    @DisplayName("getBranchState() returns null for a newly created IfModel")
    void shouldReturnNullInitially() {
        // Given – a freshly constructed IfModel (handled in @BeforeEach)
        // When
        BranchState result = ifModel.getBranchState();
        // Then
        assertNull(result, "BranchState should be null before any explicit setting");
    }

    @Test
    @DisplayName("getBranchState() returns the state set via setBranchState(BranchState)")
    void shouldReturnStateSetByEnumMethod() {
        // Given
        // a custom enum constant – using IF_BRANCH as a concrete value
        BranchState expected = BranchState.IF_BRANCH;
        // When
        ifModel.setBranchState(expected);
        BranchState actual = ifModel.getBranchState();
        // Then
        assertSame(expected, actual, "getBranchState() should return the exact BranchState instance that was set");
    }

    @Test
    @DisplayName("getBranchState() returns null after resetBranchState()")
    void shouldReturnNullAfterReset() {
        // Given – set a state first
        ifModel.setBranchState(BranchState.ELSE_BRANCH);
        assertNotNull(ifModel.getBranchState(), "Pre‑condition: branchState must be non‑null");
        // When
        ifModel.resetBranchState();
        // Then
        assertNull(ifModel.getBranchState(), "BranchState should be null after resetBranchState() is invoked");
    }

    @Test
    @DisplayName("getBranchState() reflects boolean proxy setter")
    void shouldReflectBooleanSetter() {
        // Given – the boolean proxy method is documented to map true → IF_BRANCH,
        // false → ELSE_BRANCH (this is the typical contract in Logback). We verify both.
        ifModel.setBranchState(true);
        BranchState afterTrue = ifModel.getBranchState();
        // When
        ifModel.setBranchState(false);
        BranchState afterFalse = ifModel.getBranchState();
        // Then
        assertEquals(BranchState.IF_BRANCH, afterTrue, "Boolean true should map to IF_BRANCH");
        assertEquals(BranchState.ELSE_BRANCH, afterFalse, "Boolean false should map to ELSE_BRANCH");
    }

    @ParameterizedTest(name = "setBranchState(boolean) with {0} should map to {1}")
    @CsvSource({ "true, IF_BRANCH", "false, ELSE_BRANCH" })
    @DisplayName("boolean proxy setter maps to the correct BranchState")
    void shouldMapBooleanToBranchState(boolean flag, BranchState expected) {
        // When
        ifModel.setBranchState(flag);
        BranchState actual = ifModel.getBranchState();
        // Then
        assertEquals(expected, actual, () -> "boolean " + flag + " should map to " + expected);
    }

    @Test
    @DisplayName("resetBranchState() clears state after boolean true")
    void shouldReturnNullAfterResetFollowingBooleanTrue() {
        // Given
        ifModel.setBranchState(true);
        assertNotNull(ifModel.getBranchState(), "Pre‑condition: branchState must be non‑null");
        // When
        ifModel.resetBranchState();
        // Then
        assertNull(ifModel.getBranchState(), "BranchState should be null after resetBranchState() is invoked");
    }

    @Test
    @DisplayName("resetBranchState() clears state after enum set")
    void shouldReturnNullAfterResetFollowingEnum() {
        // Given
        ifModel.setBranchState(BranchState.IF_BRANCH);
        assertNotNull(ifModel.getBranchState(), "Pre‑condition: branchState must be non‑null");
        // When
        ifModel.resetBranchState();
        // Then
        assertNull(ifModel.getBranchState(), "BranchState should be null after resetBranchState() is invoked");
    }

    @Test
    @DisplayName("over‑writing a previous enum state with boolean false results in FALSE")
    void shouldOverwritePreviousState() {
        // Given – set a custom enum first
        ifModel.setBranchState(BranchState.IF_BRANCH);
        assertEquals(BranchState.IF_BRANCH, ifModel.getBranchState(), "Pre‑condition: initial state should be IF_BRANCH");
        // When – overwrite with boolean false
        ifModel.setBranchState(false);
        BranchState afterOverwrite = ifModel.getBranchState();
        // Then
        assertEquals(BranchState.ELSE_BRANCH, afterOverwrite, "After overwriting with false the state should be ELSE_BRANCH");
    }

    @Test
    @DisplayName("setBranchState(null) throws NullPointerException")
    void shouldThrowNPEWhenNullEnumPassed() {
        // When / Then
        assertThrows(NullPointerException.class, () -> ifModel.setBranchState((BranchState) null), "Passing null to setBranchState(BranchState) must throw NPE");
    }
}
