package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefineModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Create an original instance of DefineModel
        DefineModel original = new DefineModel();

        // Invoke the protected makeNewInstance() method (accessible because the test is in the same package)
        DefineModel newInstance = original.makeNewInstance();

        // Verify that a non‑null instance is returned
        assertNotNull("makeNewInstance should not return null", newInstance);

        // Verify that the returned instance is a different object from the original
        assertNotSame("makeNewInstance should return a different instance", original, newInstance);

        // Verify that the returned instance is of the expected type
        assertEquals("Returned instance should be of type DefineModel",
                DefineModel.class, newInstance.getClass());
    }
}
