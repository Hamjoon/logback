package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_getOptional_1_SBTest {

    @Test
    public void testGetOptional() {
        // Create a fresh IncludeModel instance
        IncludeModel model = new IncludeModel();

        // By default the optional attribute should be null
        assertNull("optional should be null before it is set", model.getOptional());

        // Set the optional attribute to a non‑null value
        String expected = "true";
        model.setOptional(expected);

        // Verify that the getter returns the value we just set
        assertEquals("optional getter should return the value set via setter", expected, model.getOptional());

        // Change the value again to ensure the getter reflects updates
        String another = "false";
        model.setOptional(another);
        assertEquals("optional getter should reflect the latest value", another, model.getOptional());
    }
}
