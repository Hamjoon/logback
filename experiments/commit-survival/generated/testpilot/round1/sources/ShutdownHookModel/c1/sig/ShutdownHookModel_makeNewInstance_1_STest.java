package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Test for {@link ShutdownHookModel#makeNewInstance()}.
 * The method is {@code protected}, therefore we access it via reflection.
 */
public class ShutdownHookModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create a source instance
        ShutdownHookModel source = new ShutdownHookModel();

        // Act: invoke the protected makeNewInstance() method via reflection
        Method makeNewInstanceMethod = ShutdownHookModel.class
                .getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object result = makeNewInstanceMethod.invoke(source);

        // Assert: a new, non‑null instance of the same concrete class is returned
        assertNotNull("makeNewInstance() should not return null", result);
        assertTrue("Result should be an instance of ShutdownHookModel",
                result instanceof ShutdownHookModel);
        assertNotSame("Result should be a different object than the source",
                source, result);
        assertEquals("Result should be of the exact same class as the source",
                source.getClass(), result.getClass());
    }
}
