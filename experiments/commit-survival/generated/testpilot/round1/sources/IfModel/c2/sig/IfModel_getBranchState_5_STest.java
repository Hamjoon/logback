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

        // Set the branch state to THEN and verify the getter returns the same value
        ifModel.setBranchState(BranchState.THEN);
        assertEquals("Branch state should be THEN after setting it", BranchState.THEN, ifModel.getBranchState());

        // Change the branch state to ELSE and verify again
        ifModel.setBranchState(BranchState.ELSE);
        assertEquals("Branch state should be ELSE after changing it", BranchState.ELSE, ifModel.getBranchState());
    }
}
