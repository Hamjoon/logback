package ch.qos.logback.core.model.conditional;

import org.junit.Test;

import static org.junit.Assert.*;

public class IfModel_resetBranchState_8_STest {

    @Test
    public void testResetBranchState() {
        // Create an instance of IfModel
        IfModel ifModel = new IfModel();

        // Set internal state to true using the public setters
        ifModel.setConditionResult(true);
        ifModel.setBranchTaken(true);

        // Verify that the fields were indeed set to true
        assertTrue("conditionResult should be true before reset", ifModel.isConditionResult());
        assertTrue("branchTaken should be true before reset", ifModel.isBranchTaken());

        // Call the method under test
        ifModel.resetBranchState();

        // After resetBranchState() both fields must be false
        assertFalse("conditionResult should be false after reset", ifModel.isConditionResult());
        assertFalse("branchTaken should be false after reset", ifModel.isBranchTaken());
    }
}
