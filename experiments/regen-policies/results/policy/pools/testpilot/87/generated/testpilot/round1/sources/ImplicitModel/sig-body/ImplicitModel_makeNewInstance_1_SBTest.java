package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class ImplicitModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Create an instance of ImplicitModel to invoke the protected method on
        ImplicitModel original = new ImplicitModel();

        // Obtain the protected makeNewInstance method via reflection
        Method makeNewInstanceMethod = ImplicitModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);

        // Invoke the method
        Object result = makeNewInstanceMethod.invoke(original);

        // Verify that a new non‑null instance is returned
        assertNotNull("makeNewInstance should not return null", result);
        // Verify the type of the returned object
        assertTrue("Returned object should be an instance of ImplicitModel",
                result instanceof ImplicitModel);
        // Verify that the returned instance is a different object from the original
        assertNotSame("Returned instance should be a new object", original, result);
    }
}
