package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the protected {@code addErrorForCollision} method of {@link FileAppender}.
 * The method is exercised via a concrete subclass that exposes it publicly.
 */
public class FileAppender_addErrorForCollision_8_STest {

    /**
     * Simple concrete subclass that makes {@code addErrorForCollision} accessible.
     */
    private static class TestableFileAppender<E> extends FileAppender<E> {
        void callAddErrorForCollision(String optionName, String optionValue, String appenderName) {
            super.addErrorForCollision(optionName, optionValue, appenderName);
        }
    }

    @Test
    public void testAddErrorForCollision() {
        // Arrange – create the testable appender and give it a context so that it can record statuses
        TestableFileAppender<Object> appender = new TestableFileAppender<>();
        appender.setContext(new ContextBase());

        String optionName = "File";
        String optionValue = "/tmp/log.txt";
        String appenderName = "MyAppender";

        // Act – invoke the protected method via the public wrapper
        appender.callAddErrorForCollision(optionName, optionValue, appenderName);

        // Assert – an ErrorStatus should have been added containing the supplied arguments
        StatusManager sm = appender.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();

        assertEquals("Exactly one status should have been added", 1, statusList.size());

        Status status = statusList.get(0);
        assertTrue("The status must be an ErrorStatus", status instanceof ErrorStatus);

        String message = status.getMessage();
        assertThat("Error message should contain the option name, value and appender name",
                message,
                Matchers.allOf(
                        Matchers.containsString(optionName),
                        Matchers.containsString(optionValue),
                        Matchers.containsString(appenderName)
                ));
    }
}
