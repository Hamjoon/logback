package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_getPropertyValue_3_SBDTest {

    @Test
    public void testGetPropertyValue() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // 1. Resource that is known to exist on the classpath
        definer.setResource("java/lang/String.class");
        String existingResult = definer.getPropertyValue();
        assertEquals("true", existingResult);

        // 2. Resource that does NOT exist on the classpath
        definer.setResource("nonexistent/resource.xyz");
        String missingResult = definer.getPropertyValue();
        assertEquals("false", missingResult);
    }
}
