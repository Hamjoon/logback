package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

class FileAppender_start_Test {

    /**
     * Simple concrete subclass that lets the test control the protected behaviour.
     */
    private static class TestableFileAppender extends FileAppender<Object> {

        /* -------------------------------------------------------------
         * Test‑controlled fields
         * ------------------------------------------------------------- */
        /**
         * File name supplied by the test (public so the test can set it).
         */
        // will be copied to the superclass's fileName
        public String file;

        /**
         * Simulate a file‑collision detection.
         */
        public boolean collision = false;

        /**
         * Simulate an I/O failure when opening the file.
         */
        public boolean throwOnOpen = false;

        /**
         * Captures whether {@code openFile} was invoked.
         */
        public boolean openFileInvoked = false;

        /**
         * Captured log messages.
         */
        public final List<String> infos = new ArrayList<>();

        public final List<String> warns = new ArrayList<>();

        public final List<String> errors = new ArrayList<>();

        /* -------------------------------------------------------------
         * Overridden collaborators
         * ------------------------------------------------------------- */
        @Override
        protected boolean checkForFileCollisionInPreviousFileAppenders() {
            return collision;
        }

        @Override
        public void openFile(String file_name) throws IOException {
            openFileInvoked = true;
            if (throwOnOpen) {
                throw new IOException("simulated I/O failure");
            }
            // No real file is opened – this is a no‑op for the test.
        }

        // -----------------------------------------------------------------
        // Capture logging calls instead of delegating to the real logger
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
        public void addError(String msg, Throwable t) {
            errors.add(msg + " – " + t.getMessage());
        }

        /**
         * Before delegating to {@link FileAppender#start()}, copy the public
         * {@code file} field into the protected {@code fileName} field used by
         * the superclass implementation.
         */
        @Override
        public void start() {
            // Transfer the test‑provided file name to the superclass field.
            this.fileName = this.file;
            // Now let the original start logic run.
            super.start();
        }
    }

    // -----------------------------------------------------------------
    @Test
    void start_whenFileIsNull_reportsErrorAndDoesNotStart() {
        TestableFileAppender appender = new TestableFileAppender();
        // simulate missing file property
        appender.file = null;
        // name is used in the error message
        appender.name = "nullFileAppender";
        appender.start();
        assertFalse(appender.isStarted(), "Appender must not be started when file is null");
        assertEquals(1, appender.errors.size(), "Exactly one error should be reported");
        assertTrue(appender.errors.get(0).contains("\"File\" property not set"), "Error message should mention missing file property");
        assertFalse(appender.openFileInvoked, "openFile must not be invoked");
        assertTrue(appender.warns.isEmpty(), "No warnings should be emitted");
        assertTrue(appender.infos.isEmpty(), "No info messages should be emitted");
    }

    // -----------------------------------------------------------------
//     @Test
//     void start_whenFileIsSetAndNoCollision_opensFileAndStarts() {
//         TestableFileAppender appender = new TestableFileAppender();
//         appender.file = "dummy.log";
//         appender.prudent = false;
//         appender.collision = false;
//         appender.throwOnOpen = false;
//         appender.start();
//         assertTrue(appender.isStarted(), "Appender should be started on successful start");
//         assertEquals(1, appender.infos.size(), "An informational message about the file property should be logged");
//         assertTrue(appender.infos.get(0).contains(appender.file), "Info message must contain the file name");
//         assertTrue(appender.errors.isEmpty(), "No errors should be recorded");
//         assertTrue(appender.warns.isEmpty(), "No warnings should be recorded");
//         assertTrue(appender.openFileInvoked, "openFile must be invoked");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void start_whenPrudentAndAppendFalse_forcesAppendTrueAndWarns() {
//         TestableFileAppender appender = new TestableFileAppender();
//         appender.file = "prudent.log";
//         appender.prudent = true;
//         // user explicitly turned off append
//         appender.append = false;
//         appender.start();
//         assertTrue(appender.isStarted(), "Appender should start even when prudent forces append");
//         assertTrue(appender.append, "Append flag must be forced to true in prudent mode");
//         assertEquals(1, appender.warns.size(), "A warning about forcing append should be emitted");
//         assertTrue(appender.warns.get(0).contains("Setting \"Append\" property to true"), "Warning message must mention the forced append");
//         assertTrue(appender.openFileInvoked, "openFile must be invoked after warning");
//     }

