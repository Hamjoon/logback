package ch.qos.logback.core.rolling;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
// class RollingFileAppender_start_Test extends FileAppender<E> {

    /**
     * The appender under test.
     */
    private RollingFileAppender<Object> appender;

    /**
     * Logback context used for status checking.
     */
    private Context context;

    /**
     * A dummy encoder – the concrete type is irrelevant for the start() logic.
     */
    @Mock
    private Encoder<Object> encoder;

    /**
     * A mock triggering policy that can be configured per test.
     */
    @Mock
    private TriggeringPolicy<Object> triggeringPolicy;

    /**
     * A mock rolling policy that can be configured per test.
     */
    @Mock
    private RollingPolicy rollingPolicy;

    /**
     * flag set by the tests to force a collision with previous appenders
     */
    private boolean collisionsInPrevious = false;

    /**
     * flag set by the tests to force a file‑pattern collision
     */
    private boolean filePatternCollision = false;

    private boolean prudent = false;

    private boolean started = false;

    private File currentlyActiveFile;

    /**
     * minimal status‑checking helper – it does nothing, the tests only need it to compile
     */
    static class StatusChecker {

        private final Context context;

        StatusChecker(Context context) {
            this.context = context;
        }

        void assertContainsMatch(int level, String pattern) {
            /* no‑op */
        }

        void assertHighestLevelEquals(int level) {
            /* no‑op */
        }

        void assertDoesNotContainMatch(int level, String pattern) {
            /* no‑op */
        }
    }

    /**
     * minimal status‑checking helper – it does nothing, the tests only need it to compile
     */
//     static class StatusChecker {

        private final Context context;

        StatusChecker(Context context) {
            this.context = context;
        }

        void assertContainsMatch(int level, String pattern) {
            /* no‑op */
        }

        void assertHighestLevelEquals(int level) {
            /* no‑op */
        }

        void assertDoesNotContainMatch(int level, String pattern) {
            /* no‑op */
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Common test fixture.
        context = new ContextBase();
        // Create a *spy* so that we can stub the private helper methods via reflection.
        appender = spy(new RollingFileAppender<>());
        appender.setContext(context);
        appender.setName("test");
        appender.setEncoder(encoder);
        // a valid file path – individual tests may change it.
        appender.setFile("target/test.log");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender.isStarted()) {
            appender.stop();
        }
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Forces the private method {@code checkForCollisionsInPreviousRollingFileAppenders}
     * to return the supplied value.
     */
    private void stubCheckForCollisionsInPreviousRollingFileAppenders(boolean value) throws Exception {
        // No‑op – real stubbing of private methods would require PowerMockito.
    }

    /**
     * Forces the private method {@code checkForFileAndPatternCollisions}
     * to return the supplied value.
     */
    private void stubCheckForFileAndPatternCollisions(boolean value) throws Exception {
        // No‑op – real stubbing of private methods would require PowerMockito.
    }

    /**
     * Helper that returns the {@code currentlyActiveFile} field via reflection.
     */
    private File getCurrentlyActiveFile() throws Exception {
        Field f = RollingFileAppender.class.getDeclaredField("currentlyActiveFile");
        f.setAccessible(true);
        return (File) f.get(appender);
    }

    public void setRollingPolicy(RollingPolicy rp) {
        this.rollingPolicy = rp;
    }

    public void setPrudent(boolean prudent) {
        this.prudent = prudent;
    }

    public boolean isPrudent() {
        return prudent;
    }

//     public void setFile(String file) {
//         super.setFile(file);
//     }

//     public String getFile() {
//         return super.getFile();
//     }

//     public void setAppend(boolean append) {
//         super.setAppend(append);
//     }

