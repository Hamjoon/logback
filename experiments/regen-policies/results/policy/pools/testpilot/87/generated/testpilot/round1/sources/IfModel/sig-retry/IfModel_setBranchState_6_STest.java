package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class IfModel_setBranchState_6_STest {

    @Test
    public void testSetBranchState() throws Exception {
        // Arrange: create an instance of IfModel and choose a BranchState value.
        // We use the first enum constant to avoid depending on a specific name,
        // because the actual enum values may differ across versions.
        IfModel ifModel = new IfModel();
        BranchState expectedState = BranchState.values()[0];

        // Act: set the branch state.
        ifModel.setBranchState(expectedState);

        // Assert: the internal field 'branchState' must now hold the expected value.
        // We use reflection to avoid depending on a public getter (if it does not exist).
        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);
        Object actualState = branchStateField.get(ifModel);

        assertSame("The branchState field should contain the value passed to setBranchState",
                expectedState, actualState);
    }
}
