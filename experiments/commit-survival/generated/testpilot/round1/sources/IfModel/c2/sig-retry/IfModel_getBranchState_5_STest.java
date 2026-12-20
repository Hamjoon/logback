package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import org.junit.Test;
import static org.junit.Assert.*;

public class IfModel_getBranchState_5_STest {

    @Test
    public void testGetBranchState() {
        // Create an instance of IfModel
        IfModel ifModel = new IfModel();

        // By default the branch state should be null (no state set yet)
        assertNull("Default branch state should be null", ifModel.getBranchState());

        // Obtain the enum constants dynamically – this works regardless of their names
        BranchState[] states = BranchState.values();
        assertTrue("BranchState enum should contain at least two values", states.length >= 2);

        BranchState firstState = states[0];
        BranchState secondState = states[1];

        // Set the branch state to the first enum constant and verify
        ifModel.setBranchState(firstState);
        assertEquals("Branch state should match the first enum constant after setting it",
                     firstState, ifModel.getBranchState());

        // Change the branch state to the second enum constant and verify again
        ifModel.setBranchState(secondState);
        assertEquals("Branch state should match the second enum constant after changing it",
                     secondState, ifModel.getBranchState());
    }
}
