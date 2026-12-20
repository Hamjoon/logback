package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class IfModel_getBranchState_5_SBTest {

    @Test
    public void testGetBranchState() throws Exception {
        // Arrange: create an IfModel instance and force its private branchState field to a known value
        IfModel model = new IfModel();

        // Use the first enum constant available – this works regardless of the actual constant names
        IfModel.BranchState expectedState = IfModel.BranchState.values()[0];

        // Use reflection to set the private field 'branchState' (in case there is no public setter)
        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);
        branchStateField.set(model, expectedState);

        // Act: retrieve the branch state via the public getter
        IfModel.BranchState actualState = model.getBranchState();

        // Assert: the getter should return the value we injected
        assertEquals("The branch state returned by getBranchState() should match the value set via reflection",
                     expectedState, actualState);
    }
}
