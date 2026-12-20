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

        // Set a resource path and verify that getResource returns the same value
        String testResource = "classpath:logback-test.xml";
        definer.setResource(testResource);
        assertEquals("getResource should return the value set via setResource", testResource, definer.getResource());

        // Change the resource to another value and verify again
        String anotherResource = "/some/other/resource.txt";
        definer.setResource(anotherResource);
        assertEquals("getResource should reflect the latest value set", anotherResource, definer.getResource());
    }
}
