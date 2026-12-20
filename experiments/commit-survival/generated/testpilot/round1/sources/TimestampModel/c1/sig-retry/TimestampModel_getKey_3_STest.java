package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Unit test for {@link TimestampModel#getKey()}.
 *
 * The test injects a value into the private {@code key} field (which may be
 * declared in a superclass) via reflection and verifies that {@code getKey()}
 * returns the injected value.
 */
public class TimestampModel_getKey_3_STest {

    @Test
    public void testGetKey() throws Exception {
        // Arrange: create a fresh instance.
        TimestampModel model = new TimestampModel();

        // The backing field for getKey() is named "key", but it may be declared
        // in a superclass of TimestampModel. Walk the class hierarchy until we
        // find it.
        Field keyField = null;
        Class<?> clazz = TimestampModel.class;
        while (clazz != null) {
            try {
                keyField = clazz.getDeclaredField("key");
                break;                     // found it
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass(); // continue with the parent class
            }
        }

        // If the field cannot be found, fail the test with a clear message.
        assertNotNull("Unable to locate the 'key' field in TimestampModel hierarchy.", keyField);

        // Make the field accessible and inject the expected value.
        keyField.setAccessible(true);
        String expectedKey = "customTimestampKey";
        keyField.set(model, expectedKey);

        // Act: retrieve the key via the public getter.
        String actualKey = model.getKey();

        // Assert: the getter should return exactly the value we injected.
        assertEquals("The key returned by getKey() should match the injected value.",
                     expectedKey, actualKey);
    }
}
