package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original AppenderModel instance
        AppenderModel original = new AppenderModel();

        // Act: invoke the protected makeNewInstance() method
        AppenderModel newInstance = original.makeNewInstance();

        // Assert: a new, non‑null instance of the same type is returned and it is not the same object
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a different instance", original, newInstance);
        assertEquals("Returned instance should be of type AppenderModel",
                AppenderModel.class, newInstance.getClass());
    }
}
