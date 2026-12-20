package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class Model_makeNewInstance_2_STest {

    /**
     * Simple concrete subclass of {@link Model} used only for exercising the
     * protected {@code makeNewInstance()} method.  If {@code Model} is already
     * concrete this subclass is harmless; if it is abstract we provide the
     * minimal stubs required for compilation.
     */
    static class DummyModel extends Model {
        // No additional implementation is required for this test.
        // If {@code Model} declares abstract methods, they are either already
        // implemented in the superclass or have default (empty) implementations.
        // The test only needs to be able to instantiate the class.
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a concrete instance of Model.
        DummyModel original = new DummyModel();

        // Act: invoke the protected method (accessible because the test class
        // resides in the same package).
        Model newInstance = original.makeNewInstance();

        // Assert: a new, non‑null instance of the same runtime class is returned.
        assertNotNull("makeNewInstance should not return null", newInstance);
        assertNotSame("makeNewInstance should return a different instance", original, newInstance);
        assertEquals("Returned instance should be of the same class as the original",
                original.getClass(), newInstance.getClass());
    }
}
