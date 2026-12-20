package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link IfModel#getBranchState()} method.
 */
public class IfModel_getBranchState_5_SBTest {

    @Test
    public void testGetBranchState() throws Exception {
        // Arrange: create an IfModel instance and force its branchState to a known value.
        IfModel ifModel = new IfModel();

        // Use reflection to set the private 'branchState' field.
        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);
        branchStateField.set(ifModel, BranchState.THEN);

        // Act: retrieve the branch state via the public getter.
        BranchState result = ifModel.getBranchState();

        // Assert: the getter should return the value we set.
        assertEquals("The branch state returned by getBranchState() should match the value set via reflection.",
                     BranchState.THEN, result);
    }
}
