package ch.qos.logback.core.model.conditional;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link IfModel#setBranchState(boolean)}.
 */
public class IfModel_setBranchState_7_STest {

    @Test
    public void testSetBranchState() throws Exception {
        // Arrange
        IfModel ifModel = new IfModel();

        // Access the private field that stores the branch state
        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);

        // Act & Assert for true
        ifModel.setBranchState(true);
        Object storedValueTrue = branchStateField.get(ifModel);
        assertEquals("branchState should be TRUE after setBranchState(true)",
                IfModel.BranchState.TRUE, storedValueTrue);

        // Act & Assert for false
        ifModel.setBranchState(false);
        Object storedValueFalse = branchStateField.get(ifModel);
        assertEquals("branchState should be FALSE after setBranchState(false)",
                IfModel.BranchState.FALSE, storedValueFalse);
    }
}
