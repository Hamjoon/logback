package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderModel_makeNewInstance_1_SBTest {

    /**
     * Subclass that exposes the protected {@code makeNewInstance()} method as a public
     * method so that it can be invoked from the test.
     */
    private static class TestableAppenderModel extends AppenderModel {
        public AppenderModel invokeMakeNewInstance() {
            // Calls the protected method defined in AppenderModel
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a concrete instance of the testable subclass
        TestableAppenderModel original = new TestableAppenderModel();

        // Act: obtain a new instance via the protected method
        AppenderModel newInstance = original.invokeMakeNewInstance();

        // Assert: the returned object is not null
        assertNotNull("makeNewInstance() should not return null", newInstance);
        // Assert: the returned object is a distinct instance (not the same reference)
        assertNotSame("makeNewInstance() should return a new instance", original, newInstance);
        // Assert: the returned object is of the expected type
        assertTrue("Returned object should be an AppenderModel", newInstance instanceof AppenderModel);
        // Additional sanity check: calling it again yields another distinct object
        AppenderModel anotherInstance = original.invokeMakeNewInstance();
        assertNotSame("Subsequent calls should produce distinct instances", newInstance, anotherInstance);
    }
}
