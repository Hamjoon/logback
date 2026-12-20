package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_setResource_2_SDTest {

    @Test
    public void testSetResource() {
        // Arrange – create the definer instance
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // 1️⃣ Existing resource: the class file of this test itself (always on the classpath)
        String existingResource = this.getClass().getName().replace('.', '/') + ".class";

        // Act – set the existing resource and query the property value
        definer.setResource(existingResource);
        // start the definer to satisfy the LifeCycle contract (no-op if already started)
        definer.start();
        String existingResult = definer.getPropertyValue();

        // Assert – the property should evaluate to "true"
        assertEquals("true", existingResult);

        // 2️⃣ Non‑existing resource
        String missingResource = "nonexistent_resource_12345.xyz";

        // Act – set the missing resource and query again
        definer.setResource(missingResource);
        // No need to restart; the definer is already started
        String missingResult = definer.getPropertyValue();

        // Assert – the property should evaluate to "false"
        assertEquals("false", missingResult);
    }
}
