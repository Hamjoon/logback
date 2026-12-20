package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_makeNewInstance_1_STest {

    /**
     * Subclass that exposes the protected {@code makeNewInstance()} method as a public method
     * so it can be invoked from the test.
     */
    private static class TestableTimestampModel extends TimestampModel {
        public TimestampModel invokeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a concrete instance that can call the protected method
        TestableTimestampModel original = new TestableTimestampModel();

        // Act: invoke the protected method via the public wrapper
        TimestampModel newInstance = original.invokeMakeNewInstance();

        // Assert: the method should return a non‑null, distinct TimestampModel instance
        assertNotNull("makeNewInstance should not return null", newInstance);
        assertNotSame("makeNewInstance should return a new instance, not the original", original, newInstance);
        assertTrue("Returned object should be an instance of TimestampModel", newInstance instanceof TimestampModel);
    }
}