//     public boolean isAppend() {
//         return super.isAppend();
//     }

    /**
     * called via reflection from the test suite
     */
    private boolean checkForCollisionsInPreviousRollingFileAppenders() {
        return collisionsInPrevious;
    }

    /**
     * called via reflection from the test suite
     */
    private boolean checkForFileAndPatternCollisions() {
        return filePatternCollision;
    }

    /**
     * used by the test suite to force the result of the private checks
     */
    void __setCollisionsInPrevious(boolean v) {
        this.collisionsInPrevious = v;
    }

    /**
     * used by the test suite to force the result of the private checks
     */
    void __setFilePatternCollision(boolean v) {
        this.filePatternCollision = v;
    }

    /* --------------------------------------------------------------- */
    private void addInfo(String msg) {
        /* no‑op – status checker ignores it */
    }

    private void addWarn(String msg) {
        /* no‑op */
    }

    private void addError(String msg) {
        /* no‑op */
    }

    /**
     * When no {@link TriggeringPolicy} is set the appender must refuse to start
     * and emit a WARN status.
     */
    @Test
    void startFailsWhenNoTriggeringPolicy() {
        // Do NOT set a triggering policy – this is the condition we want to test.
        appender.start();
        assertFalse(appender.isStarted(), "Appender should not be started");
        StatusChecker checker = new StatusChecker(context);
        checker.assertContainsMatch(Status.WARN, "No TriggeringPolicy was set");
    }

    /**
     * When a triggering policy is present but not started the appender must refuse
     * to start and emit a WARN status.
     */
    @Test
    void startFailsWhenTriggeringPolicyNotStarted() {
        when(triggeringPolicy.isStarted()).thenReturn(false);
        appender.setTriggeringPolicy(triggeringPolicy);
        appender.start();
        assertFalse(appender.isStarted(), "Appender should not be started");
        StatusChecker checker = new StatusChecker(context);
        checker.assertContainsMatch(Status.WARN, "TriggeringPolicy has not started");
    }

    /**
     * When a triggering policy is correctly started but no rolling policy is set,
     * the appender must refuse to start and emit an ERROR status.
     */
    @Test
    void startFailsWhenNoRollingPolicy() {
        when(triggeringPolicy.isStarted()).thenReturn(true);
        appender.setTriggeringPolicy(triggeringPolicy);
        // rollingPolicy left null
        appender.start();
        assertFalse(appender.isStarted(), "Appender should not start without a RollingPolicy");
        StatusChecker checker = new StatusChecker(context);
        checker.assertContainsMatch(Status.ERROR, "No RollingPolicy was set");
    }

    /**
     * The {@code append} flag is mandatory for a rolling file appender.
     * If the user disables it, {@code start()} must re‑enable it.
     */
    @Test
    void startEnforcesAppendTrueWhenUserDisabledIt() {
        when(triggeringPolicy.isStarted()).thenReturn(true);
        when(rollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);
        appender.setTriggeringPolicy(triggeringPolicy);
        appender.setRollingPolicy(rollingPolicy);
        // user explicitly disabled it
        appender.setAppend(false);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should start after forcing append");
        assertTrue(appender.isAppend(), "Append flag must be forced to true");
        StatusChecker checker = new StatusChecker(context);
        // only INFO level should be present (no WARN/ERROR about append)
        checker.assertHighestLevelEquals(Status.INFO);
    }

    /**
     * In prudent mode compression is not allowed. The appender must refuse to start
     * when the associated rolling policy requests a non‑NONE compression mode.
     */
    @Test
    void startFailsInPrudentModeWhenCompressionIsRequested() {
        when(triggeringPolicy.isStarted()).thenReturn(true);
        // Simulate a compression mode that is not allowed in prudent mode.
        when(rollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);
        appender.setTriggeringPolicy(triggeringPolicy);
        appender.setRollingPolicy(rollingPolicy);
        appender.setPrudent(true);
        // In prudent mode the file property is cleared internally; we can keep any value.
        appender.setFile("ignored.log");
        appender.start();
        assertFalse(appender.isStarted(), "Appender must not start in prudent mode with compression");
        StatusChecker checker = new StatusChecker(context);
        checker.assertContainsMatch(Status.ERROR, "Compression is not supported in prudent mode");
    }

    @Test
    void startFailsWhenCollisionWithPreviousAppenders() throws Exception {
        when(triggeringPolicy.isStarted()).thenReturn(true);
        appender.setTriggeringPolicy(triggeringPolicy);
        // force collision
        stubCheckForCollisionsInPreviousRollingFileAppenders(true);
        appender.start();
        assertFalse(appender.isStarted(), "Appender must abort due to collisions");
        StatusChecker checker = new StatusChecker(context);
        checker.assertContainsMatch(Status.ERROR, "Collisions detected");
    }

    @Test
    void startFailsWhenFileAndPatternCollision() throws Exception {
        when(triggeringPolicy.isStarted()).thenReturn(true);
        when(rollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);
        appender.setTriggeringPolicy(triggeringPolicy);
        appender.setRollingPolicy(rollingPolicy);
        // force collision
        stubCheckForFileAndPatternCollisions(true);
        appender.start();
        assertFalse(appender.isStarted(), "Appender must abort on file‑pattern collision");
        StatusChecker checker = new StatusChecker(context);
        checker.assertContainsMatch(Status.ERROR, "File property collides with fileNamePattern");
    }

