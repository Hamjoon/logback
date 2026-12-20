package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IfModel_getBranchState_5_STest {

    @Test
    public void testGetBranchState() {
        // Create a fresh IfModel instance
        IfModel ifModel = new IfModel();

        // By default the branch state should be null (no branch selected yet)
        assertNull("Default branch state should be null", ifModel.getBranchState());

        // Guard against unexpected enum definition (must have at least two values)
        assertTrue("BranchState enum should have at least two constants",
                IfModel.BranchState.values().length >= 2);

        // Use the first enum constant as the "then" state
        IfModel.BranchState thenState = IfModel.BranchState.values()[0];
        ifModel.setBranchState(thenState);
        assertEquals("Branch state should match the value set for THEN",
                thenState, ifModel.getBranchState());

        // Use the second enum constant as the "else" state
        IfModel.BranchState elseState = IfModel.BranchState.values()[1];
        ifModel.setBranchState(elseState);
        assertEquals("Branch state should match the value set for ELSE",
                elseState, ifModel.getBranchState());
    }
}
