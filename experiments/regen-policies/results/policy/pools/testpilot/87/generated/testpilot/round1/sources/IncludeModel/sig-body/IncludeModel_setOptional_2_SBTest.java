package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link IncludeModel#setOptional(String)}.
 */
public class IncludeModel_setOptional_2_SBTest {

    @Test
    public void testSetOptional() throws Exception {
        // Arrange
        IncludeModel model = new IncludeModel();

        // Act – set a non‑null value
        model.setOptional("true");

        // Assert – the private field 'optional' must contain the value we set
        Field optionalField = IncludeModel.class.getDeclaredField("optional");
        optionalField.setAccessible(true);
        Object value = optionalField.get(model);
        assertEquals("The optional field should be set to the supplied string", "true", value);

        // Act – set a null value
        model.setOptional(null);

        // Assert – the field should now be null
        Object nullValue = optionalField.get(model);
        assertNull("The optional field should be null after setting null", nullValue);
    }
}
