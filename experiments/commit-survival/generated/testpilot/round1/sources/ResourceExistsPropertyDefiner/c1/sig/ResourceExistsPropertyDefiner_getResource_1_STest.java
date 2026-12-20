package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_getResource_1_STest {

    @Test
    public void testGetResource() {
        // Create an instance of the class under test
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // Initially the resource should be null
        assertNull("Resource should be null before being set", definer.getResource());

        // Define a test resource name
        String testResource = "some/test/resource.txt";

        // Set the resource using the public setter
        definer.setResource(testResource);

        // Verify that getResource returns the exact value that was set
        assertEquals("getResource should return the value set via setResource",
                     testResource, definer.getResource());

        // Change the resource to another value and verify again
        String anotherResource = "another/resource.xml";
        definer.setResource(anotherResource);
        assertEquals("getResource should reflect the most recent value set",
                     anotherResource, definer.getResource());
    }
}
