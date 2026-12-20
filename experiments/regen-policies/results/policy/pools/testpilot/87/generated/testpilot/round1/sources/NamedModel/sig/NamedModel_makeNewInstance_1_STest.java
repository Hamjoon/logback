package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class NamedModel_makeNewInstance_1_STest {

    /**
     * A concrete subclass that exposes the protected {@code makeNewInstance()}
     * method for testing.
     */
    public static class TestModel extends NamedModel {
        public NamedModel callMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a concrete instance and give it a name
        TestModel original = new TestModel();
        original.setName("original-name");

        // Act: invoke the protected method via the public wrapper
        NamedModel newInstance = original.callMakeNewInstance();

        // Assert: a new, distinct object of the same concrete type is returned
        assertNotSame("makeNewInstance should return a different object", original, newInstance);
        assertTrue("Returned instance should be of the concrete subclass type",
                newInstance instanceof TestModel);

        // The newly created instance must not inherit the name of the original
        // (the default contract of makeNewInstance is to create a fresh instance).
        assertNull("The new instance should have a null name",
                ((TestModel) newInstance).getName());
    }
}
