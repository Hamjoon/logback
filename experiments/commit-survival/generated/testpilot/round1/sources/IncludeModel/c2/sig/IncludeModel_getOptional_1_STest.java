package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_getOptional_1_STest {

    @Test
    public void testGetOptional() {
        // Create a fresh IncludeModel instance
        IncludeModel model = new IncludeModel();

        // By default the optional attribute should be null (not set)
        assertNull("Optional should be null before any setter call", model.getOptional());

        // Set the optional attribute to a non‑null value and verify the getter returns it
        model.setOptional("true");
        assertEquals("Optional getter should return the value set via setter", "true", model.getOptional());

        // Change the value to another string and verify again
        model.setOptional("false");
        assertEquals("Optional getter should reflect the latest value set", "false", model.getOptional());

        // Reset the optional attribute to null and verify the getter returns null again
        model.setOptional(null);
        assertNull("Optional should be null after resetting to null", model.getOptional());
    }
}
