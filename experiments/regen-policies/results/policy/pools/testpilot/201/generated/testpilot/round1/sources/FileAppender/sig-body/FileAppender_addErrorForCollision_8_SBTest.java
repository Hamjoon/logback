package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class FileAppender_addErrorForCollision_8_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code addErrorForCollision}
     * method for testing.
     */
    private static class TestFileAppender extends FileAppender<Object> {
        void invokeAddErrorForCollision(String optionName, String optionValue, String appenderName) {
            // call the protected method from the superclass
            addErrorForCollision(optionName, optionValue, appenderName);
        }
    }

    @Test
    public void testAddErrorForCollision() {
        // Arrange: create the appender and give it a context so that a StatusManager is available
        TestFileAppender appender = new TestFileAppender();
        appender.setContext(new ContextBase());

        // Act: invoke the method under test
        String optionName = "File";
        String optionValue = "/tmp/log.txt";
        String appenderName = "MyAppender";
        appender.invokeAddErrorForCollision(optionName, optionValue, appenderName);

        // Assert: an ErrorStatus with the expected message should have been recorded
        List<Status> statusList = appender.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status entry should be recorded", 1, statusList.size());

        Status status = statusList.get(0);
        assertTrue("The recorded status should be an ErrorStatus", status instanceof ErrorStatus);

        String expectedMessage = "'" + optionName + "' option has the same value \"" + optionValue
                + "\" as that given for appender [" + appenderName + "] defined earlier.";
        assertEquals("The error message should match the expected format", expectedMessage, status.getMessage());
    }
}
