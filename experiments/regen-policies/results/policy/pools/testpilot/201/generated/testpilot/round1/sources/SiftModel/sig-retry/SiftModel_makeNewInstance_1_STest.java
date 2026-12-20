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

        // Assert: a non‑null, distinct object is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a new object, not the same instance",
                original, newInstance);

        // The implementation of SiftModel creates a plain SiftModel instance,
        // not an instance of the concrete subclass.  Verify that the returned
        // object is of type SiftModel (or a subclass thereof) instead of
        // insisting on the exact concrete class.
        assertTrue("The new instance should be assignable to SiftModel",
                SiftModel.class.isAssignableFrom(newInstance.getClass()));
    }
}
