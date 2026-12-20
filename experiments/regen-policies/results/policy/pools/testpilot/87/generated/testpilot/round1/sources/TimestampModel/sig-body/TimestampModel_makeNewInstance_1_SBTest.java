package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an instance of TimestampModel
        TimestampModel original = new TimestampModel();

        // Act: invoke the protected makeNewInstance() via reflection
        Object newInstance;
        try {
            java.lang.reflect.Method method = TimestampModel.class.getDeclaredMethod("makeNewInstance");
            method.setAccessible(true);
            newInstance = method.invoke(original);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
            return; // unreachable, but keeps compiler happy
        }

        // Assert: the returned object is a non‑null, distinct TimestampModel instance
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertTrue("Returned object should be an instance of TimestampModel",
                newInstance instanceof TimestampModel);
        assertNotSame("Returned instance should be a new object, not the original",
                original, newInstance);
    }
}
