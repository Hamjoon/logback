package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link NamedModel#makeNewInstance()}.
 */
public class NamedModel_makeNewInstance_1_STest {

    /**
     * Simple concrete subclass of {@link NamedModel} that exposes the protected
     * {@code makeNewInstance()} method via a public wrapper.
     */
    private static class TestModel extends NamedModel {
        // No‑arg constructor required for reflection in NamedModel.makeNewInstance()
        public TestModel() {
            super();
        }

        /** Exposes the protected method for testing. */
        public NamedModel createNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a concrete instance and give it a name
        TestModel original = new TestModel();
        original.setName("original-name");

        // Act: invoke the protected makeNewInstance() via the public wrapper
        NamedModel newInstance = original.createNewInstance();

        // Assert: a new, distinct instance of the same concrete class is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("Returned instance must be a different object", original, newInstance);
        assertTrue("Returned instance must be of type TestModel", newInstance instanceof TestModel);

        // The newly created instance should have its name field cleared (default state)
        assertNull("New instance should have a null name", ((TestModel) newInstance).getName());
    }
}
