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

        // The field "branchState" is of type IfModel.BranchState (an enum), not Model.
        // Use a valid enum constant as a dummy value.
        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);
        branchStateField.set(ifModel, IfModel.BranchState.TRUE); // any valid enum constant

        // Verify that the field is indeed set before the reset
        assertSame("Pre‑condition: branchState should be the dummy enum constant",
                IfModel.BranchState.TRUE,
                branchStateField.get(ifModel));

        // Call the method under test
        ifModel.resetBranchState();

        // After resetBranchState() the branchState must be null (as per the implementation)
        assertNull("resetBranchState() should set branchState to null", branchStateField.get(ifModel));
    }
}
