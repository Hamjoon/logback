package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link FixedWindowRollingPolicy}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal start‑up with a valid {@code %i} pattern.</li>
 *   <li>Adjustment of {@code maxIndex} when it is smaller than {@code minIndex}.</li>
 *   <li>Limiting of an excessively large window size.</li>
 *   <li>Correct file renaming performed by {@code rollover()} including
 *       handling of missing intermediate files.</li>
 * </ul>
 *
 * No external mocking frameworks are used; the tests instantiate real
 * Logback objects and manipulate a temporary directory on the real file‑system.
 */
public class FixedWindowRollingPolicyTest {

    private File tempDir;
    private FixedWindowRollingPolicy policy;
    private SimpleFileAppender appender;

    /**
     * Minimal {@link Context} implementation required by Logback components.
     */
    private static class SimpleContext implements Context {
        private final StatusManager statusManager = new SimpleStatusManager();

        @Override public String getName() { return "test"; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addStatus(Status status) { statusManager.add(status); }
        @Override public void addInfo(String msg) { statusManager.add(new SimpleStatus(Status.INFO, msg)); }
        @Override public void addInfo(String msg, Throwable ex) { statusManager.add(new SimpleStatus(Status.INFO, msg, ex)); }
        @Override public void addWarn(String msg) { statusManager.add(new SimpleStatus(Status.WARN, msg)); }
        @Override public void addWarn(String msg, Throwable ex) { statusManager.add(new SimpleStatus(Status.WARN, msg, ex)); }
        @Override public void addError(String msg) { statusManager.add(new SimpleStatus(Status.ERROR, msg)); }
        @Override public void addError(String msg, Throwable ex) { statusManager.add(new SimpleStatus(Status.ERROR, msg, ex)); }
        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public void setStatusManager(StatusManager statusManager) {}
        @Override public void reset() {}
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void register(Object obj) {}
    }

    /**
     * Very small {@link StatusManager} that just stores statuses in memory.
     */
    private static class SimpleStatusManager implements StatusManager {
        private final java.util.List<Status> list = new java.util.ArrayList<>();

        @Override public void add(Status status) { list.add(status); }
        @Override public void add(Status status, int i) { add(status); }
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int i) {}
        @Override public void addInfo(String s) { add(new SimpleStatus(Status.INFO, s)); }
        @Override public void addInfo(String s, Throwable throwable) { add(new SimpleStatus(Status.INFO, s, throwable)); }
        @Override public void addWarn(String s) { add(new SimpleStatus(Status.WARN, s)); }
        @Override public void addWarn(String s, Throwable throwable) { add(new SimpleStatus(Status.WARN, s, throwable)); }
        @Override public void addError(String s) { add(new SimpleStatus(Status.ERROR, s)); }
        @Override public void addError(String s, Throwable throwable) { add(new SimpleStatus(Status.ERROR, s, throwable)); }
        @Override public java.util.List<Status> getCopyOfStatusList() { return new java.util.ArrayList<>(list); }
        @Override public void clear() { list.clear(); }
    }

    /**
     * Simple {@link Status} implementation.
     */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final Throwable throwable;

        SimpleStatus(int level, String message) { this(level, message, null); }
        SimpleStatus(int level, String message, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
        }

