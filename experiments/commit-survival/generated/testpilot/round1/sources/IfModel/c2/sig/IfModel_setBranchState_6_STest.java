package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class IfModel_setBranchState_6_STest {

    @Test
    public void testSetBranchState() throws Exception {
        // create instance
        IfModel ifModel = new IfModel();

        // first, set a non‑null branch state and verify the internal field is updated
        IfModel.BranchState thenState = IfModel.BranchState.THEN;
        ifModel.setBranchState(thenState);

        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);
        Object storedState = branchStateField.get(ifModel);
        assertEquals("BranchState should be set to THEN", thenState, storedState);

        // second, set null and verify the field becomes null
        ifModel.setBranchState(null);
        storedState = branchStateField.get(ifModel);
        assertNull("BranchState should be null after setting null", storedState);
    }
}
