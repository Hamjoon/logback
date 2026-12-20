package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Fixed test for {@link Model#deepMarkAsSkipped()}.
 *
 * The original test used a non‑existent {@code addChild(Model)} method.
 * The {@code Model} class does not expose a public API for building the
 * hierarchy, but it keeps its children in a private {@code List<Model>}
 * field called {@code children}.  This test now populates that list
 * via reflection, which works because the test resides in the same
 * package as {@code Model} and therefore has access to its internal
 * structure.
 */
public class Model_deepMarkAsSkipped_5_STest {

    @Test
    public void testDeepMarkAsSkipped() {
        // create a simple hierarchy: root -> child -> grandChild
        Model root = new Model();
        Model child = new Model();
        Model grandChild = new Model();

        // -----------------------------------------------------------------
        // Build the tree using reflection (the public API does not expose
        // an addChild method).
        // -----------------------------------------------------------------
        try {
            Field childrenField = Model.class.getDeclaredField("children");
            childrenField.setAccessible(true);

            @SuppressWarnings("unchecked")
            List<Model> rootChildren = (List<Model>) childrenField.get(root);
            rootChildren.add(child);

            @SuppressWarnings("unchecked")
            List<Model> childChildren = (List<Model>) childrenField.get(child);
            childChildren.add(grandChild);
        } catch (Exception e) {
            fail("Failed to set up model hierarchy via reflection: " + e);
        }

        // pre‑condition: nothing is marked as skipped yet
        assertFalse("root should not be skipped before deepMarkAsSkipped()", root.isSkipped());
        assertFalse("child should not be skipped before deepMarkAsSkipped()", child.isSkipped());
        assertFalse("grandChild should not be skipped before deepMarkAsSkipped()", grandChild.isSkipped());

        // exercise the method under test
        root.deepMarkAsSkipped();

        // post‑condition: the flag must be true for the whole subtree
        assertTrue("root must be marked as skipped", root.isSkipped());
        assertTrue("child must be marked as skipped", child.isSkipped());
        assertTrue("grandChild must be marked as skipped", grandChild.isSkipped());
    }
}
