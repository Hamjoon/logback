package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class SerializeModelModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original instance
        SerializeModelModel original = new SerializeModelModel();

        // Act: invoke the protected makeNewInstance() method
        SerializeModelModel newInstance = original.makeNewInstance();

        // Assert: verify the contract of makeNewInstance()
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a new object, not the original", original, newInstance);
        assertEquals("Returned instance should be of type SerializeModelModel",
                SerializeModelModel.class, newInstance.getClass());
    }
}
