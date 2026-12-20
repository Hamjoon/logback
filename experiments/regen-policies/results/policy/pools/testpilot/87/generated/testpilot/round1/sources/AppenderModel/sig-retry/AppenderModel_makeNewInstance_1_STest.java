package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderModel;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Test for {@link AppenderModel#makeNewInstance()}.
 * The method is {@code protected}, therefore we invoke it via reflection.
 * The test verifies that a non‑null, distinct instance of {@link AppenderModel}
 * is returned.  The concrete runtime type of the returned instance is
 * implementation‑specific, so we only assert that it is an {@link AppenderModel}
 * (or a subclass thereof) and not the same object as the original.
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

        // The concrete runtime class of the returned instance is not guaranteed
        // to be the same as the anonymous subclass used for 'original'.
        // Therefore we only verify that it is assignable to AppenderModel.
        assertTrue("Returned instance must be assignable to AppenderModel",
                AppenderModel.class.isAssignableFrom(newInstance.getClass()));
    }
}
