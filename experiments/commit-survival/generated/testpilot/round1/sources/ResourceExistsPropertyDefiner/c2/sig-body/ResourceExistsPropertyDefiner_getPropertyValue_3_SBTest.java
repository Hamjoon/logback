package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_getPropertyValue_3_SBTest {

    @Test
    public void testGetPropertyValue() {
        // 1. When the "resource" property is not set, the method should return null.
        ResourceExistsPropertyDefiner defNoResource = new ResourceExistsPropertyDefiner();
        // No call to setResource – the internal resource string stays null/empty.
        assertNull("Expected null when resource property is not set", defNoResource.getPropertyValue());

        // 2. When a known class‑path resource exists, the method should return "true".
        ResourceExistsPropertyDefiner defExists = new ResourceExistsPropertyDefiner();
        // "java/lang/String.class" is guaranteed to be on the runtime classpath.
        defExists.setResource("java/lang/String.class");
        String existsResult = defExists.getPropertyValue();
        assertEquals("Expected \"true\" for an existing resource", "true", existsResult);

        // 3. When a resource does not exist, the method should return "false".
        ResourceExistsPropertyDefiner defMissing = new ResourceExistsPropertyDefiner();
        defMissing.setResource("nonexistent/resource/does/not/exist.xyz");
        String missingResult = defMissing.getPropertyValue();
        assertEquals("Expected \"false\" for a missing resource", "false", missingResult);
    }
}
