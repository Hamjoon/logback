package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class InsertFromJNDIModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original instance
        InsertFromJNDIModel original = new InsertFromJNDIModel();

        // Act: invoke the protected makeNewInstance() method
        InsertFromJNDIModel newInstance = original.makeNewInstance();

        // Assert: the returned object is a new, non‑null instance of the same class
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a different instance", original, newInstance);
        assertEquals("Returned instance should be of type InsertFromJNDIModel",
                InsertFromJNDIModel.class, newInstance.getClass());
    }
}
