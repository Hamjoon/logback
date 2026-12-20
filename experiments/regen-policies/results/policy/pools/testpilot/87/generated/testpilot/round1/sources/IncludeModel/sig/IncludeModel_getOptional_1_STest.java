package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_getOptional_1_STest {

    @Test
    public void testGetOptional() {
        // Create a fresh IncludeModel instance
        IncludeModel includeModel = new IncludeModel();

        // By default the optional attribute should be null
        assertNull("Optional should be null before it is set", includeModel.getOptional());

        // Set the optional attribute to a specific value
        String expected = "true";
        includeModel.setOptional(expected);

        // Verify that getOptional returns the value we set
        assertEquals("Optional value should match the one set via setOptional()", expected, includeModel.getOptional());

        // Change the value to another string and verify again
        expected = "false";
        includeModel.setOptional(expected);
        assertEquals("Optional value should reflect the latest set value", expected, includeModel.getOptional());
    }
}
