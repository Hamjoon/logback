package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ShutdownHookModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an instance of the class under test.
        ShutdownHookModel original = new ShutdownHookModel();

        // Act: invoke the protected makeNewInstance() method.
        // The test class is in the same package, so protected access is allowed.
        ShutdownHookModel created = original.makeNewInstance();

        // Assert: a non‑null, distinct instance of the correct type is returned.
        assertNotNull("makeNewInstance() should not return null", created);
        assertNotSame("makeNewInstance() should return a new instance, not the original", original, created);
        assertEquals("Returned instance should be of type ShutdownHookModel",
                ShutdownHookModel.class, created.getClass());
    }
}
