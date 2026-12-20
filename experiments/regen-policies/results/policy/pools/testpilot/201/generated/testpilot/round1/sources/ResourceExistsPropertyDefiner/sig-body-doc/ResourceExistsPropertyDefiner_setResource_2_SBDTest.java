package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_setResource_2_SBDTest {

    @Test
    public void testSetResource() {
        // Create the definer instance
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // --------------------------------------------------------------------
        // 1) Verify that a known existing class‑path resource is reported as true
        // --------------------------------------------------------------------
        // Build the resource name for this class (it is guaranteed to be on the
        // class‑path because the test itself is compiled and loaded from it).
        String existingResource = ResourceExistsPropertyDefiner.class.getName()
                .replace('.', '/') + ".class";

        // Set the resource and ask the definer for its value
        definer.setResource(existingResource);
        String existingResult = definer.getPropertyValue();

        // The property value should be the string "true"
        assertEquals("true", existingResult);

        // --------------------------------------------------------------------
        // 2) Verify that a non‑existent resource is reported as false
        // --------------------------------------------------------------------
        String missingResource = "this/resource/does/not/exist_12345.xyz";

        definer.setResource(missingResource);
        String missingResult = definer.getPropertyValue();

        // The property value should be the string "false"
        assertEquals("false", missingResult);
    }
}
