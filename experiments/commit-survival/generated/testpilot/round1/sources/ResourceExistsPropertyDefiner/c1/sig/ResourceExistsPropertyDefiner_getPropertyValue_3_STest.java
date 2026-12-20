package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_getPropertyValue_3_STest {

    @Test
    public void testGetPropertyValue() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // 1. Existing resource – should return "true"
        definer.setResource("java/lang/String.class");
        String existingResult = definer.getPropertyValue();
        assertEquals("true", existingResult);

        // 2. Non‑existing resource – should return "false"
        definer.setResource("this/does/not/exist.xyz");
        String missingResult = definer.getPropertyValue();
        assertEquals("false", missingResult);

        // 3. Null resource – should return null (and log an error internally)
        definer.setResource(null);
        String nullResult = definer.getPropertyValue();
        assertNull(nullResult);
    }
}
