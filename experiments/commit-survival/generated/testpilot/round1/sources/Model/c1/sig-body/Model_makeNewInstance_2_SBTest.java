package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class Model_makeNewInstance_2_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original Model instance
        Model original = new Model();

        // Act: invoke the protected makeNewInstance() method
        Model firstInstance = original.makeNewInstance();
        Model secondInstance = original.makeNewInstance();

        // Assert: the method should return a non‑null, distinct Model each time
        assertNotNull("makeNewInstance() should not return null", firstInstance);
        assertNotNull("makeNewInstance() should not return null on second call", secondInstance);
        assertNotSame("First instance should be a different object from the original", original, firstInstance);
        assertNotSame("Second instance should be a different object from the original", original, secondInstance);
        assertNotSame("Two successive calls should produce distinct objects", firstInstance, secondInstance);
        assertTrue("Returned object should be an instance of Model", firstInstance instanceof Model);
        assertTrue("Returned object should be an instance of Model", secondInstance instanceof Model);
    }
}
