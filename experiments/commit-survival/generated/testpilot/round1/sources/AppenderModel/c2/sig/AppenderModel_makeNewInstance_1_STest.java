package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderModel;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Tests the protected {@code makeNewInstance()} method of {@link AppenderModel}.
 * The method is accessed via reflection because it is not public.
 */
public class AppenderModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Create a regular instance of AppenderModel.
        AppenderModel original = new AppenderModel();

        // Obtain the protected method via reflection and make it accessible.
        Method makeNewInstanceMethod = AppenderModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);

        // Invoke the method.
        Object result = makeNewInstanceMethod.invoke(original);

        // Verify the contract of makeNewInstance().
        assertNotNull("makeNewInstance should not return null", result);
        assertTrue("Result should be an instance of AppenderModel", result instanceof AppenderModel);
        assertNotSame("Result should be a different instance from the original", original, result);
        assertEquals("Result should be of the same concrete class as the original",
                original.getClass(), result.getClass());
    }
}
