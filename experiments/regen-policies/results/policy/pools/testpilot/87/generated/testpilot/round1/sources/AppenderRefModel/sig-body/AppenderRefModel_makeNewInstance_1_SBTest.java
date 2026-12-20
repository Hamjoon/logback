package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_makeNewInstance_1_SBTest {

    /**
     * Subclass that exposes the protected {@code makeNewInstance()} method.
     */
    private static class TestableAppenderRefModel extends AppenderRefModel {
        public AppenderRefModel invokeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a concrete instance that can call the protected method
        TestableAppenderRefModel original = new TestableAppenderRefModel();

        // Act: invoke the protected method via the public wrapper
        AppenderRefModel newInstance = original.invokeMakeNewInstance();

        // Assert: a new, non‑null instance of the correct type is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertTrue("Returned object should be an instance of AppenderRefModel",
                newInstance instanceof AppenderRefModel);
        assertNotSame("Returned instance should be a different object than the caller",
                original, newInstance);
    }
}
