package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_getPropertyValue_3_SDTest {

    @Test
    public void testGetPropertyValue() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // ---- existing resource on the classpath ----
        // java/lang/Object.class is guaranteed to be present in any standard JRE
        definer.setResource("java/lang/Object.class");
        String existingResult = definer.getPropertyValue();
        assertEquals("true", existingResult);

        // ---- non‑existing resource ----
        definer.setResource("this/does/not/exist.xyz");
        String missingResult = definer.getPropertyValue();
        assertEquals("false", missingResult);
    }
}
