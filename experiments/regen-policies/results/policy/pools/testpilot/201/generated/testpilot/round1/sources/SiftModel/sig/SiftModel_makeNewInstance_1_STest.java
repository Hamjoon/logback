package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class SiftModel_makeNewInstance_1_STest {

    /**
     * A concrete subclass of {@link SiftModel} that simply exposes the protected
     * {@code makeNewInstance()} method for testing purposes.
     */
    private static class TestSiftModel extends SiftModel {
        SiftModel exposeMakeNewInstance() {
            return makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a concrete instance of the test subclass
        TestSiftModel original = new TestSiftModel();

        // Act: invoke the protected method via the public wrapper
        SiftModel newInstance = original.exposeMakeNewInstance();

        // Assert: a non‑null, distinct object of the same concrete type is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a new object, not the same instance",
                original, newInstance);
        assertEquals("The new instance should be of the same concrete class as the original",
                TestSiftModel.class, newInstance.getClass());
    }
}
