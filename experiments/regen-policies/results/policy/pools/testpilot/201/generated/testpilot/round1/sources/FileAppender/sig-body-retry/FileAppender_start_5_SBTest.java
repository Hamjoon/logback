package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;

/**
 * Tests the {@code start()} method of {@link FileAppender}.
 */
public class FileAppender_start_5_SBTest {

    /**
     * A thin subclass of {@link FileAppender} that overrides the I/O‑related
     * methods so that no real file system access occurs. It also records the
     * interactions that are relevant for the assertions.
     */
    private static class TestFileAppender extends FileAppender<Object> {

        boolean openFileCalled = false;
        Boolean appendValueSeen = null; // records the value passed to setAppend
        boolean collisionCheckResult = false; // default: no collision

        @Override
        public void openFile(String filename) throws IOException {
            // Do not touch the file system – just record that the method was invoked.
            openFileCalled = true;
        }

        @Override
        protected boolean checkForFileCollisionInPreviousFileAppenders() {
            // Simulate a clean environment (no earlier appenders using the same file).
            return collisionCheckResult;
        }

        @Override
        public void setAppend(boolean append) {
            super.setAppend(append);
            appendValueSeen = append;
        }
    }

    @Test
    public void testStart() throws Exception {
        // Prepare a temporary file name (the file itself will never be created).
        File temp = File.createTempFile("logback-test", ".log");
        temp.delete(); // ensure the file does not exist – we don't need it.

        TestFileAppender appender = new TestFileAppender();
        // Use a real ContextBase instance – ContextUtil.getContextBase() does not exist.
        appender.setContext(new ContextBase()); // required by start()
        appender.setName("TEST");
        appender.setFile(temp.getAbsolutePath());

        // Configure the appender to be in prudent mode with append initially false.
        appender.setPrudent(true);
        appender.setAppend(false);

        // Invoke the method under test.
        appender.start();

        // ---- Assertions -----------------------------------------------------

        // 1. The appender should have attempted to open the file.
        assertTrue("openFile should have been called", appender.openFileCalled);

        // 2. Because prudent mode forces append=true, the recorded value must be true.
        assertNotNull("setAppend should have been called", appender.appendValueSeen);
        assertTrue("Append must be true in prudent mode", appender.appendValueSeen);

        // 3. No collision was reported, so the appender must be started.
        assertTrue("Appender should be started (super.start() called)", appender.isStarted());

        // Clean up the temporary file name.
        temp.delete();
    }
}
