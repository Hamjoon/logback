package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_getPropertyValue_3_SBDTest {

    @Test
    public void testGetPropertyValue() {
        // ------------------------------------------------------------
        // 1) When a valid class‑path resource is supplied the method must
        //    return the string "true".
        // ------------------------------------------------------------
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        // The ResourceExistsPropertyDefiner class itself is guaranteed to be
        // on the class‑path, so we use its fully‑qualified resource name.
        definer.setResource("ch/qos/logback/core/property/ResourceExistsPropertyDefiner.class");
        String result = definer.getPropertyValue();
        assertEquals("true", result);

        // ------------------------------------------------------------
        // 2) When the resource property is missing or empty the method must
        //    return null (and log an error internally).  We test the null
        //    return value here.
        // ------------------------------------------------------------
        definer.setResource("");
        assertNull(definer.getPropertyValue());

        // Also verify that a null value behaves the same way.
        definer.setResource(null);
        assertNull(definer.getPropertyValue());
    }
}
