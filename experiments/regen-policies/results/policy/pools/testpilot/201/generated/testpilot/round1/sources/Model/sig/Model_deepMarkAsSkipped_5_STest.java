package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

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
 * The test uses reflection to access the (package‑private) {@code children}
 * collection and the (potential) {@code isSkipped()} accessor, because the
 * concrete implementation details of {@code Model} are not part of the public API.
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
        // 2. Inject the child into the root's internal children collection.
        //    The field name used by Logback is "children".  If the field name
        //    changes, the test will fail, which is appropriate because the
        //    contract of deepMarkAsSkipped depends on that internal structure.
        // --------------------------------------------------------------------
        Field childrenField = Model.class.getDeclaredField("children");
        childrenField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Model> children = (List<Model>) childrenField.get(root);
        if (children == null) {
            children = new ArrayList<>();
            childrenField.set(root, children);
        }
        children.add(child);

        // --------------------------------------------------------------------
        // 3. Invoke the method under test.
        // --------------------------------------------------------------------
        root.deepMarkAsSkipped();

        // --------------------------------------------------------------------
        // 4. Verify that the root model is now marked as skipped.
        //    Prefer a public accessor if it exists; otherwise fall back to a
        //    private boolean field named "skip" or "skipped".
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
