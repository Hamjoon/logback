package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class ShutdownHookModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a base instance of ShutdownHookModel
        ShutdownHookModel base = new ShutdownHookModel();

        // Act: invoke the protected makeNewInstance() method
        ShutdownHookModel firstInstance = base.makeNewInstance();
        ShutdownHookModel secondInstance = base.makeNewInstance();

        // Assert: the returned objects are not null
        assertNotNull("makeNewInstance() should not return null", firstInstance);
        assertNotNull("makeNewInstance() should not return null on subsequent calls", secondInstance);

        // Assert: each call returns a distinct object (different references)
        assertNotSame("Each call to makeNewInstance() should produce a new instance", firstInstance, secondInstance);

        // Assert: the type of the created objects is exactly ShutdownHookModel
        assertEquals("The created instance should be of type ShutdownHookModel",
                ShutdownHookModel.class, firstInstance.getClass());
        assertEquals("The created instance should be of type ShutdownHookModel",
                ShutdownHookModel.class, secondInstance.getClass());
    }
}
