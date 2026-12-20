package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link Model#resetForReuse()}.
 */
public class Model_resetForReuse_6_SBDTest {

    /**
     * Verifies that {@code resetForReuse()} clears the {@code handled} and {@code skipped}
     * flags on the model itself and recursively on all sub‑models.
     */
    @Test
    public void testResetForReuse() throws Exception {
        // ---- create a parent model -------------------------------------------------
        Model parent = new Model() {
            // anonymous concrete subclass – no extra behaviour needed
        };

        // ---- create a child model --------------------------------------------------
        Model child = new Model() {
            // anonymous concrete subclass – no extra behaviour needed
        };

        // ---- inject test state (handled = true, skipped = true) --------------------
        setBooleanField(parent, "handled", true);
        setBooleanField(parent, "skipped", true);
        setBooleanField(child, "handled", true);
        setBooleanField(child, "skipped", true);

        // ---- wire the child into the parent's sub‑model list -----------------------
        @SuppressWarnings("unchecked")
        List<Model> subModels = (List<Model>) getField(parent, "subModels");
        if (subModels == null) {
            // if the list is not initialised, create one
            subModels = new ArrayList<>();
            setField(parent, "subModels", subModels);
        }
        subModels.add(child);

        // ---- invoke the method under test -----------------------------------------
        parent.resetForReuse();

        // ---- assert that the flags have been cleared on both parent and child -------
        assertFalse("parent.handled should be false after resetForReuse", getBooleanField(parent, "handled"));
        assertFalse("parent.skipped should be false after resetForReuse", getBooleanField(parent, "skipped"));
        assertFalse("child.handled should be false after resetForReuse", getBooleanField(child, "handled"));
        assertFalse("child.skipped should be false after resetForReuse", getBooleanField(child, "skipped"));
    }

    // -------------------------------------------------------------------------
    // Helper reflection utilities
    // -------------------------------------------------------------------------

    private static void setBooleanField(Object target, String name, boolean value) throws Exception {
        Field f = getDeclaredField(target.getClass(), name);
        f.setBoolean(target, value);
    }

    private static boolean getBooleanField(Object target, String name) throws Exception {
        Field f = getDeclaredField(target.getClass(), name);
        return f.getBoolean(target);
    }

    private static Object getField(Object target, String name) throws Exception {
        Field f = getDeclaredField(target.getClass(), name);
        return f.get(target);
    }

    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = getDeclaredField(target.getClass(), name);
        f.set(target, value);
    }

    private static Field getDeclaredField(Class<?> clazz, String name) throws Exception {
        Field f = null;
        Class<?> cur = clazz;
        while (cur != null) {
            try {
                f = cur.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                cur = cur.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }
}
