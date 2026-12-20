package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link ComponentModel#makeNewInstance()}.
 */
public class ComponentModel_makeNewInstance_1_STest {

    /**
     * A minimal concrete subclass of {@link ComponentModel} that exposes the
     * protected {@code makeNewInstance()} method for testing.
     */
    private static class TestComponentModel extends ComponentModel {
        // Required no‑arg constructor
        public TestComponentModel() {
            super();
        }

        // Public wrapper that delegates to the protected method under test
        public ComponentModel publicMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original instance
        TestComponentModel original = new TestComponentModel();

        // Act: invoke the method under test via the public wrapper
        ComponentModel newInstance = original.publicMakeNewInstance();

        // Assert: a new, distinct instance of the same concrete class is returned
        assertNotNull("makeNewInstance should not return null", newInstance);
        assertNotSame("Returned instance should be a different object", original, newInstance);
        assertTrue("Returned instance should be of the same concrete type",
                newInstance instanceof TestComponentModel);
    }
}
