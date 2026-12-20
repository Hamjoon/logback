package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class TimestampModel_setTimeReference_8_SBTest {

    @Test
    public void testSetTimeReference() {
        TimestampModel model = new TimestampModel();

        // Verify that a normal string is stored correctly
        String expected = "myTimeRef";
        model.setTimeReference(expected);
        try {
            Field timeRefField = TimestampModel.class.getDeclaredField("timeReference");
            timeRefField.setAccessible(true);
            Object actual = timeRefField.get(model);
            assertEquals("The timeReference field should contain the value set via setTimeReference",
                         expected, actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access timeReference field via reflection: " + e);
        }

        // Verify that setting null results in a null field value
        model.setTimeReference(null);
        try {
            Field timeRefField = TimestampModel.class.getDeclaredField("timeReference");
            timeRefField.setAccessible(true);
            Object actual = timeRefField.get(model);
            assertNull("The timeReference field should be null after setting null", actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access timeReference field via reflection: " + e);
        }
    }
}
