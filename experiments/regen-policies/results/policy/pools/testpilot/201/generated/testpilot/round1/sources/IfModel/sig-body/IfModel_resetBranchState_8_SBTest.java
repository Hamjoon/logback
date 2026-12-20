package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link IfModel#resetBranchState()}.
 */
public class IfModel_resetBranchState_8_SBTest {

    @Test
    public void testResetBranchState() throws Exception {
        // Arrange: create an IfModel instance and give it a non‑null branchState
        IfModel ifModel = new IfModel();

        // The branchState field is package‑private in the Logback source; we access it via reflection.
        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);

        // Use a mock Model as a dummy branch state
        Model dummyState = Mockito.mock(Model.class);
        branchStateField.set(ifModel, dummyState);

        // Verify the field is indeed set to a non‑null value before the reset
        assertNotNull("Precondition failed: branchState should be non‑null before reset",
                branchStateField.get(ifModel));

        // Act: invoke the method under test
        ifModel.resetBranchState();

        // Assert: the branchState field must be null after resetBranchState()
        Object afterReset = branchStateField.get(ifModel);
        assertNull("resetBranchState() should set branchState to null", afterReset);
    }
}
