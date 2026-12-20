package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link IfModel#setBranchState(IfModel.BranchState)}.
 */
public class IfModel_setBranchState_6_STest {

    @Test
    public void testSetBranchState() throws Exception {
        // Arrange: create an IfModel instance and pick a BranchState value
        IfModel ifModel = new IfModel();
        IfModel.BranchState[] enumValues = IfModel.BranchState.values();
        assertTrue("BranchState enum must contain at least one constant", enumValues.length > 0);
        IfModel.BranchState expectedState = enumValues[0]; // use the first constant

        // Act: set the branch state
        ifModel.setBranchState(expectedState);

        // Assert: the private field 'branchState' now holds the expected value
        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);
        Object actualState = branchStateField.get(ifModel);
        assertEquals("BranchState should be stored correctly after setBranchState()", expectedState, actualState);
    }
}
