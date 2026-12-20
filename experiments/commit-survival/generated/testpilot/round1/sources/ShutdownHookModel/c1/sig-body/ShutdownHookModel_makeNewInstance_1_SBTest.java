package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ShutdownHookModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Create a concrete instance of ShutdownHookModel (the class is not abstract)
        ShutdownHookModel original = new ShutdownHookModel();

        // Invoke the protected method; it is accessible because this test class is in the same package
        ShutdownHookModel newInstance = original.makeNewInstance();

        // Verify that a new, non‑null instance is returned
        assertNotNull("makeNewInstance should not return null", newInstance);

        // Verify that the returned instance is a different object from the original
        assertNotSame("makeNewInstance should return a new instance", original, newInstance);

        // Verify that the returned instance is of the expected type
        assertEquals("Returned instance should be of type ShutdownHookModel",
                ShutdownHookModel.class, newInstance.getClass());
    }
}
