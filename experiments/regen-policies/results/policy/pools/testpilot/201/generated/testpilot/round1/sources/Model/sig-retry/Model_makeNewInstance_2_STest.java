package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Test for the protected {@code makeNewInstance()} method of {@link Model}.
 * The method is accessed via reflection because it is not public.
 */
public class Model_makeNewInstance_2_STest {

    /**
     * Verifies that {@code makeNewInstance()} creates a new, distinct instance.
     * The current implementation returns a plain {@link Model} instance, not the
     * concrete subclass that invoked the method, so the test checks for that
     * behaviour.
     */
    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create a concrete subclass of Model to be able to instantiate it.
        Model original = new TestModel();

        // Act: invoke the protected makeNewInstance() via reflection.
        Method makeNewInstanceMethod = Model.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Model newInstance = (Model) makeNewInstanceMethod.invoke(original);

        // Assert: a new, non‑null instance is returned and it is a different object.
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a different object", original, newInstance);
        // The implementation returns a plain Model instance.
        assertEquals("The new instance should be of type Model",
                Model.class, newInstance.getClass());
    }

    /**
     * Minimal concrete subclass of {@link Model} used solely for testing.
     * No additional behaviour is required.
     */
    private static class TestModel extends Model {
        // Inherit the default constructor and behaviour from Model.
    }
}
