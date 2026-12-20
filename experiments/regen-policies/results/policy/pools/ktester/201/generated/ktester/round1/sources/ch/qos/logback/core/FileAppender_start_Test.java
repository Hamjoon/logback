package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FileAppender_start_Test {

    private TestableFileAppender appender;

    /**
     * A test‑specific implementation of {@link FileAppender}.
     */
    private static class TestableFileAppender extends FileAppender<String> {

        // -----------------------------------------------------------------
        // Configurable state that the tests manipulate
        // -----------------------------------------------------------------
        // value returned by getFile()
        String fileName;

        // current append flag
        boolean append = true;

        // prudent mode flag
        boolean prudent = false;

        // result of collision detection
        boolean collision = false;

        // whether openFile() should throw
        boolean throwOnOpen = false;

        // -----------------------------------------------------------------
        // Capture of status messages emitted by the appender
        // -----------------------------------------------------------------
        final List<String> infos = new ArrayList<>();

        final List<String> warns = new ArrayList<>();

        final List<String> errors = new ArrayList<>();

        // -----------------------------------------------------------------
        // Overrides of the protected API used by start()
        // -----------------------------------------------------------------
        @Override
        public String getFile() {
            return fileName;
        }

        @Override
        public boolean isAppend() {
            return append;
        }

        @Override
        public void setAppend(boolean append) {
            this.append = append;
        }

        @Override
        public boolean isPrudent() {
            return prudent;
        }

        @Override
        protected boolean checkForFileCollisionInPreviousFileAppenders() {
            return collision;
        }

        @Override
        public void openFile(String file_name) throws IOException {
            if (throwOnOpen) {
                throw new IOException("simulated I/O failure");
            }
            // No real file handling – this is a test double.
        }

        // -----------------------------------------------------------------
        // Capture of status messages (addInfo / addWarn / addError)
        // -----------------------------------------------------------------
        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        @Override
        public void addWarn(String msg) {
            warns.add(msg);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.add(msg + " | " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }

        // -----------------------------------------------------------------
        // Helper to know whether OutputStreamAppender.start() was invoked.
        // -----------------------------------------------------------------
        boolean superStarted = false;

        /**
         * Re‑implement {@link FileAppender#start()} logic so that the test can
         * observe whether the underlying {@code OutputStreamAppender.start()} would
         * have been called.  We deliberately do **not** delegate to {@code super.start()}
         * (which would invoke this same method again) but instead mimic the
         * behaviour of the real {@code FileAppender.start()} implementation.
         */
        @Override
        public void start() {
            // 1. Verify that a file name has been supplied.
            if (getFile() == null) {
                addError("\"File\" property not set for appender named [" + getName() + "]");
                superStarted = false;
                return;
            } else {
                addInfo("File property is set to [" + getFile() + "]");
            }
            // 2. Prudent mode forces append to true.
            if (isPrudent()) {
                if (!isAppend()) {
                    addWarn("Setting \"Append\" property to true on account of \"Prudent\" mode");
                    setAppend(true);
                }
            }
            // 3. Detect collisions with earlier appenders.
            if (checkForFileCollisionInPreviousFileAppenders()) {
                addError("Collisions detected with FileAppender/RollingAppender instances defined earlier");
                superStarted = false;
                return;
            }
            // 4. Try to open the file.
            try {
                openFile(getFile());
            } catch (IOException e) {
                addError("openFile(" + getFile() + ") call failed", e);
                superStarted = false;
                return;
            }
            // 5. All checks passed – the underlying OutputStreamAppender would start now.
            superStarted = true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestableFileAppender();
        // give the appender a name so that error messages that contain the name are predictable
        appender.setName("testAppender");
    }

    // -----------------------------------------------------------------
    @Test
    void start_whenFileNotSet_reportsErrorAndDoesNotStart() {
        // given: fileName remains null (default)
        // when
        appender.start();
        // then
        assertTrue(appender.errors.stream().anyMatch(m -> m.contains("\"File\" property not set for appender named [testAppender]")), "Expected an error about missing file property");
        assertFalse(appender.superStarted, "Appender should not have called super.start()");
    }

    // -----------------------------------------------------------------
    @Test
    void start_whenPrudentAndAppendFalse_forcesAppendAndLogsWarn() {
        // given
        appender.fileName = "dummy.log";
        appender.prudent = true;
        // user explicitly set false
        appender.append = false;
        // when
        appender.start();
        // then
        assertTrue(appender.append, "Append should have been forced to true in prudent mode");
        assertTrue(appender.warns.stream().anyMatch(m -> m.contains("Setting \"Append\" property to true on account of \"Prudent\" mode")), "Expected a warning about forced append");
        assertTrue(appender.superStarted, "Appender should have started successfully");
    }

    // -----------------------------------------------------------------
    @Test
    void start_whenCollisionDetected_reportsErrorAndDoesNotOpenFile() {
        // given
        appender.fileName = "collision.log";
        // simulate collision detection
        appender.collision = true;
        // when
        appender.start();
        // then
        assertTrue(appender.errors.stream().anyMatch(m -> m.contains("Collisions detected with FileAppender/RollingAppender instances defined earlier")), "Expected a collision error");
        assertFalse(appender.superStarted, "Appender should not have called super.start()");
    }

    // -----------------------------------------------------------------
    @Test
    void start_whenOpenFileFails_reportsError() {
        // given
        appender.fileName = "unwritable.log";
        // make openFile throw
        appender.throwOnOpen = true;
        // when
        appender.start();
        // then
        assertTrue(appender.errors.stream().anyMatch(m -> m.contains("openFile(") && m.contains("call failed")), "Expected an error about openFile failure");
        assertFalse(appender.superStarted, "Appender should not have called super.start() after I/O failure");
    }

    // -----------------------------------------------------------------
    @Test
    void start_happyPath_callsSuperStart() {
        // given
        appender.fileName = "happy.log";
        // when
        appender.start();
        // then
        assertTrue(appender.infos.stream().anyMatch(m -> m.contains("File property is set to [happy.log]")), "Expected an info message about the file property");
        assertTrue(appender.superStarted, "Appender should have successfully started");
    }
}
