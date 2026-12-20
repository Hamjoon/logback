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
        // Arrange: create a model and inject a known value into the private field
        TimestampModel model = new TimestampModel();
        String expected = "2023-01-01T00:00:00Z";

        // Use reflection to set the private 'timeReference' field (in case no public setter exists)
        Field timeRefField = TimestampModel.class.getDeclaredField("timeReference");
        timeRefField.setAccessible(true);
        timeRefField.set(model, expected);

        // Act: retrieve the value via the public getter
        String actual = model.getTimeReference();

        // Assert: the getter should return exactly the value we injected
        assertEquals("The timeReference returned by getTimeReference() should match the injected value",
                     expected, actual);
    }
}
