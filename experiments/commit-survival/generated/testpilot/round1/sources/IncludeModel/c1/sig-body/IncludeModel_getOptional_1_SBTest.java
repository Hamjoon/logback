package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_getOptional_1_SBTest {

    @Test
    public void testGetOptional() {
        // Create an IncludeModel instance
        IncludeModel includeModel = new IncludeModel();

        // By default the optional attribute should be null
        assertNull("Optional should be null before being set", includeModel.getOptional());

        // Set the optional attribute to a non‑null value
        String expected = "true";
        includeModel.setOptional(expected);

        // Verify that getOptional returns the value that was set
        assertEquals("Optional getter should return the value set via setter", expected, includeModel.getOptional());

        // Change the optional attribute to another value and verify again
        expected = "false";
        includeModel.setOptional(expected);
        assertEquals("Optional getter should reflect the latest value set", expected, includeModel.getOptional());
    }
}
