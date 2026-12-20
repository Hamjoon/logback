package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original TimestampModel instance
        TimestampModel original = new TimestampModel();

        // Act: invoke the protected makeNewInstance() method
        TimestampModel newInstance = original.makeNewInstance();

        // Assert: a new, non‑null instance of the same type is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a different object", original, newInstance);
        assertTrue("Returned object should be an instance of TimestampModel",
                newInstance instanceof TimestampModel);
    }
}
