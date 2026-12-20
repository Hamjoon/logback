package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the {@link FileAppender#start()} method.
 * The test uses a concrete subclass that overrides the protected
 * hook methods so that we can observe the internal behaviour without
 * touching the file system.
 */
public class FileAppender_start_5_SBTest {

    /** A thin testable subclass that records calls to the protected methods. */
    private static class TestableFileAppender extends FileAppender<Object> {
        final List<String> infos = new ArrayList<>();
        final List<String> warns = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        @Override
        protected void addInfo(String msg) {
            infos.add(msg);
        }

        @Override
        protected void addWarn(String msg) {
            warns.add(msg);
        }

        @Override
        protected void addError(String msg) {
            errors.add(msg);
        }

        @Override
        protected void addError(String msg, Throwable ex) {
            errors.add(msg + " : " + ex.getMessage());
        }

        @Override
        protected boolean checkForFileCollisionInPreviousFileAppenders() {
            // For the purpose of this test we assume no collision.
            return false;
        }

        @Override
        protected void openFile(String filename) throws java.io.IOException {
            // Do not really open a file – the test only cares that the method is invoked.
            // If the file does not exist we create an empty one so that the
            // underlying FileUtil logic (if any) does not fail.
            File f = new File(filename);
            if (!f.exists()) {
                f.createNewFile();
            }
        }
    }

    @Test
    public void testStart() throws Exception {
        // -------------------------------------------------
        // 1. Successful start when a file is configured.
        // -------------------------------------------------
        File temp = File.createTempFile("logback-test", ".log");
        temp.deleteOnExit();

        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(ContextUtil.getContextBase()); // minimal context
        appender.setName("SUCCESS");
        appender.setFile(temp.getAbsolutePath());
        appender.setAppend(false);   // default
        appender.setPrudent(false);  // default

        appender.start();

        // The appender should be started and no error messages recorded.
        assertTrue("Appender should be started", appender.isStarted());
        assertTrue("No errors should have been recorded", appender.errors.isEmpty());

        // Verify that the informational message about the file property was added.
        assertTrue("Info about file property must be present",
                appender.infos.stream().anyMatch(s -> s.contains("File property is set")));

        // -------------------------------------------------
        // 2. Failure start when the file property is missing.
        // -------------------------------------------------
        TestableFileAppender missingFileAppender = new TestableFileAppender();
        missingFileAppender.setContext(ContextUtil.getContextBase());
        missingFileAppender.setName("MISSING_FILE");

        missingFileAppender.start();

        // The appender must not be started and exactly one error should be recorded.
        assertFalse("Appender must not be started when file is missing", missingFileAppender.isStarted());
        assertEquals("Exactly one error should be recorded", 1, missingFileAppender.errors.size());
        assertTrue("Error message should mention missing file property",
                missingFileAppender.errors.get(0).contains("\"File\" property not set"));
    }
}
