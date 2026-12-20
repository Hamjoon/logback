package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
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

        // Act & Assert for true
        ifModel.setBranchState(true);
        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);
        boolean storedValueTrue = (boolean) branchStateField.get(ifModel);
        assertTrue("branchState should be true after setBranchState(true)", storedValueTrue);

        // Act & Assert for false
        ifModel.setBranchState(false);
        boolean storedValueFalse = (boolean) branchStateField.get(ifModel);
        assertFalse("branchState should be false after setBranchState(false)", storedValueFalse);
    }
}
