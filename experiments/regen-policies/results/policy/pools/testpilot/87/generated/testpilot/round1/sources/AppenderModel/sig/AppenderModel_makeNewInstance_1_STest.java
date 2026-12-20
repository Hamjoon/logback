package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderModel;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Test for {@link AppenderModel#makeNewInstance()}.
 * The method is {@code protected}, therefore we invoke it via reflection.
 * The test verifies that a non‑null, distinct instance of the same concrete
 * runtime type is returned.
 */
public class AppenderModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Create a concrete instance of the (possibly abstract) AppenderModel.
        // An anonymous subclass is sufficient for the purpose of the test.
        AppenderModel original = new AppenderModel() {};

        // Access the protected makeNewInstance() method via reflection.
        Method makeNewInstanceMethod = AppenderModel.class
                .getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);

        // Invoke the method on the original instance.
        Object newInstance = makeNewInstanceMethod.invoke(original);

        // Basic contract checks.
        assertNotNull("makeNewInstance() must not return null", newInstance);
        assertTrue("Returned object must be an AppenderModel",
                newInstance instanceof AppenderModel);
        assertNotSame("Returned instance must be a different object",
                original, newInstance);
        assertEquals("Returned instance must have the same runtime class",
                original.getClass(), newInstance.getClass());
    }
}
