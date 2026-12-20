package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 tests for {@link FixedWindowRollingPolicy}.
 *
 * The tests cover:
 * <ul>
 *   <li>Successful start with a valid file name pattern.</li>
 *   <li>Failure when the file name pattern is missing.</li>
 *   <li>Failure when the parent appender is in prudent mode.</li>
 *   <li>Adjustment of {@code maxIndex} when it is lower than {@code minIndex}.</li>
 *   <li>Adjustment of {@code maxIndex} when the window size exceeds the allowed maximum.</li>
 *   <li>Correct file renaming performed by {@code rollover()} in the non‑compression (NONE) mode.</li>
 * </ul>
 *
 * All objects are created using the public constructors of the library – no
 * mocking of Logback classes is performed, in accordance with the constraints.
 */
public class FixedWindowRollingPolicyTest {

    private File tempDir;
    private TestFileAppender appender;
    private FixedWindowRollingPolicy policy;
    private RecordingStatusManager statusManager;
    private ContextBase context;

    @Before
    public void setUp() throws IOException {
        // create a temporary directory for file operations
        tempDir = new File(System.getProperty("java.io.tmpdir"),
                "fixedWindowTest-" + System.nanoTime());
        assertTrue("Unable to create temp directory", tempDir.mkdirs());

        // a tiny concrete subclass of FileAppender that allows us to control
        // the prudent flag and the file name returned by getParentsRawFileProperty()
        appender = new TestFileAppender();
        appender.setContext(new ContextBase());
        appender.setFile(new File(tempDir, "log.txt").getAbsolutePath());

        // create a simple status manager that records messages
        statusManager = new RecordingStatusManager();

        // Logback context with our custom status manager
        context = new ContextBase();
        context.setStatusManager(statusManager);

        // policy under test
        policy = new FixedWindowRollingPolicy();
        policy.setContext(context);
        policy.setParent(appender);
    }

    @After
    public void tearDown() {
        deleteRecursively(tempDir);
    }

    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /**
     * Helper method to create an empty file inside the temporary directory.
     */
    private File createFile(String name) throws IOException {
        File f = new File(tempDir, name);
        assertTrue("Failed to create file " + f.getAbsolutePath(), f.createNewFile());
        return f;
    }

    /**
     * Verify that a correctly configured policy starts without throwing
     * and reports {@code isStarted()} == true.
     */
    @Test
    public void testStartSuccess() {
        // pattern contains an integer token (%i)
        policy.setFileNamePattern("log.%i.txt");
        policy.start();

        assertTrue("Policy should be started", policy.isStarted());
        assertEquals("Compression mode should be NONE by default",
                CompressionMode.NONE, policy.getCompressionMode());

        // no error status should have been recorded
        assertTrue("No error status expected",
                statusManager.errors.isEmpty());
    }

    /**
     * Verify that start() fails with an IllegalStateException when the
     * FileNamePattern property has not been set.
     */
    @Test
    public void testStartFailsWhenFileNamePatternMissing() {
        // Do NOT call setFileNamePattern()
        try {
            policy.start();
            fail("Expected IllegalStateException because fileNamePatternStr is null");
        } catch (IllegalStateException ise) {
            // expected
            assertTrue(ise.getMessage().contains(FixedWindowRollingPolicy.FNP_NOT_SET));
        }

        // an error status should have been recorded
        assertFalse("Error status expected", statusManager.errors.isEmpty());
    }

    /**
     * Verify that start() fails when the parent appender is in prudent mode.
     */
    @Test
    public void testStartFailsWhenParentPrudent() {
        appender.setPrudent(true); // make the parent prudent
        policy.setFileNamePattern("log.%i.txt");

        try {
            policy.start();
            fail("Expected IllegalStateException because prudent mode is not supported");
        } catch (IllegalStateException ise) {
            // expected
            assertTrue(ise.getMessage().contains("Prudent mode is not supported"));
        }

        // an error status should have been recorded
        assertFalse("Error status expected", statusManager.errors.isEmpty());
    }

    /**
     * Verify that when {@code maxIndex < minIndex} the policy adjusts
     * {@code maxIndex} to be equal to {@code minIndex} and logs a warning.
     */
    @Test
    public void testMaxIndexAdjustedWhenLessThanMinIndex() {
        policy.setFileNamePattern("log.%i.txt");
        policy.setMinIndex(5);
        policy.setMaxIndex(2); // invalid configuration

        policy.start();

        assertEquals("maxIndex should have been adjusted to minIndex",
                policy.getMinIndex(), policy.getMaxIndex());

        // a warning status should have been recorded
        assertFalse("Warning status expected", statusManager.warnings.isEmpty());
    }

    /**
     * Verify that when the window size exceeds {@code MAX_WINDOW_SIZE}
     * the policy reduces {@code maxIndex} accordingly and logs a warning.
     */
    @Test
    public void testMaxIndexAdjustedWhenWindowTooLarge() {
        policy.setFileNamePattern("log.%i.txt");
        policy.setMinIndex(1);
        policy.setMaxIndex(50); // far larger than the default max window size (20)

        policy.start();

        int expectedMax = policy.getMinIndex() + 20; // MAX_WINDOW_SIZE = 20
        assertEquals("maxIndex should be reduced to minIndex + MAX_WINDOW_SIZE",
                expectedMax, policy.getMaxIndex());

        // a warning status should have been recorded
        assertFalse("Warning status expected", statusManager.warnings.isEmpty());
    }

