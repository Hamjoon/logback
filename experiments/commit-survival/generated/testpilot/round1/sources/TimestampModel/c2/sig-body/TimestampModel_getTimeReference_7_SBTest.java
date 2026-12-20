package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class TimestampModel_getTimeReference_7_SBTest {

    @Test
    public void testGetTimeReference() throws Exception {
        // Arrange: create a TimestampModel instance and inject a known value
        TimestampModel model = new TimestampModel();

        // Use reflection to set the private field 'timeReference' (if no public setter exists)
        Field timeRefField = TimestampModel.class.getDeclaredField("timeReference");
        timeRefField.setAccessible(true);
        String expected = "2023-10-31T12:34:56Z";
        timeRefField.set(model, expected);

        // Act: retrieve the value via the getter
        String actual = model.getTimeReference();

        // Assert: the getter should return the value we injected
        assertEquals("The getTimeReference() method should return the injected timeReference value.", expected, actual);
    }
}
