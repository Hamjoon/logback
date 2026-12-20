package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderModel;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class AppenderModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create a concrete AppenderModel instance
        AppenderModel original = new AppenderModel();

        // Act: invoke the protected makeNewInstance() via reflection
        Method makeNewInstanceMethod = AppenderModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object result = makeNewInstanceMethod.invoke(original);

        // Assert: the result is a non‑null AppenderModel, a different object,
        // and of the same concrete class as the original.
        assertNotNull("makeNewInstance() should not return null", result);
        assertTrue("Result should be an instance of AppenderModel", result instanceof AppenderModel);
        AppenderModel newInstance = (AppenderModel) result;
        assertNotSame("makeNewInstance() should return a new object", original, newInstance);
        assertEquals("The new instance should be of the same class as the original",
                original.getClass(), newInstance.getClass());
    }
}
