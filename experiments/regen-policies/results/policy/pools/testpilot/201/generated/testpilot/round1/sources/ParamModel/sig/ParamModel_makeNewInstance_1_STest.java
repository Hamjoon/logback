package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Test for the protected {@code makeNewInstance()} method of {@link ParamModel}.
 * The method is accessed via reflection because it is protected.
 */
public class ParamModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Create a concrete instance of ParamModel (it is not abstract in the library)
        ParamModel original = new ParamModel();

        // Obtain the protected method via reflection
        Method makeNewInstanceMethod = ParamModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);

        // Invoke the method on the original instance
        Object result = makeNewInstanceMethod.invoke(original);

        // Verify that a non‑null object is returned
        assertNotNull("makeNewInstance() should not return null", result);

        // Verify that the returned object is an instance of ParamModel
        assertTrue("Returned object should be a ParamModel", result instanceof ParamModel);

        // Verify that the returned object is a *new* instance (different reference)
        assertNotSame("Returned instance should be a different object", original, result);

        // Verify that the concrete class of the returned instance matches the original's class
        assertEquals("Returned instance should have the same concrete class",
                original.getClass(), result.getClass());
    }
}
