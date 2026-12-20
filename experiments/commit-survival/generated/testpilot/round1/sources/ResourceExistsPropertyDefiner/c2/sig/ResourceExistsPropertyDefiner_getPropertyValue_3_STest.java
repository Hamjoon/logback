package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_getPropertyValue_3_STest {

    @Test
    public void testGetPropertyValue() {
        // 1. Resource that exists on the classpath should return "true"
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        definer.setResource("java/lang/String.class"); // guaranteed to exist in the JDK
        String value = definer.getPropertyValue();
        assertEquals("true", value);

        // 2. Resource that does not exist should return "false"
        definer.setResource("this_resource_does_not_exist_987654321");
        value = definer.getPropertyValue();
        assertEquals("false", value);

        // 3. When no resource is set the method should return null
        ResourceExistsPropertyDefiner noResourceDefiner = new ResourceExistsPropertyDefiner();
        value = noResourceDefiner.getPropertyValue();
        assertNull(value);
    }
}
