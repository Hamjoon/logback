package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link IfModel#setBranchState(IfModel.BranchState)}.
 *
 * The original test referenced a non‑existent enum constant {@code THEN}.
 * To make the test robust against changes in the enum definition we obtain
 * a valid constant dynamically via {@code BranchState.values()}.
 */
public class IfModel_setBranchState_6_STest {

    @Test
    public void testSetBranchState() throws Exception {
        // create instance
        IfModel ifModel = new IfModel();

        // obtain a valid BranchState constant (the first one is sufficient for the test)
        IfModel.BranchState anyState = IfModel.BranchState.values()[0];
        // first, set a non‑null branch state and verify the internal field is updated
        ifModel.setBranchState(anyState);

        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);
        Object storedState = branchStateField.get(ifModel);
        assertEquals("BranchState should be set to the supplied value", anyState, storedState);

        // second, set null and verify the field becomes null
        ifModel.setBranchState(null);
        storedState = branchStateField.get(ifModel);
        assertNull("BranchState should be null after setting null", storedState);
    }
}
