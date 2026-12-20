package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Model#makeNewInstance()}.
 * The method is {@code protected}, therefore a concrete subclass is used to expose it.
 */
public class Model_makeNewInstance_2_STest {

    /**
     * Simple concrete subclass that makes the protected {@code makeNewInstance}
     * method publicly accessible for testing.
     */
    private static class TestModel extends Model {
        /** Expose the protected method. */
        public Model publicMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a concrete instance of the test subclass
        TestModel original = new TestModel();

        // Act: invoke the protected method via the public wrapper
        Model newInstance = original.publicMakeNewInstance();

        // Assert: a new, non‑null instance is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);

        // Assert: the new instance is a different object from the original
        assertNotSame("makeNewInstance() should return a distinct object", original, newInstance);

        // Assert: the new instance is of the same runtime class as the original
        assertEquals("The new instance should be of the same class as the original",
                original.getClass(), newInstance.getClass());

        // Optional sanity check using Hamcrest (demonstrates the imported matcher)
        assertThat(newInstance, Matchers.instanceOf(Model.class));
    }
}
