package ch.qos.logback.core.model.conditional;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code makeNewInstance()} method of {@link IfModel}.
 * The method is accessed via reflection because it is not public.
 */
public class IfModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create a concrete IfModel instance
        IfModel original = new IfModel();

        // Act: invoke the protected makeNewInstance() via reflection
        Method makeNewInstanceMethod = IfModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object result = makeNewInstanceMethod.invoke(original);

        // Assert: result is a non‑null IfModel and a different object from the original
        assertNotNull("makeNewInstance() should not return null", result);
        assertTrue("Result should be an instance of IfModel", result instanceof IfModel);
        assertNotSame("Result should be a new instance, not the original", original, result);

        // No further state checks are performed because IfModel does not expose a
        // public accessor for its parent; the primary contract of makeNewInstance()
        // is to return a fresh, correctly‑typed instance.
    }
}