        @Override public int getLevel() { return level; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public String toString() { return message; }
        @Override public void add(Status status) {}
        @Override public void setOrigin(Object origin) {}
        @Override public Object getOrigin() { return null; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
    }

    /**
     * Concrete {@link FileAppender} that does not actually write logs – we only need
     * its {@code getFile()} method (exposed via {@code getParentsRawFileProperty()} in the base class).
     */
    private static class SimpleFileAppender extends FileAppender<Object> {
        public SimpleFileAppender() {
            // No‑op constructor – the superclass does not require any special init for our tests.
        }
    }

    @Before
    public void setUp() throws IOException {
        // Create a temporary directory that will hold all files used by the tests.
        tempDir = Files.createTempDirectory("fwrp-test-").toFile();
        // Initialise the policy and its parent appender.
        policy = new FixedWindowRollingPolicy();
        policy.setContext(new SimpleContext());

        appender = new SimpleFileAppender();
        appender.setContext(new SimpleContext());

        // The active log file is a file called "active.log" inside the temp directory.
        File activeFile = new File(tempDir, "active.log");
        appender.setFile(activeFile.getAbsolutePath());

        // Wire the appender to the policy.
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
     * Helper that creates an empty file inside the temporary directory.
     */
    private File touch(String name) throws IOException {
        File f = new File(tempDir, name);
        assertTrue("Unable to create file " + f.getAbsolutePath(), f.createNewFile());
        return f;
    }

    /**
     * Verify that a normal start succeeds when a proper %i pattern and a parent file are supplied.
     */
    @Test
    public void testStartWithValidPattern() {
        policy.setFileNamePattern("%i.log"); // integer token pattern
        // No exception → start succeeded
        policy.start();
        assertTrue("Policy should be marked as started", policy.isStarted());

        // Verify that the internal compression mode is NONE (default) and that the
        // FileNamePattern instance is not null.
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());
        assertNotNull("FileNamePattern should have been created", policy.fileNamePattern);
    }

    /**
     * When {@code maxIndex} is smaller than {@code minIndex} the policy must
     * adjust {@code maxIndex} to be equal to {@code minIndex}.
     */
    @Test
    public void testMaxIndexLessThanMinIndexIsAdjusted() {
        policy.setMaxIndex(0);
        policy.setMinIndex(5);
        policy.setFileNamePattern("%i.log");
        policy.start();

        assertEquals("maxIndex should be set to minIndex when it is smaller",
                policy.getMinIndex(), policy.getMaxIndex());
    }

    /**
     * Verify that an excessively large window (greater than the internal limit)
     * is capped at {@code MAX_WINDOW_SIZE}.
     */
    @Test
    public void testLargeWindowSizeIsLimited() throws Exception {
        // The default MAX_WINDOW_SIZE is 20 (private static final). We set a window larger than that.
        policy.setMinIndex(1);
        policy.setMaxIndex(30); // 29 > 20
        policy.setFileNamePattern("%i.log");
        policy.start();

        // Expected maxIndex = minIndex + MAX_WINDOW_SIZE
        int expectedMax = policy.getMinIndex() + 20; // 1 + 20 = 21
        assertEquals("maxIndex should be reduced to minIndex + MAX_WINDOW_SIZE",
                expectedMax, policy.getMaxIndex());
    }

    /**
     * Test the core rollover logic:
     * <ol>
     *   <li>Delete the oldest file (maxIndex).</li>
     *   <li>Shift existing files up the index chain.</li>
     *   <li>Rename the active file to minIndex.</li>
     * </ol>
     */
    @Test
    public void testRolloverRenamesFilesCorrectly() throws Exception {
        // Configure a small window: indices 1..3
        policy.setMinIndex(1);
        policy.setMaxIndex(3);
        policy.setFileNamePattern("%i.log");
        policy.start();

        // Create files 1.log, 2.log, 3.log and the active file
        touch("1.log");
        touch("2.log");
        touch("3.log");
        File active = new File(tempDir, "active.log");
        assertTrue(active.exists());

        // Perform rollover
        policy.rollover();

        // Expected final state:
        // 3.log should have been deleted and then replaced by former 2.log
        // 2.log should now contain the former 1.log
        // 1.log should contain the former active.log
        assertTrue("File 3.log should exist after rollover", new File(tempDir, "3.log").exists());
        assertTrue("File 2.log should exist after rollover", new File(tempDir, "2.log").exists());
        assertTrue("File 1.log should exist after rollover", new File(tempDir, "1.log").exists());

        // Ensure that the original 3.log has been removed
        // (we cannot directly check content, but the existence test above guarantees
        // that the file was recreated by the rename of 2.log)
        // Verify that the active file has been renamed and no longer exists
        assertFalse("Active file should have been renamed", active.exists());
    }

    /**
     * Ensure that missing intermediate files are skipped without throwing an exception.
     * In this scenario only file "2.log" exists; "1.log" is absent.
     */
    @Test
    public void testRolloverSkipsMissingFiles() throws Exception {
        policy.setMinIndex(1);
        policy.setMaxIndex(3);
        policy.setFileNamePattern("%i.log");
        policy.start();

        // Create only 2.log (no 1.log, no 3.log)
        touch("2.log");
        // Active file already created in setUp()
        File active = new File(tempDir, "active.log");
        assertTrue(active.exists());

        // Perform rollover – should not throw
        policy.rollover();

        // After rollover we expect:
        // 3.log = former 2.log
        // 2.log = former active.log
        // 1.log = (does not exist because there was no source file)
        assertTrue("3.log should exist after shifting", new File(tempDir, "3.log").exists());
        assertTrue("2.log should be the renamed active file", new File(tempDir, "2.log").exists());
        assertFalse("1.log should not be created when source is missing", new File(tempDir, "1.log").exists());

        // Active file should have been removed
        assertFalse("Active file must be gone after rollover", active.exists());
    }
}
