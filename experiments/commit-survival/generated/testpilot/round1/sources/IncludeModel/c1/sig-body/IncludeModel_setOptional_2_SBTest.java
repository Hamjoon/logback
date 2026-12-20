package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class IncludeModel_setOptional_2_SBTest {

    @Test
    public void testSetOptional() throws Exception {
        // Create the model instance
        IncludeModel model = new IncludeModel();

        // Access the private 'optional' field via reflection
        Field optionalField = IncludeModel.class.getDeclaredField("optional");
        optionalField.setAccessible(true);

        // Initially the field should be null
        assertNull("optional should be null before any call to setOptional", optionalField.get(model));

        // Set to a non‑null value and verify
        model.setOptional("true");
        assertEquals("optional should be set to 'true'", "true", optionalField.get(model));

        // Change to another non‑null value and verify
        model.setOptional("false");
        assertEquals("optional should be set to 'false'", "false", optionalField.get(model));

        // Set to null and verify that the field becomes null again
        model.setOptional(null);
        assertNull("optional should be null after setting null", optionalField.get(model));
    }
}
