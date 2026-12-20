package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_setResource_2_SBTest {

    @Test
    public void testSetResource() {
        ResourceExistsPropertyDefiner def = new ResourceExistsPropertyDefiner();

        // 1. Set a known existing resource and verify that the property evaluates to "true"
        def.setResource("java/lang/String.class");
        String resultExisting = def.getPropertyValue();
        assertEquals("true", resultExisting);

        // 2. Set a non‑existent resource and verify that the property evaluates to "false"
        def.setResource("nonexistent/resource.xyz");
        String resultMissing = def.getPropertyValue();
        assertEquals("false", resultMissing);
    }
}
