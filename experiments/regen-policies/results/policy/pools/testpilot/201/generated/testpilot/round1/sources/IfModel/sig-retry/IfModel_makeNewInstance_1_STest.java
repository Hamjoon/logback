package ch.qos.logback.core.model.conditional;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for the protected {@code makeNewInstance()} method of {@link IfModel}.
 * The method should create a fresh {@link IfModel} instance that is of the same
 * runtime type as the caller but is a distinct object.
 */
public class IfModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create a concrete IfModel instance.
        IfModel original = new IfModel();

        // Act: invoke the protected makeNewInstance() via reflection.
        Method makeNewInstanceMethod = IfModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object result = makeNewInstanceMethod.invoke(original);

        // Assert: result is non‑null, of the same type, and a different instance.
        assertNotNull("makeNewInstance() should not return null", result);
        assertTrue("Result should be an instance of IfModel", result instanceof IfModel);
        assertSame("Result should be the same runtime class as the original",
                original.getClass(), result.getClass());
        assertNotSame("Result should be a new object, not the original", original, result);
    }
}
