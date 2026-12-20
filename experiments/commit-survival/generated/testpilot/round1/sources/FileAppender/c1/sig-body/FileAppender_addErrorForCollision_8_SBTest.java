package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class FileAppender_addErrorForCollision_8_SBTest {

    /**
     * Subclass that makes the protected {@code addErrorForCollision} method
     * publicly accessible for testing.
     */
    private static class TestableFileAppender extends FileAppender<Object> {
        void invokeAddErrorForCollision(String optionName, String optionValue, String appenderName) {
            super.addErrorForCollision(optionName, optionValue, appenderName);
        }
    }

    @Test
    public void testAddErrorForCollision() {
        // Arrange: create appender with a fresh context so we can inspect the status manager
        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(new ContextBase());

        String optionName = "file";
        String optionValue = "/tmp/log.txt";
        String appenderName = "myAppender";

        // Expected error message built by the method under test
        String expectedMessage = "'" + optionName + "' option has the same value \"" + optionValue
                + "\" as that given for appender [" + appenderName + "] defined earlier.";

        // Act: invoke the protected method via the public wrapper
        appender.invokeAddErrorForCollision(optionName, optionValue, appenderName);

        // Assert: the context's status manager should contain exactly one error with the expected text
        List<Status> statusList = appender.getContext().getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status should have been recorded", 1, statusList.size());

        Status status = statusList.get(0);
        assertEquals("The recorded status should be an error", Status.ERROR, status.getLevel());
        assertEquals("The error message should match the expected format", expectedMessage, status.getMessage());
    }
}
