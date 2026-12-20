package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class IfModel_setBranchState_7_STest {

    @Test
    public void testSetBranchState() throws Exception {
        // Arrange: create an instance of IfModel
        IfModel ifModel = new IfModel();

        // Act & Assert: set the branch state to true and verify the internal field
        ifModel.setBranchState(true);
        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);
        assertTrue("branchState should be true after setBranchState(true)", 
                   (Boolean) branchStateField.get(ifModel));

        // Act & Assert: set the branch state to false and verify the internal field
        ifModel.setBranchState(false);
        assertFalse("branchState should be false after setBranchState(false)", 
                    (Boolean) branchStateField.get(ifModel));
    }
}