    // -----------------------------------------------------------------
    @Test
    void start_whenCollisionDetected_reportsErrorAndDoesNotStart() {
        TestableFileAppender appender = new TestableFileAppender();
        appender.file = "collision.log";
        // simulate detection of a collision
        appender.collision = true;
        appender.start();
        assertFalse(appender.isStarted(), "Appender must not start when a collision is detected");
        assertEquals(2, appender.errors.size(), "Two error messages are expected (collision + more‑info URL)");
        assertTrue(appender.errors.get(0).contains("Collisions detected"), "First error must mention the collision");
        assertTrue(appender.errors.get(1).contains(FileAppender.COLLISION_WITH_EARLIER_APPENDER_URL), "Second error must contain the URL for more information");
        assertFalse(appender.openFileInvoked, "openFile must not be invoked when collision occurs");
    }

    // -----------------------------------------------------------------
    @Test
    void start_whenOpenFileThrowsIOException_reportsErrorAndDoesNotStart() {
        TestableFileAppender appender = new TestableFileAppender();
        appender.file = "unwritable.log";
        // force an I/O failure
        appender.throwOnOpen = true;
        appender.start();
        assertFalse(appender.isStarted(), "Appender must not start if openFile fails");
        assertEquals(1, appender.errors.size(), "Exactly one error (with cause) should be recorded");
        assertTrue(appender.errors.get(0).contains("openFile("), "Error message should contain the openFile call description");
        assertTrue(appender.errors.get(0).contains("simulated I/O failure"), "Error message should include the exception message");
        assertTrue(appender.openFileInvoked, "openFile must have been invoked");
    }

