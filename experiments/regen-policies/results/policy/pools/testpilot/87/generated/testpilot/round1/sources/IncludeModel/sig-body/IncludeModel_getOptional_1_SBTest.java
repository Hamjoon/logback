package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link IncludeModel#getOptional()}.
 */
public class IncludeModel_getOptional_1_SBTest {

    @Test
    public void testGetOptional() throws Exception {
        // Create a fresh instance – the optional attribute should be null by default.
        IncludeModel model = new IncludeModel();
        assertNull("Optional should be null before it is set", model.getOptional());

        // Use reflection to inject a value into the private 'optional' field.
        Field optionalField = IncludeModel.class.getDeclaredField("optional");
        optionalField.setAccessible(true);
        String expected = "myOptionalValue";
        optionalField.set(model, expected);

        // Verify that the getter returns the value we injected.
        assertEquals("Getter should return the value set via reflection", expected, model.getOptional());
    }
}
