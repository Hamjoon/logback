package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a concrete instance of AppenderRefModel
        AppenderRefModel original = new AppenderRefModel();

        // Act: invoke the protected makeNewInstance() method
        AppenderRefModel copy = original.makeNewInstance();

        // Assert: a new, non‑null instance of the same type is returned
        assertNotNull("makeNewInstance() should not return null", copy);
        assertNotSame("makeNewInstance() should return a different object", original, copy);
        assertTrue("Returned object should be an instance of AppenderRefModel",
                copy instanceof AppenderRefModel);
    }
}
