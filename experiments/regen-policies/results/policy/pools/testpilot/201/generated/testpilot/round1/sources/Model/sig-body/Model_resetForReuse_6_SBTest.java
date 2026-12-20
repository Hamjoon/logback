package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.ArrayList;
import java.lang.reflect.Field;

/**
 * Tests the {@link Model#resetForReuse()} method.
 * The test verifies that:
 * <ul>
 *   <li>the {@code handled} and {@code skipped} flags are cleared,</li>
 *   <li>the method is invoked on all sub‑models recursively.</li>
 * </ul>
 */
public class Model_resetForReuse_6_SBTest {

    /**
     * Simple concrete subclass that records whether {@code resetForReuse}
     * has been executed. It delegates to {@code super.resetForReuse()}
     * so the real implementation is exercised.
     */
    private static class TestModel extends Model {
        boolean resetInvoked = false;

        @Override
        public void resetForReuse() {
            super.resetForReuse();   // execute the real logic
            resetInvoked = true;    // mark that we have been called
        }
    }

    @Test
    public void testResetForReuse() throws Exception {
        // ----- arrange -------------------------------------------------------
        TestModel parent = new TestModel();
        TestModel child  = new TestModel();

        // force the flags to true so we can see them being cleared
        setBooleanField(parent, "handled", true);
        setBooleanField(parent, "skipped", true);
        setBooleanField(child,  "handled", true);
        setBooleanField(child,  "skipped", true);

        // inject the child into the parent's sub‑model list
        @SuppressWarnings("unchecked")
        List<Model> subModels = (List<Model>) getField(parent, "subModels");
        if (subModels == null) {
            subModels = new ArrayList<>();
            setField(parent, "subModels", subModels);
        }
        subModels.add(child);

        // ----- act -----------------------------------------------------------
        parent.resetForReuse();

        // ----- assert --------------------------------------------------------
        // flags on the parent must be cleared
        assertFalse("parent.handled should be false after reset", (boolean) getField(parent, "handled"));
        assertFalse("parent.skipped should be false after reset", (boolean) getField(parent, "skipped"));
        // the parent’s own reset implementation must have been executed
        assertTrue("parent.resetInvoked should be true", parent.resetInvoked);

        // flags on the child must also be cleared
        assertFalse("child.handled should be false after reset", (boolean) getField(child, "handled"));
        assertFalse("child.skipped should be false after reset", (boolean) getField(child, "skipped"));
        // and the child's reset must have been called recursively
        assertTrue("child.resetInvoked should be true", child.resetInvoked);
    }

    // -----------------------------------------------------------------------
    // Helper reflection utilities (kept private to avoid polluting the test API)
    // -----------------------------------------------------------------------
    private static Object getField(Object target, String name) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        return f.get(target);
    }

    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static void setBooleanField(Object target, String name, boolean value) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        f.setBoolean(target, value);
    }

    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> cur = clazz;
        while (cur != null) {
            try {
                return cur.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                cur = cur.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }
}
