package ch.qos.logback.core.model;

import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusListenerModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a base instance of StatusListenerModel
        StatusListenerModel original = new StatusListenerModel();

        // Act: invoke the protected makeNewInstance() method
        StatusListenerModel newInstance = original.makeNewInstance();

        // Assert: the returned instance should be non‑null
        assertNotNull("makeNewInstance() returned null", newInstance);
        // Assert: it should be a different object than the original
        assertNotSame("makeNewInstance() returned the same instance", original, newInstance);
        // Assert: the class of the returned object should be exactly StatusListenerModel
        assertEquals("Returned instance is not of type StatusListenerModel",
                StatusListenerModel.class, newInstance.getClass());
    }
}
