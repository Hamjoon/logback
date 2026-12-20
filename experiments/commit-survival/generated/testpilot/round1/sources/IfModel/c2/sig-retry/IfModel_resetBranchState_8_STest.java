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
 *
 * This test is tolerant to the exact name and type of the internal field:
 * <ul>
 *   <li>It first tries the historically used names {@code "branchState"} and {@code "branch"}.</li>
 *   <li>If those are not present it falls back to any field whose name contains the word
 *       {@code "branch"} and whose type is either {@code boolean} or {@code Boolean}.</li>
 * </ul>
 */
public class IfModel_resetBranchState_8_STest {

    @Test
    public void testResetBranchState() throws Exception {
        // Create a fresh IfModel instance
        IfModel ifModel = new IfModel();

        // --------------------------------------------------------------------
        // Locate the private field that represents the branch state.
        // --------------------------------------------------------------------
        Field branchField = null;

        // 1. Try the most common historic names.
        try {
            branchField = IfModel.class.getDeclaredField("branchState");
        } catch (NoSuchFieldException ignored) { }
        if (branchField == null) {
            try {
                branchField = IfModel.class.getDeclaredField("branch");
            } catch (NoSuchFieldException ignored) { }
        }

        // 2. If still not found, look for any boolean/Boolean field whose name contains "branch".
        if (branchField == null) {
            for (Field f : IfModel.class.getDeclaredFields()) {
                boolean isBool = f.getType() == boolean.class || f.getType() == Boolean.class;
                if (isBool && f.getName().toLowerCase().contains("branch")) {
                    branchField = f;
                    break;
                }
            }
        }

        // 3. Fail fast if we cannot locate a suitable field.
        assertNotNull("Unable to locate the branch state field in IfModel", branchField);
        branchField.setAccessible(true);

        // --------------------------------------------------------------------
        // Simulate a non‑reset state by setting the flag to true.
        // --------------------------------------------------------------------
        if (branchField.getType() == boolean.class) {
            branchField.setBoolean(ifModel, true);
            assertTrue("Pre‑condition: branch state should be true before reset",
                    branchField.getBoolean(ifModel));
        } else { // Boolean wrapper
            branchField.set(ifModel, Boolean.TRUE);
            assertEquals("Pre‑condition: branch state should be true before reset",
                    Boolean.TRUE, branchField.get(ifModel));
        }

        // --------------------------------------------------------------------
        // Invoke the method under test.
        // --------------------------------------------------------------------
        ifModel.resetBranchState();

        // --------------------------------------------------------------------
        // Verify that the branch state has been cleared (i.e., set to false).
        // --------------------------------------------------------------------
        if (branchField.getType() == boolean.class) {
            assertFalse("resetBranchState() should clear the branch state flag",
                    branchField.getBoolean(ifModel));
        } else { // Boolean wrapper
            assertEquals("resetBranchState() should clear the branch state flag",
                    Boolean.FALSE, branchField.get(ifModel));
        }
    }
}
