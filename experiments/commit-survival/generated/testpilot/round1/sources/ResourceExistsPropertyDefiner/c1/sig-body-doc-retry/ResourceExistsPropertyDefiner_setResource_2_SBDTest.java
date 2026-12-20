package ch.qos.logback.core.property;

import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_setResource_2_SBDTest {

    @Test
    public void testSetResource() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // Test with a resource that is guaranteed to exist on the classpath
        definer.setResource("java/lang/String.class");
        String existingResult = definer.getPropertyValue();
        assertEquals("true", existingResult);

        // Test with a resource that does not exist
        definer.setResource("nonexistent/resource/xyz.txt");
        String missingResult = definer.getPropertyValue();
        assertEquals("false", missingResult);
    }
}
