package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IfModel_setBranchState_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private IfModel ifModel;

    @BeforeEach
    void setupBeforeEach() {
        // IfModel has a public no‑arg constructor (inherited from Model).
        ifModel = new IfModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary.
        ifModel = null;
    }

    @Test
    @DisplayName("setBranchState assigns the provided BranchState")
    void testSetBranchState_assignsValue() {
        // GIVEN
        IfModel.BranchState expected = IfModel.BranchState.IF_BRANCH;
        // WHEN
        ifModel.setBranchState(expected);
        // THEN
        assertEquals(expected, ifModel.getBranchState(), "The branchState should be the same as the value passed to setBranchState");
    }

    @Test
    @DisplayName("setBranchState can be called with different enum values")
    void testSetBranchState_multipleValues() {
        // GIVEN
        IfModel.BranchState first = IfModel.BranchState.IF_BRANCH;
        IfModel.BranchState second = IfModel.BranchState.ELSE_BRANCH;
        // WHEN / THEN
        ifModel.setBranchState(first);
        assertEquals(first, ifModel.getBranchState(), "First assignment should be reflected by the getter");
        ifModel.setBranchState(second);
        assertEquals(second, ifModel.getBranchState(), "Second assignment should replace the previous value");
    }

    @Test
    @DisplayName("setBranchState(null) clears the branch state")
    void testSetBranchState_nullClearsState() {
        // GIVEN
        ifModel.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertNotNull(ifModel.getBranchState(), "Precondition: branchState must be non‑null before clearing");
        // WHEN
        ifModel.setBranchState(null);
        // THEN
        assertNull(ifModel.getBranchState(), "Passing null to setBranchState should clear the stored branchState");
    }

    @Test
    @DisplayName("resetBranchState delegates to setBranchState(null)")
    void testResetBranchState_usesSetBranchStateNull() {
        // GIVEN
        ifModel.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        assertNotNull(ifModel.getBranchState(), "Precondition: branchState must be non‑null before reset");
        // WHEN
        ifModel.resetBranchState();
        // THEN
        assertNull(ifModel.getBranchState(), "resetBranchState should result in a null branchState");
    }
}
