package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimestampModel#getTimeReference()}.
 */
public class TimestampModel_getTimeReference_7_SBTest {

    @Test
    public void testGetTimeReference() throws Exception {
        // Verify the default value is null
        TimestampModel defaultModel = new TimestampModel();
        assertNull("Default timeReference should be null", defaultModel.getTimeReference());

        // Set a custom value via reflection (in case no public setter exists)
        TimestampModel model = new TimestampModel();
        String expected = "2023-12-31T23:59:59Z";

        Field timeRefField = TimestampModel.class.getDeclaredField("timeReference");
        timeRefField.setAccessible(true);
        timeRefField.set(model, expected);

        // Verify that getTimeReference returns the value we injected
        assertEquals("getTimeReference should return the value set in the field", expected, model.getTimeReference());
    }
}
