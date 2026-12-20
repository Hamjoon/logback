package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimestampModel#setDatePattern(String)}.
 */
public class TimestampModel_setDatePattern_6_SBTest {

    @Test
    public void testSetDatePattern() {
        TimestampModel model = new TimestampModel();

        // first, set a non‑null pattern and verify the internal state
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        model.setDatePattern(pattern);
        try {
            Field field = TimestampModel.class.getDeclaredField("datePattern");
            field.setAccessible(true);
            Object value = field.get(model);
            assertEquals("The datePattern field should contain the value passed to setDatePattern",
                         pattern, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while accessing datePattern field: " + e);
        }

        // second, set a null pattern and verify that the field becomes null
        model.setDatePattern(null);
        try {
            Field field = TimestampModel.class.getDeclaredField("datePattern");
            field.setAccessible(true);
            Object value = field.get(model);
            assertNull("The datePattern field should be null after setting a null pattern", value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while accessing datePattern field: " + e);
        }
    }
}