    /**
     * Test the {@code rollover()} method in the NONE compression mode.
     * The test creates an active log file and one previously rolled file,
     * then verifies that files are renamed according to the fixed‑window
     * algorithm.
     */
    @Test
    public void testRolloverRenamesFilesCorrectly() throws Exception {
        // configure the policy
        policy.setFileNamePattern("log.%i.txt");
        policy.setMinIndex(1);
        policy.setMaxIndex(3);
        policy.start();

        // create files:
        //   log.txt          -> the active file (parent)
        //   log.1.txt        -> previously rolled file
        //   log.2.txt        -> should be deleted by rollover (does not exist)
        File active = createFile("log.txt");
        File rolled1 = createFile("log.1.txt");
        // ensure there is no log.2.txt or log.3.txt at start
        File rolled2 = new File(tempDir, "log.2.txt");
        File rolled3 = new File(tempDir, "log.3.txt");
        assertFalse(rolled2.exists());
        assertFalse(rolled3.exists());

        // perform rollover
        policy.rollover();

        // Expected outcome:
        //   log.3.txt does not exist (was never there)
        //   log.2.txt exists (renamed from log.1.txt)
        //   log.1.txt exists (renamed from log.txt)
        //   log.txt no longer exists (active file has been moved)
        assertFalse("Active file should be renamed", active.exists());
        assertTrue("log.1.txt should contain the former active file",
                new File(tempDir, "log.1.txt").exists());
        assertTrue("log.2.txt should contain the former rolled1 file",
                new File(tempDir, "log.2.txt").exists());
        assertFalse("log.3.txt should not exist (no file to delete)", rolled3.exists());
    }

    /**
     * Minimal concrete subclass of {@link FileAppender} that allows us to
     * control the prudent flag and expose the raw file property.
     */
    private static class TestFileAppender extends FileAppender<Object> implements ContextAware {

        private boolean prudent = false;

        @Override
        public boolean isParentPrudent() {
            return prudent;
        }

        public void setPrudent(boolean prudent) {
            this.prudent = prudent;
        }

        // The parent file property is stored by the base class; we expose it
        // via the getter defined in {@link RollingPolicyBase}.
        @Override
        public String getParentsRawFileProperty() {
            // The FileAppender stores the file name in the 'file' field (inherited).
            // We reuse the public getFile() method (available in the real class).
            return super.getFile();
        }

        // No‑op implementations for the abstract methods of OutputStreamAppender
        @Override
        public void start() {
            // do nothing
        }

        @Override
        public void stop() {
            // do nothing
        }

        @Override
        public boolean isStarted() {
            return true;
        }
    }

    /**
     * Simple {@link StatusManager} implementation that records messages
     * for later assertions.
     */
    private static class RecordingStatusManager implements StatusManager {

        final List<Status> errors = new ArrayList<>();
        final List<Status> warnings = new ArrayList<>();
        final List<Status> infos = new ArrayList<>();

        @Override
        public void add(Status status) {
            // Not used directly in the test suite
        }

        @Override
        public void add(Status status, int i) {
            // Not used
        }

        @Override
        public void addInfo(String msg) {
            infos.add(new SimpleStatus(msg));
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            infos.add(new SimpleStatus(msg, ex));
        }

        @Override
        public void addWarn(String msg) {
            warnings.add(new SimpleStatus(msg));
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warnings.add(new SimpleStatus(msg, ex));
        }

        @Override
        public void addError(String msg) {
            errors.add(new SimpleStatus(msg));
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.add(new SimpleStatus(msg, ex));
        }

        // The remaining methods are not needed for the tests
        @Override public void addInfo(Status status) {}
        @Override public void addWarn(Status status) {}
        @Override public void addError(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public int getCount() { return 0; }
        @Override public List<Status> getCopyOfStatusList() { return null; }
        @Override public List<Status> getLevelBelow(int i) { return null; }
        @Override public List<Status> getLevelBelow(int i, int j) { return null; }
        @Override public List<Status> getLevelAt(int i) { return null; }
        @Override public List<Status> getLevelAt(int i, int j) { return null; }
        @Override public List<Status> getLevelOrHigher(int i) { return null; }
        @Override public List<Status> getLevelOrHigher(int i, int j) { return null; }
        @Override public List<Status> getLevelOrLower(int i) { return null; }
        @Override public List<Status> getLevelOrLower(int i, int j) { return null; }
        @Override public void clear() {}
        @Override public void onReset(StatusManager sm) {}

        private static class SimpleStatus implements Status {
            private final String message;
            private final Throwable throwable;

            SimpleStatus(String message) {
                this(message, null);
            }

            SimpleStatus(String message, Throwable throwable) {
                this.message = message;
                this.throwable = throwable;
            }

            @Override public int getLevel() { return 0; }
            @Override public String getMessage() { return message; }
            @Override public Throwable getThrowable() { return throwable; }
            @Override public long getOrigin() { return 0; }
            @Override public long getDate() { return 0; }
            @Override public void setOrigin(long origin) {}
            @Override public void setDate(long date) {}
            @Override public void setOrigin(Object origin) {}
            @Override public Object getOriginObject() { return null; }
        }
    }
}
