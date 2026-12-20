package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original instance of SiftModel
        SiftModel original = new SiftModel();

        // Act: invoke the protected makeNewInstance() method
        SiftModel newInstance = original.makeNewInstance();

        // Assert: the returned instance should be non‑null, a different object,
        // and of the same type as the original.
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a new object", original, newInstance);
        assertTrue("Returned object should be an instance of SiftModel",
                newInstance instanceof SiftModel);
    }
}
