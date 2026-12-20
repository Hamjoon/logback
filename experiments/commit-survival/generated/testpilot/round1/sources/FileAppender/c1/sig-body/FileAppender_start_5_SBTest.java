package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;

/**
 * Tests the {@link FileAppender#start()} method.
 */
public class FileAppender_start_5_SBTest {

    /**
     * Verifies that when a file is configured and {@code prudent} mode is enabled,
     * the appender:
     * <ul>
     *   <li>forces {@code append} to {@code true}</li>
     *   <li>opens the file (the overridden {@code openFile} is invoked)</li>
     *   <li>starts successfully without reporting any errors</li>
     * </ul>
     */
    @Test
    public void testStart() {
        // Arrange – a concrete FileAppender that overrides openFile so no real I/O occurs.
        TestFileAppender appender = new TestFileAppender();
        appender.setContext(new ContextBase());   // required for status handling
        appender.setFile("dummy.log");            // set a non‑null file name
        appender.setPrudent(true);                // enable prudent mode
        appender.setAppend(false);                // start with append = false to see it being forced true

        // Act
        appender.start();

        // Assert – the appender should be started
        assertTrue("Appender should be started", appender.isStarted());

        // In prudent mode the appender must force append to true
        assertTrue("Append should be forced to true in prudent mode", appender.getAppend());

        // Our overridden openFile should have been called
        assertTrue("openFile should have been invoked", appender.opened);

        // No error status should have been recorded
        assertThat("No error statuses expected", appender.getStatusManager().getCopyOfStatusList(),
                empty());
    }

    /**
     * A minimal concrete subclass of {@link FileAppender} that records whether
     * {@code openFile} was called. The generic type parameter is {@code Object}
     * because the test does not log any events.
     */
    private static class TestFileAppender extends FileAppender<Object> {
        boolean opened = false;

        @Override
        protected void openFile(String file) throws java.io.IOException {
            // Record the invocation and avoid touching the file system.
            opened = true;
        }
    }
}
