package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link PropertyModel#getValue()}.
 * <p>
 * The test creates a {@code PropertyModel} instance, injects a value into the
 * private {@code value} field via reflection and verifies that {@code getValue()}
 * returns the injected value.
 * </p>
 */
public class PropertyModel_getValue_3_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // Arrange: create the model and set the private field "value"
        PropertyModel model = new PropertyModel();

        // Use reflection to bypass encapsulation (the class under test does not expose a setter)
        Field valueField = PropertyModel.class.getDeclaredField("value");
        valueField.setAccessible(true);
        String expected = "expectedValue";
        valueField.set(model, expected);

        // Act: retrieve the value via the public getter
        String actual = model.getValue();

        // Assert: the getter should return the value we injected
        assertEquals("The getter should return the value stored in the private field", expected, actual);
    }
}
