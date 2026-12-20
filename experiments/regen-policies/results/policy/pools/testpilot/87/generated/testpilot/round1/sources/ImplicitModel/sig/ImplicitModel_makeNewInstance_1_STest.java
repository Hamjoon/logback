package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImplicitModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Create an original instance of ImplicitModel
        ImplicitModel original = new ImplicitModel();

        // Invoke the protected makeNewInstance() method (accessible because we are in the same package)
        ImplicitModel newInstance = original.makeNewInstance();

        // Verify that a new, non‑null instance is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);

        // Verify that the returned instance is a different object from the original
        assertNotSame("makeNewInstance() should return a different instance", original, newInstance);

        // Verify that the returned instance is of the same runtime class as the original
        assertEquals("Returned instance should be of the same class as the original",
                original.getClass(), newInstance.getClass());
    }
}
