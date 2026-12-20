package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.List;

/**
 * Test for {@link FileAppender#addErrorForCollision(String, String, String)}.
 */
public class FileAppender_addErrorForCollision_8_STest {

    /**
     * Subclass that makes the protected method visible for testing.
     */
    private static class TestFileAppender extends FileAppender<Object> {
        void callAddErrorForCollision(String optionName, String optionValue, String appenderName) {
            super.addErrorForCollision(optionName, optionValue, appenderName);
        }
    }

    @Test
    public void testAddErrorForCollision() {
        // Arrange
        TestFileAppender appender = new TestFileAppender();
        ContextBase context = new ContextBase();
        appender.setContext(context);

        String optionName = "File";
        String optionValue = "/tmp/log.txt";
        String appenderName = "MyAppender";

        // Act
        appender.callAddErrorForCollision(optionName, optionValue, appenderName);

        // Assert
        StatusManager sm = context.getStatusManager();
        List<Status> statuses = sm.getCopyOfStatusList();

        assertFalse("No status messages were recorded", statuses.isEmpty());

        // Find the first error‑level status
        Status errorStatus = statuses.stream()
                .filter(s -> s.getLevel() == Status.ERROR)
                .findFirst()
                .orElse(null);

        assertNotNull("Expected an error status to be added", errorStatus);

        String msg = errorStatus.getMessage();
        assertThat(msg, Matchers.containsString(optionName));
        assertThat(msg, Matchers.containsString(optionValue));
        assertThat(msg, Matchers.containsString(appenderName));
    }
}
