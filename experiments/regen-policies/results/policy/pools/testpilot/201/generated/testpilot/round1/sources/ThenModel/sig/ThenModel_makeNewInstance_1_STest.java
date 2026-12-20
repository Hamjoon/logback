package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class ThenModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create a ThenModel instance (the object on which we will invoke the protected method)
        ThenModel original = new ThenModel();

        // Act: use reflection to call the protected makeNewInstance() method
        Method makeNewInstanceMethod = ThenModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object result = makeNewInstanceMethod.invoke(original);

        // Assert: the result should be a non‑null, distinct ThenModel instance
        assertNotNull("makeNewInstance() returned null", result);
        assertTrue("Result is not an instance of ThenModel", result instanceof ThenModel);
        ThenModel newInstance = (ThenModel) result;
        assertNotSame("makeNewInstance() returned the same instance", original, newInstance);
        assertEquals("Returned instance should be of the exact ThenModel class",
                ThenModel.class, newInstance.getClass());
    }
}
