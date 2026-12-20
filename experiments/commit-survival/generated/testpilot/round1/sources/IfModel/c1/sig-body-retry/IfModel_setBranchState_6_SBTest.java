package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link IfModel#setBranchState(IfModel.BranchState)}.
 */
public class IfModel_setBranchState_6_SBTest {

    @Test
    public void testSetBranchState() throws Exception {
        // Arrange: create the model and obtain a BranchState value
        IfModel ifModel = new IfModel();
        // Use the first enum constant to avoid depending on its exact name
        IfModel.BranchState state = IfModel.BranchState.values()[0];

        // Act: set the branch state
        ifModel.setBranchState(state);

        // Assert: the private field "branchState" now holds the supplied value
        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);
        Object actual = branchStateField.get(ifModel);
        assertSame("branchState should be set to the supplied enum constant", state, actual);

        // Additional check: setting it to null clears the field
        ifModel.setBranchState(null);
        Object afterNull = branchStateField.get(ifModel);
        assertNull("branchState should be null after setting null", afterNull);
    }
}
