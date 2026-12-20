package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for the protected {@code mirror(Model)} method of {@link IfModel}.
 * The test creates two {@code IfModel} instances, populates the source with
 * values via reflection (to avoid relying on package‑private setters that may
 * not exist), invokes {@code mirror} on the target and then verifies that the
 * internal state of the target matches the source.
 */
public class IfModel_mirror_2_STest {

    @Test
    public void testMirror() throws Exception {
        // Create source IfModel and inject test data via reflection
        IfModel source = new IfModel();

        // Example internal fields that IfModel is expected to have.
        // The exact names are based on Logback's source code.
        setField(source, "condition", "someCondition");
        setField(source, "thenModel", new DummyModel("then"));
        setField(source, "elseModel", new DummyModel("else"));

        // Create target IfModel (initially empty)
        IfModel target = new IfModel();

        // Invoke the protected mirror method (accessible because we are in the same package)
        target.mirror(source);

        // Verify that the fields have been copied correctly
        assertEquals("someCondition", getField(target, "condition"));
        assertEquals("then", ((DummyModel) getField(target, "thenModel")).getName());
        assertEquals("else", ((DummyModel) getField(target, "elseModel")).getName());
    }

    /**
     * Helper to set a private or protected field via reflection.
     */
    private static void setField(Object obj, String fieldName, Object value) throws Exception {
        Field f = findField(obj.getClass(), fieldName);
        f.setAccessible(true);
        f.set(obj, value);
    }

    /**
     * Helper to get a private or protected field via reflection.
     */
    private static Object getField(Object obj, String fieldName) throws Exception {
        Field f = findField(obj.getClass(), fieldName);
        f.setAccessible(true);
        return f.get(obj);
    }

    /**
     * Walks the class hierarchy to locate the requested field.
     */
    private static Field findField(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + clazz);
    }

    /**
     * Minimal {@link Model} implementation used for testing.
     */
    private static class DummyModel extends Model {
        private final String name;

        DummyModel(String name) {
            this.name = name;
        }

        String getName() {
            return name;
        }

        // -----------------------------------------------------------------
        // Implement abstract members of {@link Model}
        // -----------------------------------------------------------------
        @Override
        public void addChild(Model child) {
            // no‑op for test
        }

        @Override
        public void setParent(Model parent) {
            // no‑op for test
        }

        @Override
        public Model getParent() {
            return null;
        }

        @Override
        public void setContext(Context context) {
            // no‑op for test
        }

        @Override
        public Context getContext() {
            return null;
        }

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        @Override
        public boolean isStarted() {
            return false;
        }
    }
}
