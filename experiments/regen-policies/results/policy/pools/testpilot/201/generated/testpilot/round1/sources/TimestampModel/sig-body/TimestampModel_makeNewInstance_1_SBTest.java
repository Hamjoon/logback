package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class TimestampModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create an original instance
        TimestampModel original = new TimestampModel();

        // Act: invoke the protected makeNewInstance() via reflection
        Method makeNewInstanceMethod = TimestampModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object result = makeNewInstanceMethod.invoke(original);

        // Assert: result should be a non‑null TimestampModel and a different instance
        assertNotNull("makeNewInstance() should not return null", result);
        assertTrue("Result should be an instance of TimestampModel", result instanceof TimestampModel);
        TimestampModel newInstance = (TimestampModel) result;
        assertNotSame("makeNewInstance() should return a new instance, not the original", original, newInstance);
    }
}
