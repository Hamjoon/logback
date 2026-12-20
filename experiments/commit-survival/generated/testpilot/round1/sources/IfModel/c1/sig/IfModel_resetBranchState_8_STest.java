package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class IfModel_resetBranchState_8_STest {

    @Test
    public void testResetBranchState() throws Exception {
        // Create an instance of IfModel
        IfModel ifModel = new IfModel();

        // Access the private 'branchState' field via reflection
        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);

        // Simulate a state where the branch has been taken (set to true)
        branchStateField.setBoolean(ifModel, true);
        assertTrue("Pre‑condition: branchState should be true before reset", branchStateField.getBoolean(ifModel));

        // Invoke the method under test
        ifModel.resetBranchState();

        // Verify that the branchState has been reset to false
        assertFalse("After resetBranchState() the branchState must be false", branchStateField.getBoolean(ifModel));

        // Calling resetBranchState again should leave the state unchanged (still false)
        ifModel.resetBranchState();
        assertFalse("Repeated calls to resetBranchState() must keep branchState false", branchStateField.getBoolean(ifModel));
    }
}
