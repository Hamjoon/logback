package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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

        // Minimal implementations of the abstract methods
        @Override
        public String getComponentTagName() {
            return "testComponent";
        }

        @Override
        public String getComponentClassName() {
            return "test.Component";
        }

        // Public wrapper that delegates to the protected method under test
        public ComponentModel publicMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original instance and give it a distinct state
        TestComponentModel original = new TestComponentModel();
        original.setName("originalName");

        // Act: invoke the method under test via the public wrapper
        ComponentModel newInstance = original.publicMakeNewInstance();

        // Assert: a new, distinct instance of the same concrete class is returned
        assertNotNull("makeNewInstance should not return null", newInstance);
        assertNotSame("Returned instance should be a different object", original, newInstance);
        assertTrue("Returned instance should be of the same concrete type",
                newInstance instanceof TestComponentModel);

        // The newly created instance should have default (null) values for mutable fields
        // such as the component name, because makeNewInstance creates a fresh object.
        assertNull("Name of the new instance should be null (default state)",
                ((ComponentModel) newInstance).getName());
    }
}
