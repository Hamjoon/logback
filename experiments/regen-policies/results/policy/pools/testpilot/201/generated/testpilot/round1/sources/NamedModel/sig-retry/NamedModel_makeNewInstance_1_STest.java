package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class NamedModel_makeNewInstance_1_STest {

    /**
     * Concrete subclass of {@link NamedModel} that exposes the protected
     * {@code makeNewInstance()} method for testing purposes.
     */
    private static class TestNamedModel extends NamedModel {
        // The @Override annotation caused a compilation error because the
        // superclass does not declare a method with this exact signature.
        // Removing the annotation resolves the issue while still providing a
        // concrete implementation required for instantiation.
        public String getTagName() {
            // The tag name is irrelevant for this test; any non‑null value works.
            return "test";
        }

        /**
         * Public wrapper that simply delegates to the protected method in the
         * superclass.
         */
        public NamedModel makeNew() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a concrete instance and give it a name.
        TestNamedModel original = new TestNamedModel();
        original.setName("original-name");

        // Act: invoke the protected method via the public wrapper.
        NamedModel newInstance = original.makeNew();

        // Assert: a new, distinct instance of the same concrete class is returned.
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("Returned instance must be a different object", original, newInstance);
        assertEquals("Returned instance must be of the same concrete class",
                original.getClass(), newInstance.getClass());

        // The new instance should have its name field cleared (default state).
        assertTrue("Returned instance should be a TestNamedModel",
                newInstance instanceof TestNamedModel);
        assertNull("Name of the new instance should be null (default state)",
                ((TestNamedModel) newInstance).getName());
    }
}
