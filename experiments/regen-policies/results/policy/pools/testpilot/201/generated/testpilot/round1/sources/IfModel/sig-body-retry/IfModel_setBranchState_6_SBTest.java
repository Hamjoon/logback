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
        // Use the first enum constant to avoid depending on a specific name (e.g., THEN, ELSE, etc.).
        BranchState someState = BranchState.values()[0];
        ifModel.setBranchState(someState);

        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);
        Object actualState = branchStateField.get(ifModel);
        assertSame("BranchState should be set to the enum constant used", someState, actualState);

        // Act & Assert: set null and verify the field becomes null
        ifModel.setBranchState(null);
        Object nullState = branchStateField.get(ifModel);
        assertNull("BranchState should be null after setting null", nullState);
    }
}
