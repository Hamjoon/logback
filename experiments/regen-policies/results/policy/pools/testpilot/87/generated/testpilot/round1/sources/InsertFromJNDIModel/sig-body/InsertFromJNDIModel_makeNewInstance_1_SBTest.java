package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class InsertFromJNDIModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create a regular instance of the class under test
        InsertFromJNDIModel original = new InsertFromJNDIModel();

        // Act: invoke the protected makeNewInstance() via reflection
        Method makeNewInstanceMethod = InsertFromJNDIModel.class
                .getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object result = makeNewInstanceMethod.invoke(original);

        // Assert: a new, non‑null instance of the same concrete type is returned
        assertNotNull("makeNewInstance() should not return null", result);
        assertTrue("Result should be an instance of InsertFromJNDIModel",
                result instanceof InsertFromJNDIModel);
        assertNotSame("Result should be a different object than the original",
                original, result);
        assertEquals("Result's runtime class should be exactly InsertFromJNDIModel",
                InsertFromJNDIModel.class, result.getClass());
    }
}
