package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code mirror(Model)} method of {@link InsertFromJNDIModel}.
 * The test creates a source model, populates its fields via reflection,
 * invokes the mirror logic on a target model (exposed through a test subclass),
 * and finally verifies that the relevant fields have been copied.
 */
public class InsertFromJNDIModel_mirror_2_SBTest {

    /**
     * Subclass that makes the protected {@code mirror(Model)} method accessible for testing.
     */
    private static class TestableInsertFromJNDIModel extends InsertFromJNDIModel {
        /** Expose the protected mirror method as public for the test. */
        public void mirrorPublic(Model that) {
            super.mirror(that);
        }
    }

    @Test
    public void testMirror() throws Exception {
        // Arrange – create source model and set its fields via reflection
        TestableInsertFromJNDIModel source = new TestableInsertFromJNDIModel();

        setField(source, "as", "myAlias");
        setField(source, "envEntryName", "java:comp/env/jdbc/MyDS");
        setField(source, "scopeStr", "global");

        // Arrange – create target model (initially with different values)
        TestableInsertFromJNDIModel target = new TestableInsertFromJNDIModel();
        setField(target, "as", "otherAlias");
        setField(target, "envEntryName", "java:comp/env/jdbc/OtherDS");
        setField(target, "scopeStr", "local");

        // Act – mirror source into target
        target.mirrorPublic(source);

        // Assert – the three fields defined in InsertFromJNDIModel must be copied
        assertEquals("myAlias", getField(target, "as"));
        assertEquals("java:comp/env/jdbc/MyDS", getField(target, "envEntryName"));
        assertEquals("global", getField(target, "scopeStr"));
    }

    /**
     * Helper that sets a (possibly private) field on the given object.
     */
    private static void setField(Object obj, String fieldName, Object value) throws Exception {
        Field f = findField(obj.getClass(), fieldName);
        f.setAccessible(true);
        f.set(obj, value);
    }

    /**
     * Helper that retrieves a (possibly private) field value from the given object.
     */
    private static Object getField(Object obj, String fieldName) throws Exception {
        Field f = findField(obj.getClass(), fieldName);
        f.setAccessible(true);
        return f.get(obj);
    }

    /**
     * Walks the class hierarchy to locate the declared field.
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
}
