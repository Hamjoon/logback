package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_getPropertyValue_3_STest {

    @Test
    public void testGetPropertyValue() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // When no resource is configured the result should be null
        assertNull("Property value should be null when resource is not set", definer.getPropertyValue());

        // Existing resource – use a core JDK class that is always on the classpath
        definer.setResource("java/lang/String.class");
        assertEquals("Property value should be \"true\" for an existing resource",
                "true", definer.getPropertyValue());

        // Non‑existing resource – any bogus name will do
        definer.setResource("nonexistent/resource/xyz");
        assertEquals("Property value should be \"false\" for a missing resource",
                "false", definer.getPropertyValue());
    }
}
