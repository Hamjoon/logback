package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class Model_makeNewInstance_2_SBTest {

    /**
     * Subclass that exposes the protected {@code makeNewInstance()} method as public.
     */
    private static class TestableModel extends Model {
        public Model callMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a model instance
        TestableModel original = new TestableModel();

        // Act: invoke the protected method via the public wrapper
        Model newInstance = original.callMakeNewInstance();

        // Assert: a new, non‑null instance of the same concrete type is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a different object", original, newInstance);
        assertEquals("Returned object should be of type Model", Model.class, newInstance.getClass());
    }
}
