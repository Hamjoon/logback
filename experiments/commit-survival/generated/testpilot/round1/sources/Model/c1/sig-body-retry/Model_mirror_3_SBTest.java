package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link Model#mirror(Model)}.
 * The test creates two concrete {@link Model} instances, populates the source
 * with known values (using reflection to bypass visibility), invokes {@code mirror}
 * on the target and then verifies that all relevant fields have been copied.
 */
public class Model_mirror_3_SBTest {

    /**
     * Simple concrete subclass of {@link Model} used for testing.
     */
    private static class TestModel extends Model {
        // No additional behaviour; inherits the protected fields.
    }

    @Test
    public void testMirror() throws Exception {
        // --- arrange ---------------------------------------------------------
        TestModel source = new TestModel();
        setField(source, "tag", "myTag");
        setField(source, "bodyText", "some body text");
        setField(source, "lineNumber", 123);

        TestModel target = new TestModel(); // fields are default (null / 0)

        // --- act -------------------------------------------------------------
        target.mirror(source);

        // --- assert ----------------------------------------------------------
        assertEquals("myTag", getField(target, "tag"));
        assertEquals("some body text", getField(target, "bodyText"));
        // Explicitly compare Integer objects to avoid overload ambiguity
        assertEquals(Integer.valueOf(123), getField(target, "lineNumber"));
    }

    /**
     * Helper to set a (possibly private) field via reflection.
     */
    private static void setField(Object obj, String fieldName, Object value) throws Exception {
        Field f = obj.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(obj, value);
    }

    /**
     * Helper to retrieve a (possibly private) field via reflection.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object obj, String fieldName) throws Exception {
        Field f = obj.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return (T) f.get(obj);
    }
}
