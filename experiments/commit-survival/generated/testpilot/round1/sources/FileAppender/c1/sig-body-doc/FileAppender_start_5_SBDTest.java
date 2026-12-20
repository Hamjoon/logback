package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_start_5_SBDTest {

    /**
     * A concrete FileAppender that records whether {@code openFile} was invoked
     * and with which filename, without performing any real I/O.
     */
    private static class TestableFileAppender extends FileAppender<Object> {
        boolean openFileInvoked = false;
        String openedFileName = null;

        @Override
        protected void openFile(String filename) throws java.io.IOException {
            // Record the call instead of opening a real file.
            openFileInvoked = true;
            openedFileName = filename;
        }
    }

    @Test
    public void testStart() {
        // Arrange – create the appender and configure it.
        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(new ContextBase());   // required for internal logging
        appender.setFile("dummy.log");            // non‑null file triggers openFile
        appender.setAppend(false);                // default value, not prudent
        appender.setPrudent(false);               // ensure prudent mode is off

        // Act – start the appender.
        appender.start();

        // Assert – the appender should be started and openFile must have been called.
        assertTrue("Appender should be started", appender.isStarted());
        assertTrue("openFile should have been invoked", appender.openFileInvoked);
        assertEquals("openFile should receive the configured file name",
                "dummy.log", appender.openedFileName);
    }
}
