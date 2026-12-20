package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;

@ExtendWith(MockitoExtension.class)
class IfModel_resetBranchState_Test {

    /**
     * Instance under test.
     */
    private IfModel ifModel;

    /**
     * Mocked {@link BranchState} used to initialise a non‑null state before reset.
     */
    @Mock
    private BranchState mockBranchState;

    /**
     * Subclass that dereferences the argument in {@code setBranchState(BranchState)}.
     * This will cause a {@link NullPointerException} when {@code null} is passed.
     */
    static class NPEIfModel extends IfModel {

        @Override
        public void setBranchState(BranchState state) {
            // Force NPE when state is null
            // will throw NPE if state == null
            state.toString();
        }
    }

    /**
     * Subclass that throws {@link IllegalArgumentException} when a null state is supplied.
     */
    static class IllegalArgIfModel extends IfModel {

        @Override
        public void setBranchState(BranchState state) {
            if (state == null) {
                throw new IllegalArgumentException("branchState cannot be null");
            }
            super.setBranchState(state);
        }
    }

    /**
     * Subclass representing an immutable model that refuses any state change.
     */
    static class ImmutableIfModel extends IfModel {

        @Override
        public void setBranchState(BranchState state) {
            throw new UnsupportedOperationException("Immutable model – cannot modify branchState");
        }
    }