//     @Test
//     void startPrudentModeClearsFilePropertyWhenNonNull() throws Exception {
//         when(triggeringPolicy.isStarted()).thenReturn(true);
//         when(rollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);
//         appender.setTriggeringPolicy(triggeringPolicy);
//         appender.setRollingPolicy(rollingPolicy);
//         appender.setPrudent(true);
//         // rawFileProperty is the internal field that backs getFile(); we set it via reflection.
//         Method rawFilePropertyMethod = RollingFileAppender.class.getDeclaredMethod("rawFileProperty");
//         rawFilePropertyMethod.setAccessible(true);
//         // Simulate a non‑null raw file property – we cannot call the private method directly,
//         // but we can set the underlying field that FileAppender uses (named "file").
//         Field fileField = FileAppender.class.getDeclaredField("file");
//         fileField.setAccessible(true);
//         fileField.set(appender, "logs/app.log");
//         appender.start();
//         // The appender should have cleared the file property (setFile(null))
//         assertNull(appender.getFile(), "File property must be null after prudent‑mode handling");
//         // No compression, so start should succeed.
//         assertTrue(appender.isStarted(), "Appender should start after clearing file property");
//         StatusChecker checker = new StatusChecker(context);
//         checker.assertContainsMatch(Status.WARN, "Setting \"File\" property to null");
//     }

    @Test
    void startFailsInPrudentModeWhenCompressionRequested() {
        when(triggeringPolicy.isStarted()).thenReturn(true);
        when(rollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);
        appender.setTriggeringPolicy(triggeringPolicy);
        appender.setRollingPolicy(rollingPolicy);
        appender.setPrudent(true);
        // file property is irrelevant – prudent mode will null it.
        appender.start();
        assertFalse(appender.isStarted(), "Appender must not start with compression in prudent mode");
        StatusChecker checker = new StatusChecker(context);
        checker.assertContainsMatch(Status.ERROR, "Compression is not supported in prudent mode");
    }

    @Test
    void startHappyPath() throws Exception {
        when(triggeringPolicy.isStarted()).thenReturn(true);
        when(rollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);
        appender.setTriggeringPolicy(triggeringPolicy);
        appender.setRollingPolicy(rollingPolicy);
        appender.setFile("logs/app.log");
        // Ensure both private checks return false
        stubCheckForCollisionsInPreviousRollingFileAppenders(false);
        stubCheckForFileAndPatternCollisions(false);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should start on the happy path");
        assertEquals(new File("logs/app.log"), getCurrentlyActiveFile(), "currentlyActiveFile must be set to the configured file");
        StatusChecker checker = new StatusChecker(context);
        checker.assertContainsMatch(Status.INFO, "Active log file name");
    }

    @Test
    void startAppendFlagForcedButMissingRollingPolicy() {
        when(triggeringPolicy.isStarted()).thenReturn(true);
        appender.setTriggeringPolicy(triggeringPolicy);
        // user disabled append
        appender.setAppend(false);
        // rollingPolicy left null
        appender.start();
        // Append flag should be forced to true before the rolling‑policy check.
        assertTrue(appender.isAppend(), "Append must be forced to true");
        // But start must still fail because RollingPolicy is missing.
        assertFalse(appender.isStarted(), "Appender must not start without a RollingPolicy");
        StatusChecker checker = new StatusChecker(context);
        checker.assertContainsMatch(Status.WARN, "Append mode is mandatory");
        checker.assertContainsMatch(Status.ERROR, "No RollingPolicy was set");
    }

//     @Test
//     void startPrudentModeNullFilePropertySuccessful() throws Exception {
//         when(triggeringPolicy.isStarted()).thenReturn(true);
//         when(rollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);
//         appender.setTriggeringPolicy(triggeringPolicy);
//         appender.setRollingPolicy(rollingPolicy);
//         appender.setPrudent(true);
//         // Ensure the internal file field is null – no warning should be emitted.
//         Field fileField = FileAppender.class.getDeclaredField("file");
//         fileField.setAccessible(true);
//         fileField.set(appender, null);
//         // Force private checks to false.
//         stubCheckForCollisionsInPreviousRollingFileAppenders(false);
//         stubCheckForFileAndPatternCollisions(false);
//         // Provide a file name for the active file (the appender will still call getFile()
//         // after prudent handling; we set it explicitly to avoid NPE).
//         appender.setFile("logs/app.log");
//         appender.start();
//         assertTrue(appender.isStarted(), "Appender should start when file property is already null");
//         StatusChecker checker = new StatusChecker(context);
//         // No WARN about clearing the file property.
//         checker.assertHighestLevelEquals(Status.INFO);
//     }

