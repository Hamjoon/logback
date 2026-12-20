package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class IfModel_setBranchState_7_STest {

    @Test
    public void testSetBranchState() throws Exception {
        // Arrange: create an instance of IfModel
        IfModel ifModel = new IfModel();

        // Access the private field that stores the branch state
        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);

        // Act & Assert: set the branch state to true and verify the internal enum value
        ifModel.setBranchState(true);
        Object valueAfterTrue = branchStateField.get(ifModel);
        assertTrue("branchState should be an instance of BranchState after setBranchState(true)",
                valueAfterTrue instanceof BranchState);
        assertEquals("branchState should be BranchState.TRUE after setBranchState(true)",
                BranchState.TRUE, valueAfterTrue);

        // Act & Assert: set the branch state to false and verify the internal enum value
        ifModel.setBranchState(false);
        Object valueAfterFalse = branchStateField.get(ifModel);
        assertTrue("branchState should be an instance of BranchState after setBranchState(false)",
                valueAfterFalse instanceof BranchState);
        assertEquals("branchState should be BranchState.FALSE after setBranchState(false)",
                BranchState.FALSE, valueAfterFalse);
    }
}
