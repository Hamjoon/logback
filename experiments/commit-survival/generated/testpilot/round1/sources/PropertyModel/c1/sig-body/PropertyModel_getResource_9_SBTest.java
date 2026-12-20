package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_getResource_9_SBTest {

    @Test
    public void testGetResource() {
        // Create a fresh instance – the default resource should be null
        PropertyModel model = new PropertyModel();
        assertNull("Default resource should be null", model.getResource());

        // Set a non‑null resource and verify the getter returns the same value
        String expectedResource = "classpath:my-config.xml";
        model.setResource(expectedResource);
        assertEquals("Getter should return the value set via setter", expectedResource, model.getResource());

        // Set an empty string and verify the getter reflects it
        model.setResource("");
        assertEquals("Getter should return empty string when set to empty", "", model.getResource());

        // Finally, set the resource back to null and verify again
        model.setResource(null);
        assertNull("Getter should return null after setting resource to null", model.getResource());
    }
}
