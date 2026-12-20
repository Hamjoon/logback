package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImportModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original ImportModel instance
        ImportModel original = new ImportModel();

        // Act: invoke the protected makeNewInstance() method
        ImportModel newInstance = original.makeNewInstance();

        // Assert: the method should return a non‑null, distinct ImportModel object
        assertNotNull("makeNewInstance should not return null", newInstance);
        assertNotSame("makeNewInstance should return a different instance", original, newInstance);
        assertEquals("Returned instance should be of type ImportModel",
                     ImportModel.class, newInstance.getClass());

        // If ImportModel overrides equals, the new instance should not be considered equal to the original
        assertFalse("New instance should not be equal to the original", original.equals(newInstance));
    }
}