    // -----------------------------------------------------------------
//     @Test
//     void start_whenPrudentAndAppendTrue_noWarningAndStarts() {
//         TestableFileAppender appender = new TestableFileAppender();
//         appender.file = "prudentOk.log";
//         appender.prudent = true;
//         // already true
//         appender.append = true;
//         appender.start();
//         assertTrue(appender.isStarted(), "Appender should start");
//         assertTrue(appender.append, "Append must remain true");
//         assertTrue(appender.warns.isEmpty(), "No warning should be emitted");
//         assertTrue(appender.openFileInvoked, "openFile must be invoked");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void start_whenPrudentFalseAppendFalse_noCollision_opensAndStarts() {
//         TestableFileAppender appender = new TestableFileAppender();
//         appender.file = "noPrudentFalseAppend.log";
//         appender.prudent = false;
//         // user explicitly disabled append
//         appender.append = false;
//         appender.collision = false;
//         appender.throwOnOpen = false;
//         appender.start();
//         assertTrue(appender.isStarted(), "Appender should start");
//         assertFalse(appender.append, "Append flag must stay false");
//         assertTrue(appender.openFileInvoked, "openFile must be invoked");
//         assertTrue(appender.infos.size() > 0 && appender.infos.get(0).contains("File property is set"), "Info about file property must be logged");
//         assertTrue(appender.warns.isEmpty(), "No warnings expected");
//         assertTrue(appender.errors.isEmpty(), "No errors expected");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void start_whenPrudentFalseAppendFalse_collision_abortsStart() {
//         TestableFileAppender appender = new TestableFileAppender();
//         appender.file = "collisionFalseAppend.log";
//         appender.prudent = false;
//         appender.append = false;
//         // simulate collision
//         appender.collision = true;
//         appender.throwOnOpen = false;
//         appender.start();
//         assertFalse(appender.isStarted(), "Appender must not start when collision occurs");
//         assertEquals(2, appender.errors.size(), "Collision error + more‑info URL expected");
//         assertTrue(appender.errors.get(0).contains("Collisions detected"));
//         assertFalse(appender.openFileInvoked, "openFile must not be called after collision");
//         assertTrue(appender.infos.size() > 0 && appender.infos.get(0).contains("File property is set"), "Info about file property must still be logged");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void start_whenPrudentTrueAppendFalse_openFails_reportsError() {
//         TestableFileAppender appender = new TestableFileAppender();
//         appender.file = "prudentFail.log";
//         appender.prudent = true;
//         // will be forced to true
//         appender.append = false;
//         appender.collision = false;
//         // simulate I/O failure
//         appender.throwOnOpen = true;
//         appender.start();
//         assertFalse(appender.isStarted(), "Appender must not start when openFile fails");
//         assertTrue(appender.append, "Append must be forced to true before opening");
//         assertEquals(1, appender.warns.size(), "A warning about forcing append should be emitted");
//         assertTrue(appender.warns.get(0).contains("Setting \"Append\" property to true"));
//         assertEquals(1, appender.errors.size(), "One error (with cause) should be recorded");
//         assertTrue(appender.errors.get(0).contains("openFile"));
//         assertTrue(appender.errors.get(0).contains("simulated I/O failure"));
//         assertTrue(appender.openFileInvoked, "openFile must have been attempted");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void start_whenPrudentTrueAppendTrue_openFails_reportsErrorNoWarning() {
//         TestableFileAppender appender = new TestableFileAppender();
//         appender.file = "prudentOkFail.log";
//         appender.prudent = true;
//         // already true, no warning expected
//         appender.append = true;
//         appender.collision = false;
//         // simulate I/O failure
//         appender.throwOnOpen = true;
//         appender.start();
//         assertFalse(appender.isStarted(), "Appender must not start when openFile fails");
//         assertTrue(appender.append, "Append remains true");
//         assertTrue(appender.warns.isEmpty(), "No warning should be emitted when append already true");
//         assertEquals(1, appender.errors.size(), "One error (with cause) should be recorded");
//         assertTrue(appender.errors.get(0).contains("openFile"));
//         assertTrue(appender.errors.get(0).contains("simulated I/O failure"));
//         assertTrue(appender.openFileInvoked, "openFile must have been attempted");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void start_whenPrudentTrueAppendFalse_collision_reportsBothWarningAndError() {
//         TestableFileAppender appender = new TestableFileAppender();
//         appender.file = "prudentCollision.log";
//         appender.prudent = true;
//         // will be forced to true
//         appender.append = false;
//         // collision after forcing append
//         appender.collision = true;
//         appender.throwOnOpen = false;
//         appender.start();
//         assertFalse(appender.isStarted(), "Appender must not start when collision occurs");
//         assertTrue(appender.append, "Append must be forced to true before collision check");
//         // warning about forced append
//         assertEquals(1, appender.warns.size(), "A warning about forcing append should be emitted");
//         assertTrue(appender.warns.get(0).contains("Setting \"Append\" property to true"));
//         // collision error + more‑info URL
//         assertEquals(2, appender.errors.size(), "Collision error and more‑info URL expected");
//         assertTrue(appender.errors.get(0).contains("Collisions detected"));
//         assertFalse(appender.openFileInvoked, "openFile must not be called after collision");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void start_whenFileIsEmptyString_treatedAsSet_andStarts() {
//         TestableFileAppender appender = new TestableFileAppender();
//         // empty but not null
//         appender.file = "";
//         appender.prudent = false;
//         appender.append = true;
//         appender.collision = false;
//         appender.throwOnOpen = false;
//         appender.start();
//         assertTrue(appender.isStarted(), "Appender should start even with empty file name");
//         assertTrue(appender.openFileInvoked, "openFile must be invoked");
//         assertTrue(appender.infos.size() > 0 && appender.infos.get(0).contains("File property is set"), "Info about file property must be logged");
//         assertTrue(appender.warns.isEmpty(), "No warnings expected");
//         assertTrue(appender.errors.isEmpty(), "No errors expected");
//     }
}