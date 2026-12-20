package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link IfModel#resetBranchState()}.
 */
public class IfModel_resetBranchState_8_SBTest {

    @Test
    public void testResetBranchState() throws Exception {
        // Create an instance of IfModel (uses the default constructor)
        IfModel ifModel = new IfModel();

        // Prepare a dummy Model to act as the current branch state
        Model dummyBranch = Mockito.mock(Model.class);

        // Use reflection to set the private/ protected field "branchState" to the dummy model
        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);
        branchStateField.set(ifModel, dummyBranch);

        // Verify that the field is indeed set before the reset
        assertSame("Pre‑condition: branchState should be the dummy model", dummyBranch,
                branchStateField.get(ifModel));

        // Call the method under test
        ifModel.resetBranchState();

        // After resetBranchState() the branchState must be null
        assertNull("resetBranchState() should set branchState to null", branchStateField.get(ifModel));
    }
}
