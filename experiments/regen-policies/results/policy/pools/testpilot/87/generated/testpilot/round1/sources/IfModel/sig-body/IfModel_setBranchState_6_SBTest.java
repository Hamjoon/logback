package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class IfModel_setBranchState_6_SBTest {

    @Test
    public void testSetBranchState() throws Exception {
        // Arrange: create an instance of IfModel
        IfModel ifModel = new IfModel();

        // Act & Assert: set each possible BranchState value and verify the internal field is updated.
        // 1. TRUE
        ifModel.setBranchState(IfModel.BranchState.TRUE);
        assertBranchState(ifModel, IfModel.BranchState.TRUE);

        // 2. FALSE
        ifModel.setBranchState(IfModel.BranchState.FALSE);
        assertBranchState(ifModel, IfModel.BranchState.FALSE);

        // 3. UNKNOWN (if the enum defines it; otherwise this line can be omitted)
        // Uncomment the following lines if UNKNOWN is part of the enum.
        // ifModel.setBranchState(IfModel.BranchState.UNKNOWN);
        // assertBranchState(ifModel, IfModel.BranchState.UNKNOWN);
    }

    /**
     * Helper that uses reflection to read the private {@code branchState} field from {@link IfModel}
     * and asserts that it matches the expected value.
     */
    private void assertBranchState(IfModel model, IfModel.BranchState expected) throws Exception {
        Field field = IfModel.class.getDeclaredField("branchState");
        field.setAccessible(true);
        Object actual = field.get(model);
        assertEquals("branchState should be set to " + expected, expected, actual);
    }
}
