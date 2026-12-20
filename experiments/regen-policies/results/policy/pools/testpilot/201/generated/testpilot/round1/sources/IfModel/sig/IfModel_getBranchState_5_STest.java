package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class IfModel_getBranchState_5_STest {

    @Test
    public void testGetBranchState() throws Exception {
        // Create an instance of IfModel
        IfModel ifModel = new IfModel();

        // Obtain the private 'branchState' field via reflection
        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);

        // Set the field to a known enum value (THEN)
        branchStateField.set(ifModel, BranchState.THEN);

        // Verify that the getter returns the value we set
        assertEquals("The getter should return the BranchState that was set via reflection",
                BranchState.THEN, ifModel.getBranchState());

        // Change the field to a different enum value (ELSE) and verify again
        branchStateField.set(ifModel, BranchState.ELSE);
        assertEquals("The getter should reflect the updated BranchState",
                BranchState.ELSE, ifModel.getBranchState());

        // Finally, set the field to null and ensure the getter returns null
        branchStateField.set(ifModel, null);
        assertNull("When the internal branchState is null, the getter should return null",
                ifModel.getBranchState());
    }
}
