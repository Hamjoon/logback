package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_makeNewInstance_1_SBTest {

    /**
     * Subclass that exposes the protected {@code makeNewInstance()} method as a public
     * method so that it can be invoked from the test.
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

        // Act: obtain a new instance via the protected method
        AppenderRefModel newInstance = original.invokeMakeNewInstance();

        // Assert: the returned object is not null, is a distinct object,
        // and is of the expected type.
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a new instance, not the original",
                original, newInstance);
        assertTrue("Returned object should be an instance of AppenderRefModel",
                newInstance instanceof AppenderRefModel);
    }
}
