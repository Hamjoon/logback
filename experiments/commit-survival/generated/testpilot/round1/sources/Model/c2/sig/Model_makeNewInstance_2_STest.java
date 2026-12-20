package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for {@link Model#makeNewInstance()}.
 * The method is {@code protected}, therefore we access it via reflection.
 */
public class Model_makeNewInstance_2_STest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create a concrete instance of Model.
        // Model is not abstract in the current Logback version, otherwise we could use an anonymous subclass.
        Model original = new Model();

        // Act: invoke the protected makeNewInstance() method via reflection.
        Method makeNewInstanceMethod = Model.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object result = makeNewInstanceMethod.invoke(original);

        // Assert: a new, non‑null instance of the same runtime class is returned.
        assertNotNull("makeNewInstance() should not return null", result);
        assertTrue("Result should be an instance of Model", result instanceof Model);
        Model newInstance = (Model) result;

        // The new instance must be a different object from the original.
        assertNotSame("makeNewInstance() should return a different object", original, newInstance);

        // The runtime class of the new instance must be identical to the original's class.
        assertEquals("The new instance should have the same class as the original",
                original.getClass(), newInstance.getClass());
    }
}
