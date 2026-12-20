package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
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

        // Additional sanity check: the new instance should have no parent (default state)
        IfModel newIfModel = (IfModel) result;
        assertNull("New instance should have a null parent by default", newIfModel.getParent());
    }
}
