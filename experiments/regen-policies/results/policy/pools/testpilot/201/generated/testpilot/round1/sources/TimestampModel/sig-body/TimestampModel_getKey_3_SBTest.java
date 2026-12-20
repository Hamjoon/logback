package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimestampModel#getKey()}.
 */
public class TimestampModel_getKey_3_SBTest {

    @Test
    public void testGetKey() throws Exception {
        // Arrange: create a TimestampModel instance and inject a known name.
        TimestampModel model = new TimestampModel();

        // The name field is defined in the superclass (ModelBase) as a private String.
        // Use reflection to set it directly, avoiding any dependency on a setter that may not exist.
        Field nameField = TimestampModel.class.getSuperclass().getDeclaredField("name");
        nameField.setAccessible(true);
        String expectedKey = "myTimestampKey";
        nameField.set(model, expectedKey);

        // Act: retrieve the key via the method under test.
        String actualKey = model.getKey();

        // Assert: the key should be exactly the name we injected.
        assertEquals("The key returned by getKey() should match the injected name.", expectedKey, actualKey);
    }
}
