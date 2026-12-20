package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class IfModel_setBranchState_7_STest {

    @Test
    public void testSetBranchState() throws Exception {
        // Arrange: create a fresh IfModel instance
        IfModel ifModel = new IfModel();

        // Use reflection to access the private 'branchState' field (type is IfModel.BranchState)
        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);

        // Act & Assert: set to true and verify the enum value is BranchState.TRUE
        ifModel.setBranchState(true);
        Object stateTrue = branchStateField.get(ifModel);
        assertTrue("branchState should be an instance of BranchState after setBranchState(true)",
                stateTrue instanceof BranchState);
        assertEquals("branchState should be TRUE after setBranchState(true)",
                BranchState.TRUE, stateTrue);

        // Act & Assert: set to false and verify the enum value is BranchState.FALSE
        ifModel.setBranchState(false);
        Object stateFalse = branchStateField.get(ifModel);
        assertTrue("branchState should be an instance of BranchState after setBranchState(false)",
                stateFalse instanceof BranchState);
        assertEquals("branchState should be FALSE after setBranchState(false)",
                BranchState.FALSE, stateFalse);
    }
}
