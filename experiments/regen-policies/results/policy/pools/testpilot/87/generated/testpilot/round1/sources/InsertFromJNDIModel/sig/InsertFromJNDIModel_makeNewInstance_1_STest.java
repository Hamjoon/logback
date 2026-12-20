package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Test for {@link InsertFromJNDIModel#makeNewInstance()}.
 * The method is {@code protected}, therefore we invoke it via reflection.
 */
public class InsertFromJNDIModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Create a plain instance of the class under test.
        InsertFromJNDIModel original = new InsertFromJNDIModel();

        // Obtain the protected method via reflection.
        Method makeNewInstanceMethod = InsertFromJNDIModel.class
                .getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);

        // Invoke the method.
        Object result = makeNewInstanceMethod.invoke(original);

        // Verify that a new, non‑null instance of the same type is returned.
        assertNotNull("makeNewInstance() should not return null", result);
        assertTrue("Result should be an instance of InsertFromJNDIModel",
                result instanceof InsertFromJNDIModel);

        // The new instance must be a different object from the original.
        assertNotSame("makeNewInstance() should return a distinct object",
                original, result);
    }
}
