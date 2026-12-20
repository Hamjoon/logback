package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_getResource_1_SBTest {

    @Test
    public void testGetResource() {
        // Arrange: create the definer and set a known resource string
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        String expectedResource = "classpath:my/test/resource.txt";
        definer.setResource(expectedResource);

        // Act: retrieve the resource string via the getter
        String actualResource = definer.getResource();

        // Assert: the getter should return exactly what was set
        assertEquals("The getResource() method should return the value set via setResource()", 
                     expectedResource, actualResource);
    }
}
