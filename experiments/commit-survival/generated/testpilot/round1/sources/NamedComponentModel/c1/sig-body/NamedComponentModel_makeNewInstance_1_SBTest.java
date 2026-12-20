package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class NamedComponentModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create a concrete instance of NamedComponentModel
        NamedComponentModel original = new NamedComponentModel();

        // Act: use reflection to invoke the protected makeNewInstance() method
        Method makeNewInstanceMethod = NamedComponentModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object result = makeNewInstanceMethod.invoke(original);

        // Assert: the result should be a non‑null NamedComponentModel and a different instance
        assertNotNull("makeNewInstance() should not return null", result);
        assertTrue("Result should be an instance of NamedComponentModel",
                result instanceof NamedComponentModel);
        assertNotSame("Result should be a new instance, not the original object",
                original, result);
        assertEquals("Result class should be exactly NamedComponentModel",
                NamedComponentModel.class, result.getClass());
    }
}
