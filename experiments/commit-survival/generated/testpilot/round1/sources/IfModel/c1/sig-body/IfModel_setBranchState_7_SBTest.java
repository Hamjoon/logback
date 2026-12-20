package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link IfModel#setBranchState(boolean)} method.
 * The method should map {@code true} to {@link IfModel.BranchState#IF_BRANCH}
 * and {@code false} to {@link IfModel.BranchState#ELSE_BRANCH}.
 */
public class IfModel_setBranchState_7_SBTest {

    @Test
    public void testSetBranchState() throws Exception {
        // Arrange
        IfModel ifModel = new IfModel();

        // Act – set to true (IF branch)
        ifModel.setBranchState(true);

        // Assert – the internal branchState field must be IF_BRANCH
        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);
        Object branchState = branchStateField.get(ifModel);
        assertEquals("Branch state should be IF_BRANCH when boolean is true",
                IfModel.BranchState.IF_BRANCH, branchState);

        // Act – set to false (ELSE branch)
        ifModel.setBranchState(false);

        // Assert – the internal branchState field must be ELSE_BRANCH
        Object branchStateAfter = branchStateField.get(ifModel);
        assertEquals("Branch state should be ELSE_BRANCH when boolean is false",
                IfModel.BranchState.ELSE_BRANCH, branchStateAfter);
    }
}
