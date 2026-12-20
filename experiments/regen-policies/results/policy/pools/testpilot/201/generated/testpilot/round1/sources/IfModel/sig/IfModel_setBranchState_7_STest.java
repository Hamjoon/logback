package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class IfModel_setBranchState_7_STest {

    @Test
    public void testSetBranchState() throws Exception {
        // Arrange: create a fresh IfModel instance
        IfModel ifModel = new IfModel();

        // Use reflection to access the private 'branchState' field
        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);

        // Act & Assert: set to true and verify
        ifModel.setBranchState(true);
        assertTrue("branchState should be true after setBranchState(true)",
                branchStateField.getBoolean(ifModel));

        // Act & Assert: set to false and verify
        ifModel.setBranchState(false);
        assertFalse("branchState should be false after setBranchState(false)",
                branchStateField.getBoolean(ifModel));
    }
}
