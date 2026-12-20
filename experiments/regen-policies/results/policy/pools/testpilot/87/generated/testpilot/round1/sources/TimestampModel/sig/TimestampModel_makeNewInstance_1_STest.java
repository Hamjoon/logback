package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the protected {@code makeNewInstance()} method of {@link TimestampModel}.
 * The method is accessed via a concrete subclass that exposes it as a public
 * method. The test verifies that a new, distinct {@link TimestampModel} instance
 * is created.
 */
public class TimestampModel_makeNewInstance_1_STest {

    /**
     * Simple concrete subclass that makes the protected {@code makeNewInstance()}
     * method visible for testing.
     */
    private static class TestableTimestampModel extends TimestampModel {
        public TimestampModel callMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a concrete instance of the subclass
        TestableTimestampModel original = new TestableTimestampModel();

        // Act: invoke the protected method via the public wrapper
        TimestampModel newInstance = original.callMakeNewInstance();

        // Assert: the returned object is non‑null
        assertNotNull("makeNewInstance() should not return null", newInstance);

        // Assert: the returned object is a TimestampModel
        assertThat(newInstance, Matchers.instanceOf(TimestampModel.class));

        // Assert: the new instance is a different object from the original
        assertNotSame("makeNewInstance() should return a new instance", original, newInstance);
    }
}
