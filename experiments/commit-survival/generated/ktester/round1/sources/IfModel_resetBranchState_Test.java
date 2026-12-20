package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// No external dependencies are required for this test class.
@ExtendWith(MockitoExtension.class)
class IfModel_resetBranchState_Test {

    private IfModel ifModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        ifModel = new IfModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        ifModel = null;
    }

    @Test
    @DisplayName("resetBranchState sets branchState to null when it was previously non‑null")
    void shouldResetBranchStateWhenPreviouslySet() {
        // given: a non‑null BranchState is assigned via the public setter
        // any boolean value will produce a non‑null state
        ifModel.setBranchState(true);
        assertNotNull(ifModel.getBranchState(), "Precondition: branchState should be set");
        // when: resetBranchState is invoked
        ifModel.resetBranchState();
        // then: branchState must be null
        assertNull(ifModel.getBranchState(), "branchState should be null after reset");
    }

    @Test
    @DisplayName("resetBranchState leaves branchState null when it is already null")
    void shouldResetBranchStateWhenAlreadyNull() {
        // given: branchState is already null (default state)
        assertNull(ifModel.getBranchState(), "Precondition: branchState should start as null");
        // when: resetBranchState is invoked
        ifModel.resetBranchState();
        // then: branchState remains null
        assertNull(ifModel.getBranchState(), "branchState should remain null after reset");
    }
}
