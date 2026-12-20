package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImportModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Create an original ImportModel instance
        ImportModel original = new ImportModel();

        // Invoke the protected makeNewInstance() method (accessible because we are in the same package)
        ImportModel newInstance = original.makeNewInstance();

        // Verify that a non‑null instance is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);

        // Verify that the returned instance is a different object from the original
        assertNotSame("makeNewInstance() should return a new object", original, newInstance);

        // Verify that the returned instance is of the expected type
        assertTrue("Returned object should be an ImportModel", newInstance instanceof ImportModel);

        // Additional sanity check: calling makeNewInstance() on the new instance should also produce a fresh object
        ImportModel anotherInstance = newInstance.makeNewInstance();
        assertNotNull("Second makeNewInstance() should not return null", anotherInstance);
        assertNotSame("Second makeNewInstance() should return a new object", newInstance, anotherInstance);
        assertNotSame("Second makeNewInstance() should not return the original object", original, anotherInstance);
    }
}
