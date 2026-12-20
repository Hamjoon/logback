package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class AppenderRefModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create a concrete instance of AppenderRefModel
        AppenderRefModel original = new AppenderRefModel();

        // Act: invoke the protected makeNewInstance() via reflection
        Method makeNewInstanceMethod = AppenderRefModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object result = makeNewInstanceMethod.invoke(original);

        // Assert: result is a non‑null AppenderRefModel and a different instance
        assertNotNull("makeNewInstance() should not return null", result);
        assertTrue("Result should be an instance of AppenderRefModel",
                result instanceof AppenderRefModel);
        AppenderRefModel newInstance = (AppenderRefModel) result;
        assertNotSame("makeNewInstance() should return a new object, not the original",
                original, newInstance);
        assertEquals("Returned object's class should be exactly AppenderRefModel",
                AppenderRefModel.class, newInstance.getClass());
    }
}
