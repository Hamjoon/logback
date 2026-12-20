package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class SerializeModelModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an instance of the class under test
        SerializeModelModel original = new SerializeModelModel();

        // Act: invoke the protected makeNewInstance() method
        SerializeModelModel newInstance = original.makeNewInstance();

        // Assert: the method should return a non‑null, distinct instance of the same type
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a new instance, not the original", original, newInstance);
        assertEquals("Returned instance should be of type SerializeModelModel",
                SerializeModelModel.class, newInstance.getClass());
    }
}
