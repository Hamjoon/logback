package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link ShutdownHookModel#makeNewInstance()}.
 */
public class ShutdownHookModel_makeNewInstance_1_STest {

    /**
     * Subclass that exposes the protected {@code makeNewInstance()} method as a public one.
     */
    private static class TestableShutdownHookModel extends ShutdownHookModel {
        public ShutdownHookModel callMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an instance of the testable subclass
        TestableShutdownHookModel original = new TestableShutdownHookModel();

        // Act: invoke the protected method via the public wrapper
        ShutdownHookModel newInstance = original.callMakeNewInstance();

        // Assert: the method should return a non‑null, distinct instance of the same class
        assertNotNull("makeNewInstance should not return null", newInstance);
        assertNotSame("makeNewInstance should return a new instance", original, newInstance);
        assertEquals("New instance should be of the same class as the original",
                original.getClass(), newInstance.getClass());
    }
}
