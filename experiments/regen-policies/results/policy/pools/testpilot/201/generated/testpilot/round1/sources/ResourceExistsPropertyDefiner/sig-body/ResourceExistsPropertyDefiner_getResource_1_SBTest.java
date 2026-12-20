package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_getResource_1_SBTest {

    @Test
    public void testGetResource() {
        // Create the definer instance
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // By default the resource string should be null
        assertNull("Resource should be null before it is set", definer.getResource());

        // Define a test resource path
        String testResource = "classpath:logback-test.xml";

        // Set the resource using the public setter (provided by the definer)
        definer.setResource(testResource);

        // Verify that getResource returns exactly the value that was set
        assertEquals("getResource should return the value supplied via setResource",
                     testResource, definer.getResource());
    }
}
