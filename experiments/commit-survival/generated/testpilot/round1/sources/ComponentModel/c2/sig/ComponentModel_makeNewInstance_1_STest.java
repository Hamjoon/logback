package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class ComponentModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Create an original instance
        ComponentModel original = new ComponentModel();

        // Invoke the protected method (accessible because the test is in the same package)
        ComponentModel newInstance = original.makeNewInstance();

        // Verify that a new, non‑null instance is returned
        assertNotNull("makeNewInstance should not return null", newInstance);

        // Verify that the returned instance is a different object from the original
        assertNotSame("makeNewInstance should return a new instance", original, newInstance);

        // Verify that the returned instance is of the expected type
        assertEquals("Returned instance should be of type ComponentModel",
                ComponentModel.class, newInstance.getClass());
    }
}
