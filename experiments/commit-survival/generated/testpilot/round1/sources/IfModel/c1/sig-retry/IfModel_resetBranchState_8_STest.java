package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class IfModel_resetBranchState_8_STest {

    @Test
    public void testResetBranchState() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create the model instance and obtain the private BranchState field
        // -----------------------------------------------------------------
        IfModel ifModel = new IfModel();

        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);

        // ---------------------------------------------------------------
        // 2. The field is of type IfModel$BranchState (an enum), not a boolean.
        //    Set it to the enum constant that represents a taken branch.
        // ---------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Class<Enum<?>> branchStateEnum = (Class<Enum<?>>) branchStateField.getType();

        Enum<?> takenState = Enum.valueOf(branchStateEnum, "TAKEN");
        branchStateField.set(ifModel, takenState);

        // sanity check – the pre‑condition must hold
        assertEquals("Pre‑condition: branchState should be TAKEN before reset",
                takenState, branchStateField.get(ifModel));

        // ---------------------------------------------------------------
        // 3. Call the method under test
        // ---------------------------------------------------------------
        ifModel.resetBranchState();

        // ---------------------------------------------------------------
        // 4. Verify that the state has been reset to NOT_TAKEN
        // ---------------------------------------------------------------
        Enum<?> notTakenState = Enum.valueOf(branchStateEnum, "NOT_TAKEN");
        assertEquals("After resetBranchState() the branchState must be NOT_TAKEN",
                notTakenState, branchStateField.get(ifModel));

        // ---------------------------------------------------------------
        // 5. Re‑invoke resetBranchState() – the state must stay NOT_TAKEN
        // ---------------------------------------------------------------
        ifModel.resetBranchState();
        assertEquals("Repeated calls to resetBranchState() must keep branchState NOT_TAKEN",
                notTakenState, branchStateField.get(ifModel));
    }
}
