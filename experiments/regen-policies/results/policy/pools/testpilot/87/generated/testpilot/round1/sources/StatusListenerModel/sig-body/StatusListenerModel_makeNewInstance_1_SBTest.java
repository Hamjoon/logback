package ch.qos.logback.core.model;

import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusListenerModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original instance
        StatusListenerModel original = new StatusListenerModel();

        // Act: invoke the protected makeNewInstance() method (accessible because we are in the same package)
        StatusListenerModel newInstance = original.makeNewInstance();

        // Assert: verify that a new, non‑null instance of the correct type is returned
        assertNotNull("makeNewInstance should not return null", newInstance);
        assertNotSame("makeNewInstance should return a new instance, not the original", original, newInstance);
        assertEquals("Returned instance should be of type StatusListenerModel",
                StatusListenerModel.class, newInstance.getClass());
    }
}
