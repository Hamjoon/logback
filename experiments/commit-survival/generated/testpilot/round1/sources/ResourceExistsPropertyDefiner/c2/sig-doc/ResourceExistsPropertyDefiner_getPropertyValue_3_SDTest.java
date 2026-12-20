package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_getPropertyValue_3_SDTest {

    @Test
    public void testGetPropertyValue() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // Test with a resource that is guaranteed to exist on the classpath
        definer.setResource("java/lang/String.class");
        String existingResult = definer.getPropertyValue();
        assertEquals("true", existingResult);

        // Test with a resource that does not exist
        definer.setResource("this/does/not/exist/xyz12345.txt");
        String missingResult = definer.getPropertyValue();
        assertEquals("false", missingResult);
    }
}