    /**
     * Initialise a fresh {@link IfModel} before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (required for @Mock fields when not using a runner).
        MockitoAnnotations.openMocks(this);
        ifModel = new IfModel();
        // Give the model a non‑null branch state so that resetBranchState() has an observable effect.
        ifModel.setBranchState(mockBranchState);
        // Sanity check that the state was set.
        assertNotNull(ifModel.getBranchState(), "Precondition failed: branchState should be non‑null before reset.");
    }

    /**
     * Clean up after each test.
     */
    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps GC in large test suites.
        ifModel = null;
    }

    /**
     * Verify that {@code resetBranchState()} clears the branch state.
     */
    @Test
    void resetBranchState_clearsBranchState() {
        // When
        ifModel.resetBranchState();
        // Then
        assertNull(ifModel.getBranchState(), "resetBranchState() should set branchState to null.");
    }

    /**
     * Verify that calling {@code resetBranchState()} on an already‑null state
     * does not throw and leaves the state as {@code null}.
     */
    @Test
    void resetBranchState_whenAlreadyNull_isIdempotent() {
        // Arrange: first clear the state
        ifModel.resetBranchState();
        assertNull(ifModel.getBranchState(), "State should be null after first reset.");
        // When: call reset again
        assertDoesNotThrow(() -> ifModel.resetBranchState(), "Calling resetBranchState() on a null state should not throw.");
        // Then: state remains null
        assertNull(ifModel.getBranchState(), "State should remain null after second reset.");
    }

    /**
     * The {@code condition} property must stay unchanged after resetting the branch state.
     */
    @Test
    void resetBranchState_doesNotAlterCondition() {
        // Arrange
        String originalCondition = "someCondition";
        ifModel.setCondition(originalCondition);
        // also ensure a non‑null branch state exists (already set in @BeforeEach)
        // When
        ifModel.resetBranchState();
        // Then
        assertEquals(originalCondition, ifModel.getCondition(), "Condition must remain unchanged after resetBranchState().");
        assertNull(ifModel.getBranchState(), "BranchState must be cleared after resetBranchState().");
    }

    /**
     * Verify that a branch state created via {@code setBranchState(true)} is cleared.
     */
    @Test
    void resetBranchState_clearsStateCreatedWithBooleanTrue() {
        // Arrange
        ifModel.setBranchState(true);
        assertNotNull(ifModel.getBranchState(), "Precondition failed: branchState should be non‑null after setBranchState(true).");
        // When
        ifModel.resetBranchState();
        // Then
        assertNull(ifModel.getBranchState(), "resetBranchState() should clear the state created by setBranchState(true).");
    }

    /**
     * Verify that a branch state created via {@code setBranchState(false)} is cleared.
     */
    @Test
    void resetBranchState_clearsStateCreatedWithBooleanFalse() {
        // Arrange
        ifModel.setBranchState(false);
        assertNotNull(ifModel.getBranchState(), "Precondition failed: branchState should be non‑null after setBranchState(false).");
        // When
        ifModel.resetBranchState();
        // Then
        assertNull(ifModel.getBranchState(), "resetBranchState() should clear the state created by setBranchState(false).");
    }

    /**
     * Ensure that the internal reference is cleared while the original {@link BranchState}
     * instance remains reachable.
     */
    @Test
    void resetBranchState_clearsInternalReferenceButNotExternalObject() {
        // Arrange: create a distinct BranchState instance (using a mock to avoid needing a concrete class)
        BranchState externalState = mock(BranchState.class);
        ifModel.setBranchState(externalState);
        assertSame(externalState, ifModel.getBranchState(), "Precondition failed: branchState should reference the external mock.");
        // When
        ifModel.resetBranchState();
        // Then
        assertNull(ifModel.getBranchState(), "Internal branchState reference must be cleared after reset.");
        assertNotNull(externalState, "The external BranchState object must still be reachable (not garbage‑collected).");
    }

    /**
     * Multiple consecutive resets on a fresh model (initially null) keep the state null.
     */
    @Test
    void resetBranchState_multipleConsecutiveCalls_keepNull() {
        // Arrange: start from a fresh model without any state
        IfModel fresh = new IfModel();
        assertNull(fresh.getBranchState(), "Fresh model must start with null branchState.");
        // When / Then
        // first call
        fresh.resetBranchState();
        assertNull(fresh.getBranchState(), "State should stay null after first reset.");
        // second call
        fresh.resetBranchState();
        assertNull(fresh.getBranchState(), "State should stay null after second reset.");
    }

    /**
     * After clearing a non‑null state, further resets remain safe and leave the state null.
     */
    @Test
    void resetBranchState_afterClearing_thenAgainRemainsNull() {
        // Arrange
        // first clear
        ifModel.resetBranchState();
        assertNull(ifModel.getBranchState(), "State should be null after first reset.");
        // When: second reset
        assertDoesNotThrow(() -> ifModel.resetBranchState(), "Second reset after clearing should not throw.");
        // Then
        assertNull(ifModel.getBranchState(), "State must remain null after the second reset.");
    }

    @Test
    void resetBranchState_propagates_NullPointerException_fromOverriddenMethod() {
        // Arrange
        IfModel model = new NPEIfModel();
        // No need to set a state; resetBranchState will call setBranchState(null)
        // When / Then
        assertThrows(NullPointerException.class, model::resetBranchState, "resetBranchState() should propagate NullPointerException from overridden setBranchState.");
    }

    @Test
    void resetBranchState_propagates_IllegalArgumentException_fromOverriddenMethod() {
        // Arrange
        IfModel model = new IllegalArgIfModel();
        // When / Then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, model::resetBranchState, "resetBranchState() should propagate IllegalArgumentException from overridden setBranchState.");
        assertEquals("branchState cannot be null", ex.getMessage(), "Exception message must match the one thrown by the overridden method.");
    }

    @Test
    void resetBranchState_propagates_UnsupportedOperationException_fromImmutableSubclass() {
        // Arrange
        IfModel model = new ImmutableIfModel();
        // When / Then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, model::resetBranchState, "resetBranchState() should propagate UnsupportedOperationException from immutable subclass.");
        assertEquals("Immutable model – cannot modify branchState", ex.getMessage(), "Exception message must match the one thrown by the immutable subclass.");
    }

    @Test
    void resetBranchState_originalImplementation_neverThrows() {
        // Arrange
        IfModel original = new IfModel();
        // Both null and non‑null scenarios must complete without exception.
        assertDoesNotThrow(() -> original.resetBranchState(), "Original implementation must not throw when branchState is null.");
        original.setBranchState(mockBranchState);
        assertDoesNotThrow(() -> original.resetBranchState(), "Original implementation must not throw when branchState is non‑null.");
    }
}