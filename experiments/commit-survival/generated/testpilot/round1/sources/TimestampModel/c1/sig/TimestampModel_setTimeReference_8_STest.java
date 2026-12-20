package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_setTimeReference_8_STest {

    @Test
    public void testSetTimeReference() {
        // Arrange: create a fresh TimestampModel instance
        TimestampModel model = new TimestampModel();

        // Act: set a valid time reference value
        String expected = "CURRENT_TIME";
        model.setTimeReference(expected);

        // Assert: the model should retain the value that was set
        // Assuming TimestampModel provides a getter for the timeReference property.
        // If such a getter does not exist, we fall back to reflection.
        try {
            // Preferred: use the public getter if available
            java.lang.reflect.Method getter = TimestampModel.class.getMethod("getTimeReference");
            Object actual = getter.invoke(model);
            assertEquals("The timeReference should be set to the value provided.", expected, actual);
        } catch (NoSuchMethodException nsme) {
            // Fallback: access the private field directly via reflection
            try {
                java.lang.reflect.Field field = TimestampModel.class.getDeclaredField("timeReference");
                field.setAccessible(true);
                Object actual = field.get(model);
                assertEquals("The timeReference field should be set to the value provided.", expected, actual);
            } catch (Exception e) {
                fail("Unable to verify timeReference value via reflection: " + e);
            }
        } catch (Exception e) {
            fail("Unexpected exception while invoking getTimeReference(): " + e);
        }

        // Additional sanity check: setting to null should result in a null value (if allowed)
        model.setTimeReference(null);
        try {
            java.lang.reflect.Method getter = TimestampModel.class.getMethod("getTimeReference");
            Object actual = getter.invoke(model);
            assertNull("The timeReference should be null after setting null.", actual);
        } catch (NoSuchMethodException nsme) {
            try {
                java.lang.reflect.Field field = TimestampModel.class.getDeclaredField("timeReference");
                field.setAccessible(true);
                Object actual = field.get(model);
                assertNull("The timeReference field should be null after setting null.", actual);
            } catch (Exception e) {
                fail("Unable to verify null timeReference via reflection: " + e);
            }
        } catch (Exception e) {
            fail("Unexpected exception while checking null timeReference: " + e);
        }
    }
}