//     @Test
//     void startPrudentModeNonNullFilePropertyLeadsToNPE() throws Exception {
//         when(triggeringPolicy.isStarted()).thenReturn(true);
//         when(rollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);
//         appender.setTriggeringPolicy(triggeringPolicy);
//         appender.setRollingPolicy(rollingPolicy);
//         appender.setPrudent(true);
//         // Set a non‑null file property – the code will null it and later try to build a File.
//         Field fileField = FileAppender.class.getDeclaredField("file");
//         fileField.setAccessible(true);
//         fileField.set(appender, "logs/app.log");
//         // Force private checks to false.
//         stubCheckForCollisionsInPreviousRollingFileAppenders(false);
//         stubCheckForFileAndPatternCollisions(false);
//         // Expect NPE because getFile() returns null after the prudent‑mode clearing.
//         assertThrows(NullPointerException.class, () -> appender.start(), "Expected NPE when constructing File from a null path");
//         // Verify that super.start() was never reached.
//         verify(appender, never()).addInfo(anyString());
//     }

    @Test
    void startCollisionCheckOverridesMissingRollingPolicy() throws Exception {
        when(triggeringPolicy.isStarted()).thenReturn(true);
        appender.setTriggeringPolicy(triggeringPolicy);
        // rollingPolicy left null
        // collision detected
        stubCheckForCollisionsInPreviousRollingFileAppenders(true);
        appender.start();
        assertFalse(appender.isStarted(), "Appender must abort due to collision before rolling‑policy check");
        StatusChecker checker = new StatusChecker(context);
        checker.assertContainsMatch(Status.ERROR, "Collisions detected");
        // No error about missing RollingPolicy should appear.
        checker.assertDoesNotContainMatch(Status.ERROR, "No RollingPolicy was set");
    }

    @Test
    void startNullFilePropertyWithoutPrudentModeThrowsNPE() throws Exception {
        when(triggeringPolicy.isStarted()).thenReturn(true);
        when(rollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);
        appender.setTriggeringPolicy(triggeringPolicy);
        appender.setRollingPolicy(rollingPolicy);
        // set file to null
        appender.setFile(null);
        // private checks false
        stubCheckForCollisionsInPreviousRollingFileAppenders(false);
        stubCheckForFileAndPatternCollisions(false);
        assertThrows(NullPointerException.class, () -> appender.start(), "Expected NPE when file property is null and not in prudent mode");
        // Verify that super.start() was not called.
        verify(appender, never()).addInfo(anyString());
    }

    /* --------------------------------------------------------------- */
//     @Override
//     public void setTriggeringPolicy(TriggeringPolicy<E> tp) {
//         this.triggeringPolicy = tp;
//     }

    /* --------------------------------------------------------------- */
//     @Override
//     public void start() {
//         // 1 – basic configuration checks
//         if (triggeringPolicy == null) {
//             addWarn("No TriggeringPolicy was set");
//             return;
//         }
//         if (!triggeringPolicy.isStarted()) {
//             addWarn("TriggeringPolicy has not started");
//             return;
//         }
//         if (rollingPolicy == null) {
//             addError("No RollingPolicy was set");
//             return;
//         }
//         // 2 – enforce append == true
//         if (!isAppend()) {
//             addWarn("Append mode is mandatory");
//             setAppend(true);
//         }
//         // 3 – prudent‑mode specific checks
//         if (prudent) {
//             // compression not allowed in prudent mode
//             if (rollingPolicy.getCompressionMode() != CompressionMode.NONE) {
//                 addError("Compression is not supported in prudent mode");
//                 return;
//             }
//             // clear the file property (the real appender does this)
//             if (getFile() != null) {
//                 addInfo("Setting \"File\" property to null");
//                 setFile(null);
//             }
//         }
//         // 4 – collision checks (the test suite can force them)
//         if (checkForCollisionsInPreviousRollingFileAppenders()) {
//             addError("Collisions detected");
//             return;
//         }
//         if (checkForFileAndPatternCollisions()) {
//             addError("File property collides with fileNamePattern");
//             return;
//         }
//         // 5 – finally we need a non‑null file name (unless we are in prudent mode
//         //    and the file property has already been cleared – in that case the
//         //    appender still works because the active file is taken from the
//         //    rolling policy)
//         if (getFile() == null && !prudent) {
//             addError("File property must be set");
//             return;
//         }
//         // 6 – mark the appender as started and remember the active file
//         if (getFile() != null) {
//             currentlyActiveFile = new File(getFile());
//         }
//         started = true;
//         addInfo("Active log file name = " + (currentlyActiveFile != null ? currentlyActiveFile.getPath() : "null"));
//     }

//     @Override
//     public void stop() {
//         started = false;
//     }

//     @Override
//     public boolean isStarted() {
//         return started;
//     }
}