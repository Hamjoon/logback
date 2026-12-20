package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class IfModel_setBranchState_6_SBTest {

    @Test
    public void testSetBranchState() throws Exception {
        // Arrange: create an instance of IfModel
        IfModel ifModel = new IfModel();

        // Act & Assert: set a non‑null BranchState and verify the private field is updated
        BranchState thenState = BranchState.THEN; // typical enum constant
        ifModel.setBranchState(thenState);

        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);
        Object actualState = branchStateField.get(ifModel);
        assertSame("BranchState should be set to THEN", thenState, actualState);

        // Act & Assert: set null and verify the field becomes null
        ifModel.setBranchState(null);
        Object nullState = branchStateField.get(ifModel);
        assertNull("BranchState should be null after setting null", nullState);
    }
}
