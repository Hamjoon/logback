package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a SiftModel instance
        SiftModel original = new SiftModel();

        // Act: invoke the protected makeNewInstance() method (accessible because we are in the same package)
        SiftModel firstInstance = original.makeNewInstance();
        SiftModel secondInstance = original.makeNewInstance();

        // Assert: a new, non‑null instance is returned each time and it is a distinct object
        assertNotNull("makeNewInstance() should not return null", firstInstance);
        assertNotNull("makeNewInstance() should not return null on subsequent call", secondInstance);
        assertNotSame("Each call should return a different object", original, firstInstance);
        assertNotSame("Subsequent calls should return different objects", firstInstance, secondInstance);
        assertTrue("Returned object should be an instance of SiftModel", firstInstance instanceof SiftModel);
    }
}
