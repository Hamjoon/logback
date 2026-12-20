package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IfModel_setBranchState_7_SBTest {

    @Test
    public void testSetBranchState() {
        // Create a fresh instance of IfModel
        IfModel ifModel = new IfModel();

        // When the boolean proxy is true, the branch state should be IF_BRANCH
        ifModel.setBranchState(true);
        assertEquals(IfModel.BranchState.IF_BRANCH, ifModel.getBranchState());

        // When the boolean proxy is false, the branch state should be ELSE_BRANCH
        ifModel.setBranchState(false);
        assertEquals(IfModel.BranchState.ELSE_BRANCH, ifModel.getBranchState());
    }
}
