package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a source AppenderModel instance
        AppenderModel source = new AppenderModel();

        // Act: invoke the protected makeNewInstance() method (accessible because we are in the same package)
        AppenderModel newInstance = source.makeNewInstance();

        // Assert: the returned instance should be non‑null, of the correct type, and a different object than the source
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertTrue("Returned object should be an instance of AppenderModel", newInstance instanceof AppenderModel);
        assertNotSame("makeNewInstance() should return a new instance, not the original", source, newInstance);
    }
}
