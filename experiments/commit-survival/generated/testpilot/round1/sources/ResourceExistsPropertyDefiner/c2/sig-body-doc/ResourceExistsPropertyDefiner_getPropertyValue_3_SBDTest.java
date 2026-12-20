package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_getPropertyValue_3_SBDTest {

    @Test
    public void testGetPropertyValue() {
        // 1. When the resource property is not set, the method should log an error and return null.
        ResourceExistsPropertyDefiner definerNoResource = new ResourceExistsPropertyDefiner();
        assertNull("Expected null when resource is not set", definerNoResource.getPropertyValue());

        // 2. When a known existing resource is supplied, the method should return "true".
        ResourceExistsPropertyDefiner definerExists = new ResourceExistsPropertyDefiner();
        // "java/lang/String.class" is guaranteed to be on the classpath of any JVM.
        definerExists.setResource("java/lang/String.class");
        assertEquals("true", definerExists.getPropertyValue());

        // 3. When a non‑existent resource is supplied, the method should return "false".
        ResourceExistsPropertyDefiner definerMissing = new ResourceExistsPropertyDefiner();
        definerMissing.setResource("nonexistent/resource/does/not/exist.xyz");
        assertEquals("false", definerMissing.getPropertyValue());
    }
}
