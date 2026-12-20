package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class NamedModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create a concrete instance of NamedModel (it may be abstract in real code,
        // but for the purpose of this test we assume it can be instantiated directly).
        NamedModel original = new NamedModel();

        // Act: use reflection to invoke the protected makeNewInstance() method.
        Method makeNewInstanceMethod = NamedModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object result = makeNewInstanceMethod.invoke(original);

        // Assert: the result should be a non‑null NamedModel and a different instance.
        assertNotNull("makeNewInstance() should not return null", result);
        assertTrue("Result should be an instance of NamedModel", result instanceof NamedModel);
        NamedModel newInstance = (NamedModel) result;
        assertNotSame("makeNewInstance() should return a new instance, not the original", original, newInstance);
        assertEquals("The class of the new instance should be exactly NamedModel",
                NamedModel.class, newInstance.getClass());
    }
}
