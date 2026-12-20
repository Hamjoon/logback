package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.lang.reflect.Field;

/**
 * Tests the {@link Model#deepMarkAsSkipped()} method.
 *
 * The test creates a root {@code Model} instance with a single child model.
 * It then invokes {@code deepMarkAsSkipped()} on the root and verifies that:
 * <ul>
 *   <li>The root model is marked as skipped.</li>
 *   <li>The child model receives a recursive call to {@code deepMarkAsSkipped()}.</li>
 *   <li>The child model is also marked as skipped after the call.</li>
 * </ul>
 *
 * The test uses reflection only to read the (package‑private) {@code skip}
 * flag when a public accessor is not available.
 */
public class Model_deepMarkAsSkipped_5_STest {

    @Test
    public void testDeepMarkAsSkipped() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a root model instance (real object) and a child model spy.
        // --------------------------------------------------------------------
        Model root = new Model();                     // real instance
        Model child = Mockito.spy(new Model());       // spy so we can verify recursion

        // --------------------------------------------------------------------
        // 2. Attach the child to the root using the public API.
        //    The Model class provides an {@code addChild(Model)} method.
        // --------------------------------------------------------------------
        root.addChild(child);

        // --------------------------------------------------------------------
        // 3. Invoke the method under test.
        // --------------------------------------------------------------------
        root.deepMarkAsSkipped();

        // --------------------------------------------------------------------
        // 4. Verify that the root model is now marked as skipped.
        // --------------------------------------------------------------------
        assertTrue("Root model should be marked as skipped", isModelSkipped(root));

        // --------------------------------------------------------------------
        // 5. Verify that the child model received a recursive call.
        // --------------------------------------------------------------------
        Mockito.verify(child, Mockito.times(1)).deepMarkAsSkipped();

        // --------------------------------------------------------------------
        // 6. Verify that the child model is also marked as skipped.
        // --------------------------------------------------------------------
        assertTrue("Child model should be marked as skipped", isModelSkipped(child));
    }

    /**
     * Helper that determines whether a {@link Model} instance is marked as skipped.
     * It first tries to invoke a public {@code isSkipped()} method; if that method
     * does not exist it falls back to inspecting a private boolean field named
     * {@code skip} or {@code skipped}.
     *
     * @param model the model to inspect
     * @return {@code true} if the model is considered skipped
     * @throws Exception if reflection fails
     */
    private static boolean isModelSkipped(Model model) throws Exception {
        // Try public accessor first
        try {
            Method isSkipped = Model.class.getMethod("isSkipped");
            return (boolean) isSkipped.invoke(model);
        } catch (NoSuchMethodException ignored) {
            // continue to field inspection
        }

        // Look for a boolean field named "skip"
        try {
            Field skipField = Model.class.getDeclaredField("skip");
            skipField.setAccessible(true);
            return (boolean) skipField.get(model);
        } catch (NoSuchFieldException ignored) {
            // continue
        }

        // Look for a boolean field named "skipped"
        try {
            Field skippedField = Model.class.getDeclaredField("skipped");
            skippedField.setAccessible(true);
            return (boolean) skippedField.get(model);
        } catch (NoSuchFieldException ignored) {
            // If we cannot determine the state, fail the test
        }

        fail("Unable to determine whether the model is marked as skipped (no accessor or field found).");
        return false; // unreachable
    }
}
