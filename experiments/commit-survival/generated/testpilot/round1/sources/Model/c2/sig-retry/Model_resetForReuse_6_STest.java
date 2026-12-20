package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the {@link Model#resetForReuse()} method.
 *
 * The original test relied on a public API that does not exist in the current
 * {@code Model} implementation (e.g. {@code addChild}, {@code setParent},
 * {@code setInError}, etc.).  To keep the test meaningful we manipulate the
 * internal state of {@code Model} via reflection, invoke {@code resetForReuse},
 * and then verify that the mutable state has been cleared.
 */
public class Model_resetForReuse_6_STest {

    /** Helper to locate a field by name (if present) or by type. */
    private static Field findField(Class<?> clazz, String name, Class<?> type) throws NoSuchFieldException {
        try {
            Field f = clazz.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        } catch (NoSuchFieldException e) {
            // fall back to a field of the required type
            for (Field f : clazz.getDeclaredFields()) {
                if (type.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    return f;
                }
            }
            throw e; // re‑throw original exception – we really need the field
        }
    }

    @Test
    public void testResetForReuse() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a model hierarchy and set a number of flags
        // ------------------------------------------------------------
        Model parent = new Model();
        Model child  = new Model();

        // -----------------------------------------------------------------
        // Use reflection to set up the internal state that resetForReuse()
        // is expected to clear.
        // -----------------------------------------------------------------
        // 1) children list
        Field childrenField = findField(Model.class, "children", List.class);
        @SuppressWarnings("unchecked")
        List<Model> children = new ArrayList<>();
        children.add(child);
        childrenField.set(parent, children);

        // 2) parent reference of the child
        Field parentField = findField(Model.class, "parent", Model.class);
        parentField.set(child, parent);

        // 3) boolean flags
        Field inErrorField = findField(Model.class, "inError", boolean.class);
        inErrorField.setBoolean(parent, true);

        Field startedField = findField(Model.class, "started", boolean.class);
        startedField.setBoolean(parent, true);

        // 4) payload object
        Object payload = new Object();
        Field objectField = findField(Model.class, "object", Object.class);
        objectField.set(parent, payload);

        // ------------------------------------------------------------
        // Pre‑assert – make sure the model is in the expected state
        // ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        List<Model> preChildren = (List<Model>) childrenField.get(parent);
        assertEquals("pre‑condition: parent should have one child", 1, preChildren.size());
        assertSame("pre‑condition: child should be linked to parent", child, preChildren.get(0));

        Model preParentOfChild = (Model) parentField.get(child);
        assertSame("pre‑condition: child's parent should be set", parent, preParentOfChild);

        assertTrue("pre‑condition: inError flag should be true", inErrorField.getBoolean(parent));
        assertTrue("pre‑condition: started flag should be true", startedField.getBoolean(parent));
        assertSame("pre‑condition: object should be the payload", payload, objectField.get(parent));

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        parent.resetForReuse();

        // ------------------------------------------------------------
        // Assert – verify that all mutable state has been cleared
        // ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        List<Model> childrenAfterReset = (List<Model>) childrenField.get(parent);
        assertTrue("Children list must be empty after reset", childrenAfterReset.isEmpty());

        // resetForReuse() also clears the parent reference of the model itself
        Model parentAfterReset = (Model) parentField.get(parent);
        assertNull("Parent reference must be null after reset", parentAfterReset);

        // flags and payload must be cleared
        assertFalse("inError flag must be false after reset", inErrorField.getBoolean(parent));
        assertFalse("started flag must be false after reset", startedField.getBoolean(parent));
        assertNull("Object payload must be null after reset", objectField.get(parent));
    }
}
