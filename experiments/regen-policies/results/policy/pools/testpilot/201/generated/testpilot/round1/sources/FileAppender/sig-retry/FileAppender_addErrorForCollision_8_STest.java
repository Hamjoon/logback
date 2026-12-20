package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;   // corrected import
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;

/**
 * Test for {@link FileAppender#addErrorForCollision(String, String, String)}.
 */
public class FileAppender_addErrorForCollision_8_STest {

    @Test
    public void testAddErrorForCollision() {
        // Arrange: create a concrete subclass that exposes the protected method
        TestableFileAppender appender = new TestableFileAppender();
        ContextBase context = new ContextBase();
        appender.setContext(context);

        // Act: invoke the method under test
        appender.callAddErrorForCollision("file", "/tmp/log.txt", "MyAppender");

        // Assert: an error status with the expected message should have been recorded
        List<Status> statusList = appender.getStatusManager().getCopyOfStatusList();

        boolean found = statusList.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR
                        && s.getMessage() != null
                        && s.getMessage().contains("Collision")
                        && s.getMessage().contains("file")
                        && s.getMessage().contains("/tmp/log.txt")
                        && s.getMessage().contains("MyAppender"));

        assertTrue("Expected an error status describing the collision", found);
    }

    /**
     * Concrete subclass exposing the protected {@code addErrorForCollision} method.
     */
    private static class TestableFileAppender extends FileAppender<Object> {
        void callAddErrorForCollision(String optionName, String optionValue, String appenderName) {
            super.addErrorForCollision(optionName, optionValue, appenderName);
        }
    }
}
