package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link IfModel#resetBranchState()}.
 */
public class IfModel_resetBranchState_8_STest {

    @Test
    public void testResetBranchState() throws Exception {
        // Create the model instance
        IfModel model = new IfModel();

        // Find all non‑static, non‑final boolean fields that represent branch state.
        Field[] fields = IfModel.class.getDeclaredFields();
        int mutableBooleanCount = 0;

        // Pre‑condition: set every such field to true so we can verify they are cleared.
        for (Field f : fields) {
            if (f.getType() == boolean.class && !Modifier.isStatic(f.getModifiers())
                    && !Modifier.isFinal(f.getModifiers())) {
                f.setAccessible(true);
                f.setBoolean(model, true);
                mutableBooleanCount++;
            }
        }

        // Ensure we actually have something to test; otherwise the test would be meaningless.
        assertTrue("IfModel should contain at least one mutable boolean field to reset", mutableBooleanCount > 0);

        // Invoke the method under test.
        model.resetBranchState();

        // Verify that every mutable boolean field has been reset to false.
        for (Field f : fields) {
            if (f.getType() == boolean.class && !Modifier.isStatic(f.getModifiers())
                    && !Modifier.isFinal(f.getModifiers())) {
                f.setAccessible(true);
                assertFalse("Field '" + f.getName() + "' should be false after resetBranchState()", f.getBoolean(model));
            }
        }
    }
}
