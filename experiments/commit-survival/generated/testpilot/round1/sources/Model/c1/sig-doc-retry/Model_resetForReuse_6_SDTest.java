package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.util.List;

/**
 * Tests the {@link Model#resetForReuse()} method.
 *
 * The original test used direct calls to {@code addChild}, {@code getChildren},
 * and {@code getParent}, but those members are not public in the current
 * Logback {@code Model} implementation.  They are package‑private/protected,
 * therefore the test must access them via reflection.
 */
public class Model_resetForReuse_6_SDTest {

    @Test
    public void testResetForReuse() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create concrete instances of the abstract Model class using
        //    anonymous subclasses
        // -----------------------------------------------------------------
        Model parent = new Model() {};
        Model child  = new Model() {};

        // -----------------------------------------------------------------
        // 2. Obtain reflective handles for the non‑public API we need
        // -----------------------------------------------------------------
        Method addChild   = Model.class.getDeclaredMethod("addChild", Model.class);
        Method getChildren = Model.class.getDeclaredMethod("getChildren");
        Method getParent  = Model.class.getDeclaredMethod("getParent");

        // make them accessible
        addChild.setAccessible(true);
        getChildren.setAccessible(true);
        getParent.setAccessible(true);

        // -----------------------------------------------------------------
        // 3. Populate the model with a child and verify the initial state
        // -----------------------------------------------------------------
        addChild.invoke(parent, child);

        @SuppressWarnings("unchecked")
        List<Model> childrenBefore = (List<Model>) getChildren.invoke(parent);
        assertEquals("Parent should contain exactly one child before reset", 1, childrenBefore.size());

        Model childParent = (Model) getParent.invoke(child);
        assertSame("Child's parent reference should be set", parent, childParent);

        // -----------------------------------------------------------------
        // 4. Invoke the method under test
        // -----------------------------------------------------------------
        parent.resetForReuse();

        // -----------------------------------------------------------------
        // 5. Verify that the internal collections have been cleared
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        List<Model> childrenAfter = (List<Model>) getChildren.invoke(parent);
        assertTrue("Children collection must be empty after resetForReuse", childrenAfter.isEmpty());

        // -----------------------------------------------------------------
        // 6. Verify that the child's back‑reference to its parent is cleared
        // -----------------------------------------------------------------
        Model childParentAfter = (Model) getParent.invoke(child);
        assertNull("Child's parent reference must be cleared after resetForReuse", childParentAfter);

        // -----------------------------------------------------------------
        // 7. (Optional) Verify that an error flag, if present, is reset
        // -----------------------------------------------------------------
        try {
            Method isInError = Model.class.getMethod("isInError");
            boolean inError = (Boolean) isInError.invoke(parent);
            assertFalse("Model should not be in error state after resetForReuse", inError);
        } catch (NoSuchMethodException ignored) {
            // The Model implementation may not expose an error flag; this check is optional.
        }
    }
}
