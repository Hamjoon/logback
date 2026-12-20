package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for the protected {@code makeNewInstance()} method of {@link SiftModel}.
 * The method is accessed via a concrete subclass that exposes it publicly.
 */
public class SiftModel_makeNewInstance_1_STest {

    /**
     * Simple concrete subclass that makes the protected {@code makeNewInstance()}
     * method accessible for testing.
     */
    private static class TestSiftModel extends SiftModel {
        public SiftModel callMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an instance of the concrete test subclass
        TestSiftModel original = new TestSiftModel();

        // Act: invoke the protected method via the public wrapper
        SiftModel newInstance = original.callMakeNewInstance();

        // Assert: the returned object should be a non‑null, distinct instance of SiftModel
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertThat("Returned object should be an instance of SiftModel", newInstance,
                Matchers.instanceOf(SiftModel.class));
        assertNotSame("Returned instance should be a different object", original, newInstance);
        // The implementation returns a plain SiftModel, not the concrete subclass.
        assertEquals("Returned instance should be of class SiftModel",
                SiftModel.class, newInstance.getClass());
    }
}
