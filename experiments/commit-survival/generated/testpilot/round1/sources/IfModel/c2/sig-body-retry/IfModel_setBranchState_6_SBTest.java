package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class IfModel_setBranchState_6_SBTest {

    @Test
    public void testSetBranchState() throws Exception {
        // Arrange: create an IfModel instance and pick any BranchState value
        IfModel ifModel = new IfModel();
        // Use the first enum constant to avoid depending on a specific name
        IfModel.BranchState expectedState = IfModel.BranchState.values()[0];

        // Act: set the branch state
        ifModel.setBranchState(expectedState);

        // Assert: use reflection to verify the private field was updated
        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);
        Object actualState = branchStateField.get(ifModel);

        assertEquals("The branchState field should be set to the value passed to setBranchState",
                     expectedState, actualState);
    }
}
