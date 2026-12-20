package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImplicitModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Create an anonymous concrete subclass of ImplicitModel because the class itself may be abstract.
        ImplicitModel original = new ImplicitModel() {};

        // Invoke the protected method (accessible because the test resides in the same package).
        ImplicitModel newInstance = original.makeNewInstance();

        // Verify that a new, non‑null instance is returned.
        assertNotNull("makeNewInstance() should not return null", newInstance);

        // Verify that the returned instance is a different object.
        assertNotSame("makeNewInstance() should return a different instance", original, newInstance);

        // Verify that the new instance is of the exact same runtime class as the original.
        assertEquals("The new instance should be of the same class as the original",
                original.getClass(), newInstance.getClass());
    }
}
