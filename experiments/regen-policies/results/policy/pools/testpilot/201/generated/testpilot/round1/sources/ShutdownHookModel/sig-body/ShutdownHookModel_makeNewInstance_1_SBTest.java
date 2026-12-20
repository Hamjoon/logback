package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Test class for {@link ShutdownHookModel#makeNewInstance()}.
 * The method is protected, therefore we access it via reflection.
 */
public class ShutdownHookModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Create a concrete instance of the abstract (or concrete) model.
        ShutdownHookModel original = new ShutdownHookModel() {
            // no additional behaviour
        };

        // Obtain the protected method via reflection.
        Method makeNewInstanceMethod = ShutdownHookModel.class
                .getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);

        // Invoke the method.
        Object result = makeNewInstanceMethod.invoke(original);

        // Verify that a new, non‑null instance is returned.
        assertNotNull("makeNewInstance() should not return null", result);

        // Verify the returned object is a ShutdownHookModel.
        assertTrue("Result should be an instance of ShutdownHookModel",
                result instanceof ShutdownHookModel);

        // Verify the returned object is a different instance from the caller.
        assertNotSame("Returned instance must be a new object", original, result);

        // Verify the concrete class of the returned object is exactly ShutdownHookModel.
        assertEquals("Returned instance should be of type ShutdownHookModel",
                ShutdownHookModel.class, result.getClass());
    }
}
