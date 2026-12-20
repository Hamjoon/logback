package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link PropertyModel#getValue()}.
 *
 * The test creates a {@code PropertyModel} instance, injects a value into the
 * (presumably) private {@code value} field via reflection and verifies that the
 * public {@code getValue()} accessor returns the same value.  This approach
 * works regardless of whether the class provides a public setter or a
 * constructor that accepts the value.
 */
public class PropertyModel_getValue_3_STest {

    @Test
    public void testGetValue() throws Exception {
        // Arrange: create a fresh instance
        PropertyModel model = new PropertyModel();

        // Use reflection to set the internal "value" field (the field name is
        // taken from the Logback source; if the implementation changes the
        // test will fail, which is appropriate for a unit test of this method).
        Field valueField = PropertyModel.class.getDeclaredField("value");
        valueField.setAccessible(true);
        String expected = "sampleValue";
        valueField.set(model, expected);

        // Act: retrieve the value via the public getter
        String actual = model.getValue();

        // Assert: the getter should return the value we injected
        assertEquals("The getter should return the value stored in the field", expected, actual);
    }
}
