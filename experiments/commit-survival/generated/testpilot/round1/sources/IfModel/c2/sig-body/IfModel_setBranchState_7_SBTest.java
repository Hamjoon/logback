package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import org.junit.Test;
import static org.junit.Assert.*;

public class IfModel_setBranchState_7_SBTest {

    @Test
    public void testSetBranchState() {
        // create a fresh IfModel instance
        IfModel ifModel = new IfModel();

        // when the boolean proxy is true the branch state must become IF_BRANCH
        ifModel.setBranchState(true);
        assertEquals("Branch state should be IF_BRANCH when true is passed",
                BranchState.IF_BRANCH, ifModel.getBranchState());

        // when the boolean proxy is false the branch state must become ELSE_BRANCH
        ifModel.setBranchState(false);
        assertEquals("Branch state should be ELSE_BRANCH when false is passed",
                BranchState.ELSE_BRANCH, ifModel.getBranchState());

        // toggling back to true must restore IF_BRANCH
        ifModel.setBranchState(true);
        assertEquals("Branch state should toggle back to IF_BRANCH",
                BranchState.IF_BRANCH, ifModel.getBranchState());
    }
}
