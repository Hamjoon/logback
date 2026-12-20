package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import org.junit.Test;
import static org.junit.Assert.*;

public class IfModel_setBranchState_6_STest {

    @Test
    public void testSetBranchState() {
        // Arrange: create an IfModel instance and a BranchState value.
        // We use the first enum constant to avoid depending on a specific name.
        IfModel ifModel = new IfModel();
        BranchState expectedState = BranchState.values()[0];

        // Act: set the branch state.
        ifModel.setBranchState(expectedState);

        // Assert: the internal branchState field should now hold the expected value.
        // Prefer a public getter if it exists; otherwise fall back to reflection.
        try {
            BranchState actualState = (BranchState) IfModel.class
                    .getMethod("getBranchState")
                    .invoke(ifModel);
            assertEquals("BranchState should be set via setBranchState()", expectedState, actualState);
        } catch (NoSuchMethodException e) {
            // No public getter – access the private field directly.
            try {
                java.lang.reflect.Field field = IfModel.class.getDeclaredField("branchState");
                field.setAccessible(true);
                BranchState actualState = (BranchState) field.get(ifModel);
                assertEquals("BranchState should be set via setBranchState()", expectedState, actualState);
            } catch (Exception ex) {
                fail("Unable to verify branchState: " + ex);
            }
        } catch (Exception e) {
            fail("Unexpected exception while invoking getBranchState(): " + e);
        }
    }
}
