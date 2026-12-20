package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class ShutdownHookModel_makeNewInstance_1_STest {

    /**
     * A thin subclass that exposes the protected {@code makeNewInstance()} method
     * as a public method so that it can be invoked from the test.
     */
    private static class TestableShutdownHookModel extends ShutdownHookModel {
        public ShutdownHookModel invokeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a concrete instance that can call the protected method
        TestableShutdownHookModel original = new TestableShutdownHookModel();

        // Act: invoke the protected method via the public wrapper
        ShutdownHookModel newInstance = original.invokeMakeNewInstance();

        // Assert: a new, non‑null instance of the exact same class is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a different object", original, newInstance);
        assertEquals("makeNewInstance() should return an instance of ShutdownHookModel",
                ShutdownHookModel.class, newInstance.getClass());
    }
}
