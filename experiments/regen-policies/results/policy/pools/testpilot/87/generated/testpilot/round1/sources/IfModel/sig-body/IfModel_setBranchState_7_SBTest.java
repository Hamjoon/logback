package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IfModel_setBranchState_7_SBTest {

    @Test
    public void testSetBranchState() {
        // Arrange: create a fresh IfModel instance
        IfModel ifModel = new IfModel();

        // Act & Assert: true should set the branch state to IF_BRANCH
        ifModel.setBranchState(true);
        assertEquals("Branch state should be IF_BRANCH when boolean is true",
                IfModel.BranchState.IF_BRANCH, ifModel.getBranchState());

        // Act & Assert: false should set the branch state to ELSE_BRANCH
        ifModel.setBranchState(false);
        assertEquals("Branch state should be ELSE_BRANCH when boolean is false",
                IfModel.BranchState.ELSE_BRANCH, ifModel.getBranchState());
    }
}
