package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class NamedModel_makeNewInstance_1_STest {

    // Simple concrete subclass that exposes the protected makeNewInstance() method
    private static class TestModel extends NamedModel {
        // expose the protected method for testing
        public NamedModel callMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an instance and give it a name
        TestModel original = new TestModel();
        original.setName("original");

        // Act: invoke the protected makeNewInstance() via the public wrapper
        NamedModel newInstance = original.callMakeNewInstance();

        // Assert: a new, non‑null instance of the same concrete type is created
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a different object", original, newInstance);
        assertEquals("Returned instance should be of the same concrete type as the original",
                     original.getClass(), newInstance.getClass());

        // The newly created instance should have its name field reset to the default (null)
        assertNull("New instance should have a null name", ((TestModel) newInstance).getName());
    }
}
