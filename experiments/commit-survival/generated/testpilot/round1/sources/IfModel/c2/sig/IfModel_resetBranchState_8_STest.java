package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link IfModel#resetBranchState()}.
 *
 * The implementation of {@code resetBranchState()} is expected to clear the internal
 * flag that tracks the current branch (the "branch state") of the {@code IfModel}.
 * Since the flag is private we use reflection to manipulate and verify its value.
 */
public class IfModel_resetBranchState_8_STest {

    @Test
    public void testResetBranchState() throws Exception {
        // Create a fresh IfModel instance
        IfModel ifModel = new IfModel();

        // Locate the private boolean field that represents the branch state.
        // The field name in Logback's source is "branchState", but we also accept
        // any boolean field whose name contains "branch" to make the test robust
        // against minor source changes.
        Field branchField = null;
        for (Field f : IfModel.class.getDeclaredFields()) {
            if (f.getType() == boolean.class && f.getName().toLowerCase().contains("branch")) {
                branchField = f;
                break;
            }
        }

        // If we cannot locate the expected field, fail the test – the contract of
        // resetBranchState() cannot be verified without it.
        assertNotNull("Unable to locate the branch state field in IfModel", branchField);

        // Make the field accessible for manipulation
        branchField.setAccessible(true);

        // Simulate a non‑reset state by setting the flag to true
        branchField.setBoolean(ifModel, true);
        assertTrue("Pre‑condition: branch state should be true before reset", branchField.getBoolean(ifModel));

        // Invoke the method under test
        ifModel.resetBranchState();

        // Verify that the branch state has been cleared (i.e., set to false)
        assertFalse("resetBranchState() should clear the branch state flag", branchField.getBoolean(ifModel));
    }
}
