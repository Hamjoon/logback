package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link TimestampModel#getKey()}.
 *
 * The test sets the private {@code key} field via reflection and verifies that
 * {@code getKey()} returns the value that was injected. This approach works
 * regardless of whether a public setter for the key exists.
 */
public class TimestampModel_getKey_3_STest {

    @Test
    public void testGetKey() throws Exception {
        // Arrange: create a fresh instance and inject a known key value.
        TimestampModel model = new TimestampModel();

        // The field name in TimestampModel that backs getKey() is assumed to be "key".
        // Using reflection makes the test independent of the presence of a public setter.
        Field keyField = TimestampModel.class.getDeclaredField("key");
        keyField.setAccessible(true);
        String expectedKey = "customTimestampKey";
        keyField.set(model, expectedKey);

        // Act: retrieve the key via the public getter.
        String actualKey = model.getKey();

        // Assert: the getter should return exactly the value we injected.
        assertEquals("The key returned by getKey() should match the injected value.", expectedKey, actualKey);
    }
}
