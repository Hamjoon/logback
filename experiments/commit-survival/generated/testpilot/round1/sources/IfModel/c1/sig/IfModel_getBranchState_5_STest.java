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

        // Set the branch state to THEN and verify the getter returns the same value
        ifModel.setBranchState(IfModel.BranchState.THEN);
        assertEquals("Branch state should be THEN after setting it", 
                     IfModel.BranchState.THEN, 
                     ifModel.getBranchState());

        // Change the branch state to ELSE and verify again
        ifModel.setBranchState(IfModel.BranchState.ELSE);
        assertEquals("Branch state should be ELSE after setting it", 
                     IfModel.BranchState.ELSE, 
                     ifModel.getBranchState());
    }
}
