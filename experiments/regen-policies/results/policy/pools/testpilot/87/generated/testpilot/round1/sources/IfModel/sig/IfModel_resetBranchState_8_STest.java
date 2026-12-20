package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class IfModel_resetBranchState_8_STest {

    @Test
    public void testResetBranchState() throws Exception {
        // Create an instance of IfModel
        IfModel ifModel = new IfModel();

        // Force internal state to a non‑default value using reflection
        // (the actual field names are taken from the Logback source)
        Field branchTakenField = IfModel.class.getDeclaredField("branchTaken");
        branchTakenField.setAccessible(true);
        branchTakenField.setBoolean(ifModel, true);

        Field conditionResultField = IfModel.class.getDeclaredField("conditionResult");
        conditionResultField.setAccessible(true);
        conditionResultField.setBoolean(ifModel, true);

        // Verify that the fields were indeed set to true
        assertTrue("branchTaken should be true before reset", branchTakenField.getBoolean(ifModel));
        assertTrue("conditionResult should be true before reset", conditionResultField.getBoolean(ifModel));

        // Call the method under test
        ifModel.resetBranchState();

        // After resetBranchState() both fields must be false
        assertFalse("branchTaken should be false after reset", branchTakenField.getBoolean(ifModel));
        assertFalse("conditionResult should be false after reset", conditionResultField.getBoolean(ifModel));
    }
}
