package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Method;

/**
 * Test for the protected {@code makeNewInstance()} method of {@link Model}.
 * The method is accessed via reflection because it is not public.
 */
public class Model_makeNewInstance_2_STest {

    /**
     * Verifies that {@code makeNewInstance()} creates a new, distinct instance
     * of the same concrete class as the caller.
     */
    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create a concrete subclass of Model to be able to instantiate it.
        Model original = new TestModel();

        // Act: invoke the protected makeNewInstance() via reflection.
        Method makeNewInstanceMethod = Model.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Model newInstance = (Model) makeNewInstanceMethod.invoke(original);

        // Assert: a new, non‑null instance of the same runtime type is returned.
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a different object", original, newInstance);
        assertEquals("The new instance should be of the same class as the original",
                original.getClass(), newInstance.getClass());
    }

    /**
     * Minimal concrete subclass of {@link Model} used solely for testing.
     * No additional behaviour is required.
     */
    private static class TestModel extends Model {
        // Inherit the default constructor and behaviour from Model.
    }
}
