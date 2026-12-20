package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;
import java.lang.reflect.Method;

/**
 * Tests the {@link Model#resetForReuse()} method.
 */
public class Model_resetForReuse_6_SDTest {

    @Test
    public void testResetForReuse() throws Exception {
        // Create concrete instances of the abstract Model class using anonymous subclasses
        Model parent = new Model() {};
        Model child  = new Model() {};

        // -----------------------------------------------------------------
        // 1. Populate the model with a child and verify the initial state
        // -----------------------------------------------------------------
        parent.addChild(child);
        List<Model> childrenBefore = parent.getChildren();
        assertEquals("Parent should contain exactly one child before reset", 1, childrenBefore.size());
        assertSame("Child's parent reference should be set", parent, child.getParent());

        // -----------------------------------------------------------------
        // 2. Invoke the method under test
        // -----------------------------------------------------------------
        parent.resetForReuse();

        // -----------------------------------------------------------------
        // 3. Verify that the internal collections have been cleared
        // -----------------------------------------------------------------
        List<Model> childrenAfter = parent.getChildren();
        assertTrue("Children collection must be empty after resetForReuse", childrenAfter.isEmpty());

        // -----------------------------------------------------------------
        // 4. Verify that the child's back‑reference to its parent is cleared
        // -----------------------------------------------------------------
        assertNull("Child's parent reference must be cleared after resetForReuse", child.getParent());

        // -----------------------------------------------------------------
        // 5. (Optional) Verify that an error flag, if present, is reset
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
