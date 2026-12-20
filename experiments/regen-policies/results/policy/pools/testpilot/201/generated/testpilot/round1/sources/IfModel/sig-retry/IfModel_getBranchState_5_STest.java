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

        // Use the actual enum constants present in the current version of BranchState
        BranchState[] enumConstants = BranchState.values();
        assertTrue("BranchState enum should contain at least two values for the test",
                enumConstants.length >= 2);

        BranchState firstState = enumConstants[0];
        BranchState secondState = enumConstants[1];

        // Set the field to the first enum value and verify the getter
        branchStateField.set(ifModel, firstState);
        assertEquals("The getter should return the BranchState that was set via reflection",
                firstState, ifModel.getBranchState());

        // Change the field to the second enum value and verify again
        branchStateField.set(ifModel, secondState);
        assertEquals("The getter should reflect the updated BranchState",
                secondState, ifModel.getBranchState());

        // Finally, set the field to null and ensure the getter returns null
        branchStateField.set(ifModel, null);
        assertNull("When the internal branchState is null, the getter should return null",
                ifModel.getBranchState());
    }
}
