package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class IfModel_setBranchState_7_STest {

    @Test
    public void testSetBranchState() throws Exception {
        // Arrange: create an instance of IfModel
        IfModel ifModel = new IfModel();

        // Use reflection to access the private 'branchState' field
        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);

        // Assert the initial state (should be false by default; the field may be null)
        Boolean initialBranchState = (Boolean) branchStateField.get(ifModel);
        assertTrue("Initial branchState should be false or null", initialBranchState == null || !initialBranchState);

        // Act: set the branch state to true
        ifModel.setBranchState(true);

        // Assert: the internal field reflects the change
        Boolean afterTrue = (Boolean) branchStateField.get(ifModel);
        assertNotNull("branchState should not be null after setBranchState(true)", afterTrue);
        assertTrue("branchState should be true after setBranchState(true)", afterTrue);

        // Act: set the branch state back to false
        ifModel.setBranchState(false);

        // Assert: the internal field reflects the change again
        Boolean afterFalse = (Boolean) branchStateField.get(ifModel);
        assertNotNull("branchState should not be null after setBranchState(false)", afterFalse);
        assertFalse("branchState should be false after setBranchState(false)", afterFalse);
    }
}
