package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link FileAppender#start()}.
 */
public class FileAppender_start_5_SBTest {

    /**
     * A thin test‑specific subclass that records log messages and
     * bypasses the real file‑opening logic.
     */
    private static class TestFileAppender extends FileAppender<Object> {

        final List<String> infos = new ArrayList<>();
        final List<String> warns = new ArrayList<>();
        final List<String> errors = new ArrayList<>();
        boolean fileOpened = false;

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
            errors.add(msg + " – " + ex.getMessage());
        }

        @Override
        protected boolean checkForFileCollisionInPreviousFileAppenders() {
            // For the purpose of this test we assume no collision.
            return false;
        }

        @Override
        protected void openFile(String filename) throws java.io.IOException {
            // Simulate successful file opening without touching the file system.
            fileOpened = true;
        }
    }

    @Test
    public void testStart() {
        // -----------------------------------------------------------------
        // Scenario 1 – no file property set: start() must fail and log an error.
        // -----------------------------------------------------------------
        TestFileAppender appenderNoFile = new TestFileAppender();
        appenderNoFile.setContext(new ContextBase());
        appenderNoFile.setName("NO_FILE_APPENDER");

        appenderNoFile.start();

        assertFalse("Appender should not be started when file is missing", appenderNoFile.isStarted());
        assertThat("An error about missing file must be recorded",
                appenderNoFile.errors, hasItem(containsString("\"File\" property not set")));

        // -----------------------------------------------------------------
        // Scenario 2 – file set, prudent mode forces append=true.
        // -----------------------------------------------------------------
        TestFileAppender appender = new TestFileAppender();
        appender.setContext(new ContextBase());
        appender.setName("TEST_APPENDER");
        appender.setFile("test.log");
        appender.setPrudent(true);   // prudent mode
        appender.setAppend(false);   // initially false to verify the auto‑switch

        appender.start();

        // The appender should be started successfully.
        assertTrue("Appender should be started when file is correctly configured", appender.isStarted());

        // The file must have been "opened" (our overridden method).
        assertTrue("openFile should have been invoked", appender.fileOpened);

        // Prudent mode must have forced append to true.
        assertTrue("Append flag must be true in prudent mode", appender.isAppend());

        // Verify the expected log messages.
        assertThat("Info about the file property must be logged",
                appender.infos, hasItem(containsString("File property is set to [test.log]")));

        assertThat("A warning about forcing append must be logged",
                appender.warns, hasItem(containsString("Setting \"Append\" property to true on account of \"Prudent\" mode")));
    }
}
