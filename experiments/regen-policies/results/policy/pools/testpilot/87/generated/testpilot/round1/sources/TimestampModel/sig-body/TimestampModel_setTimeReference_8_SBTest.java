package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimestampModel#setTimeReference(String)}.
 */
public class TimestampModel_setTimeReference_8_SBTest {

    @Test
    public void testSetTimeReference() throws Exception {
        // Arrange: create a fresh model instance
        TimestampModel model = new TimestampModel();

        // Act & Assert: set a regular (non‑null) value and verify the private field is updated
        String expected = "epoch";
        model.setTimeReference(expected);
        Field timeRefField = TimestampModel.class.getDeclaredField("timeReference");
        timeRefField.setAccessible(true);
        Object actual = timeRefField.get(model);
        assertEquals("The timeReference field should contain the value passed to setTimeReference",
                     expected, actual);

        // Act & Assert: set a null value and verify the field becomes null
        model.setTimeReference(null);
        actual = timeRefField.get(model);
        assertNull("The timeReference field should be null after setting null", actual);
    }
}
