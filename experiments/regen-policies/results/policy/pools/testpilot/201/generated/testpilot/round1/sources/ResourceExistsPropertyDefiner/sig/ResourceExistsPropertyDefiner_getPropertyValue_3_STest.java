package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_getPropertyValue_3_STest {

    @Test
    public void testGetPropertyValue() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // Existing resource – should return "true"
        definer.setResource("java/lang/String.class");
        String existingResult = definer.getPropertyValue();
        assertEquals("true", existingResult);

        // Non‑existing resource – should return "false"
        definer.setResource("nonexistent/resource/xyz123");
        String missingResult = definer.getPropertyValue();
        assertEquals("false", missingResult);
    }
}
