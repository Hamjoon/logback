package ch.qos.logback.core.property;

import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_getPropertyValue_3_SDTest {

    @Test
    public void testGetPropertyValue() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // Existing resource – the class file of ResourceExistsPropertyDefiner itself.
        String existingResource = "ch/qos/logback/core/property/ResourceExistsPropertyDefiner.class";
        definer.setResource(existingResource);
        String trueResult = definer.getPropertyValue();
        assertEquals("true", trueResult);

        // Non‑existing resource.
        String missingResource = "nonexistent/resource/does_not_exist_12345.xyz";
        definer.setResource(missingResource);
        String falseResult = definer.getPropertyValue();
        assertEquals("false", falseResult);
    }
}
