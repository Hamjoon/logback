package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_addErrorForCollision_8_SBTest {

    /**
     * Subclass that makes the protected {@code addErrorForCollision} method
     * publicly accessible for testing.
     */
    private static class TestableFileAppender extends FileAppender<Object> {
        private static final long serialVersionUID = 1L;

        public void callAddErrorForCollision(String optionName,
                                             String optionValue,
                                             String appenderName) {
            // invoke the protected method from the superclass
            super.addErrorForCollision(optionName, optionValue, appenderName);
        }
    }

    @Test
    public void testAddErrorForCollision() {
        // Arrange – create the appender and give it a context so that a
        // StatusManager is created.
        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(new ContextBase());

        String optionName = "file";
        String optionValue = "/tmp/log.txt";
        String appenderName = "FILE";

        // Act – trigger the protected method.
        appender.callAddErrorForCollision(optionName, optionValue, appenderName);

        // Assert – the appender should have recorded exactly one error status
        // with the expected message.
        StatusManager sm = appender.getStatusManager();
        assertNotNull("StatusManager should not be null", sm);

        List<Status> statusList = sm.getCopyOfStatusList();
        assertEquals("Exactly one status should have been added", 1, statusList.size());

        String expectedMessage = "'" + optionName + "' option has the same value \"" +
                optionValue + "\" as that given for appender [" + appenderName + "] defined earlier.";

        Status status = statusList.get(0);
        assertEquals("Error message should match the expected format", expectedMessage, status.getMessage());
    }
}
