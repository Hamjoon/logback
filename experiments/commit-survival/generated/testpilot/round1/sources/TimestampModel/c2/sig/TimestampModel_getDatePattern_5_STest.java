package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimestampModel#getDatePattern()}.
 */
public class TimestampModel_getDatePattern_5_STest {

    @Test
    public void testGetDatePattern() {
        // Create a fresh instance
        TimestampModel model = new TimestampModel();

        // By default the pattern should be null (or empty depending on implementation)
        // We accept both null and empty string as a reasonable default.
        String defaultPattern = model.getDatePattern();
        assertTrue("Default pattern should be null or empty",
                defaultPattern == null || defaultPattern.isEmpty());

        // Define a concrete pattern to inject
        String expectedPattern = "yyyy-MM-dd HH:mm:ss.SSS";

        // Try to set the private field directly via reflection.
        // This works regardless of whether a public setter exists.
        try {
            Field field = TimestampModel.class.getDeclaredField("datePattern");
            field.setAccessible(true);
            field.set(model, expectedPattern);
        } catch (NoSuchFieldException e) {
            // If the field name is different, fail the test with a clear message.
            fail("TimestampModel does not have a field named 'datePattern': " + e);
        } catch (IllegalAccessException e) {
            fail("Unable to access 'datePattern' field: " + e);
        }

        // Verify that the getter now returns the value we injected.
        assertEquals("getDatePattern should return the value set via reflection",
                expectedPattern, model.getDatePattern());
    }
}
