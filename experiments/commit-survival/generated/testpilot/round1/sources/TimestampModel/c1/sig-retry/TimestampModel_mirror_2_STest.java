package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link TimestampModel#mirror(Model)}.
 *
 * The original {@code TimestampModel} does not expose public accessor methods
 * for its internal state (pattern and timeZone).  This test therefore uses
 * reflection to initialise a source instance and to verify that the target
 * instance receives the same values after the {@code mirror} call.
 */
public class TimestampModel_mirror_2_STest {

    /**
     * Subclass that exposes the protected {@code mirror} method for testing.
     */
    private static class TestableTimestampModel extends TimestampModel {
        void callMirror(Model that) {
            super.mirror(that);
        }
    }

    /**
     * Helper that sets a (possibly private) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set field '" + fieldName + "'", e);
        }
    }

    /**
     * Helper that reads a (possibly private) field via reflection.
     */
    private static Object getField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException("Unable to get field '" + fieldName + "'", e);
        }
    }

    @Test
    public void testMirror() {
        // Prepare a source TimestampModel with known state using reflection
        TimestampModel source = new TimestampModel();
        setField(source, "pattern", "yyyy-MM-dd HH:mm:ss");
        setField(source, "timeZone", "UTC");

        // Target instance that will receive the mirrored state
        TestableTimestampModel target = new TestableTimestampModel();

        // Perform the mirror operation
        target.callMirror(source);

        // Verify that the target now has the same values as the source
        assertEquals("Pattern should be mirrored",
                getField(source, "pattern"),
                getField(target, "pattern"));

        assertEquals("TimeZone should be mirrored",
                getField(source, "timeZone"),
                getField(target, "timeZone"));
    }
}
