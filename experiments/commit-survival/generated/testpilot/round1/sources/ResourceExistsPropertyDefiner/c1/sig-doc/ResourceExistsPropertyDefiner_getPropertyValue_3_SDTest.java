package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_getPropertyValue_3_SDTest {

    @Test
    public void testGetPropertyValue() {
        // Resource that is guaranteed to be on the classpath (the String class)
        ResourceExistsPropertyDefiner existsDefiner = new ResourceExistsPropertyDefiner();
        existsDefiner.setResource("java/lang/String.class");
        String existsResult = existsDefiner.getPropertyValue();
        assertEquals("true", existsResult);

        // Resource that does not exist
        ResourceExistsPropertyDefiner missingDefiner = new ResourceExistsPropertyDefiner();
        missingDefiner.setResource("nonexistent.resource.abc");
        String missingResult = missingDefiner.getPropertyValue();
        assertEquals("false", missingResult);
    }
}
