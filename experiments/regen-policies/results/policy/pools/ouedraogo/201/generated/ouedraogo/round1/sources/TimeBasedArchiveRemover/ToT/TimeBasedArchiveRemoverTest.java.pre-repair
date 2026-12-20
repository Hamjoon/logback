package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.FileSize;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link TimeBasedArchiveRemover}.
 *
 * The tests cover:
 * <ul>
 *   <li>cleanPeriod – deletion of a stale file and optional parent‑directory cleanup</li>
 *   <li>checkAndDeleteFile – handling of null, non‑existent and existent files</li>
 *   <li>capTotalSize – removal of the oldest files when the total size exceeds the configured cap</li>
 *   <li>computeParentCleaningFlag – detection of '/' in the date pattern or in the literal part</li>
 *   <li>removeFolderIfEmpty – recursive removal limited to three directory levels</li>
 *   <li>ArchiveRemoverRunnable – verifies that {@code clean} and {@code capTotalSize} are invoked when a size cap is set</li>
 *   <li>toString – simple sanity check</li>
 * </ul>
 *
 * All objects are created using the public constructors shown in the supplied source.
 * No external mocking framework is used – real temporary files and directories are created
 * on the file system and cleaned up after each test.
 */
public class TimeBasedArchiveRemoverTest {

    /** Minimal {@link Context} implementation – all methods are no‑ops. */
    private static class SimpleContext implements Context {

        @Override public String getName() { return "test"; }
        @Override public void setName(String name) {}
        @Override public StatusManager getStatusManager() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addError(String msg, Throwable ex, int errorCode) {}
        @Override public void addWarn(String msg, Throwable ex, int errorCode) {}
        @Override public void addInfo(String msg, Throwable ex, int errorCode) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void register(Object obj) {}
        @Override public void deregister(Object obj) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }
        @Override public boolean isStopped() { return false; }
        @Override public void reset() {}
        @Override public void addListener(Object listener) {}
        @Override public void removeListener(Object listener) {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
    }

    private SimpleContext context;
    private File tempDir;

    @Before
    public void setUp() throws IOException {
        context = new SimpleContext();
        tempDir = createTempDirectory("tbar-test-");
    }

    @After
    public void tearDown() {
        deleteRecursively(tempDir);
    }

    /** Helper – creates a temporary directory. */
    private static File createTempDirectory(String prefix) throws IOException {
        File dir = File.createTempFile(prefix, "");
        if (!dir.delete()) {
            throw new IOException("Could not delete temp file: " + dir.getAbsolutePath());
        }
        if (!dir.mkdir()) {
            throw new IOException("Could not create temp directory: " + dir.getAbsolutePath());
        }
        return dir;
    }

    /** Helper – deletes a file tree recursively. */
    private static void deleteRecursively(File f) {
        if (f == null || !f.exists()) {
            return;
        }
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /** Helper – writes {@code size} zero bytes to a file (creates the file). */
    private static File createTempFileWithSize(File dir, String name, int size) throws IOException {
        File f = new File(dir, name);
        try (FileOutputStream out = new FileOutputStream(f)) {
            byte[] buffer = new byte[size];
            out.write(buffer);
        }
        return f;
    }

    /**
     * Test that {@code cleanPeriod} deletes the target file and, when the pattern
     * creates sub‑folders, also deletes the (now empty) parent directory.
     */
    @Test
    public void testCleanPeriodDeletesFileAndParentIfEmpty() throws Exception {
        // pattern contains a '/' -> parentClean = true
        String pattern = "subdir/%d{yyyy-MM-dd}.log";
        FileNamePattern fnp = new FileNamePattern(pattern, context);

        // RollingCalendar with a simple daily pattern – the exact value does not matter
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getDefault(), Locale.US);

        // Build the remover
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);
        remover.setContext(context); // ensure ContextAwareBase has a context (not used here)

        // Prepare directory structure: tempDir/subdir/<file>
        File subDir = new File(tempDir, "subdir");
        assertTrue("subdir should be created", subDir.mkdir());
        File targetFile = new File(subDir, "logfile.log");
        assertTrue("target file must exist", targetFile.createNewFile());

        // Override getFilesInPeriod to return our known file regardless of the instant
        TimeBasedArchiveRemover testRemover = new TimeBasedArchiveRemover(fnp, rc) {
            @Override
            protected File[] getFilesInPeriod(Instant instant) {
                return new File[]{ targetFile };
            }
        };
        testRemover.parentClean = true; // force parent cleaning flag
        testRemover.setContext(context);

        // Run cleanPeriod
        testRemover.cleanPeriod(Instant.now());

        // Assertions
        assertFalse("Target file must be deleted", targetFile.exists());
        assertFalse("Parent directory must be removed because it is empty", subDir.exists());
    }

    /**
     * Verify {@code checkAndDeleteFile} behaviour for null, non‑existent and
     * existent files.
     */
    @Test
    public void testCheckAndDeleteFileHandlesVariousInputs() throws Exception {
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                new FileNamePattern("dummy", context),
                new RollingCalendar("yyyy-MM-dd"));
        remover.setContext(context);

        // null
        assertFalse("null file should not be deleted", remover.checkAndDeleteFile(null));

        // non‑existent file
        File nonExistent = new File(tempDir, "doesNotExist.log");
        assertFalse("Non‑existent file should not be deleted", remover.checkAndDeleteFile(nonExistent));

        // existent file
        File existent = createTempFileWithSize(tempDir, "existent.log", 10);
        assertTrue("Existing file should be deleted", remover.checkAndDeleteFile(existent));
        assertFalse("File must be gone after deletion", existent.exists());
    }

    /**
     * Test {@code capTotalSize}. Two files (200 B and 300 B) are present; the cap is
     * 400 B. The algorithm should delete the second file (the one that makes the
     * cumulative size exceed the cap).
     */
    @Test
    public void testCapTotalSizeDeletesWhenOverCap() throws Exception {
        // Create two files of known size
        File f1 = createTempFileWithSize(tempDir, "file1.log", 200);
        File f2 = createTempFileWithSize(tempDir, "file2.log", 300);

        // Pattern that always resolves to the same dummy name – we will override
        // getFilesInPeriod to return both files.
        FileNamePattern fnp = new FileNamePattern("dummy", context);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");

        // Subclass to supply both files for any instant
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc) {
            @Override
            protected File[] getFilesInPeriod(Instant instant) {
                return new File[]{ f1, f2 };
            }
        };
        remover.setContext(context);
        remover.setMaxHistory(10);               // enough history to iterate
        remover.setTotalSizeCap(400L);            // 400 bytes cap

        // Run capTotalSize
        remover.capTotalSize(Instant.now());

        // After capping the total size must be <= 400 bytes.
        // According to the algorithm the second file (f2) should be removed.
        assertTrue("File1 should still exist", f1.exists());
        assertFalse("File2 should have been deleted", f2.exists());
    }

    /**
     * Verify that {@code computeParentCleaningFlag} correctly detects a '/' inside
     * the date pattern as well as inside the literal part that follows the date token.
     */
    @Test
    public void testComputeParentCleaningFlagDetectsSlash() {
        // Pattern with '/' inside the date token part
        FileNamePattern patternWithSlashInDate = new FileNamePattern("logs/%d{yyyy/MM/dd}.log", context);
        TimeBasedArchiveRemover remover1 = new TimeBasedArchiveRemover(patternWithSlashInDate,
                new RollingCalendar("yyyy-MM-dd"));
        assertTrue("Slash inside date token should trigger parent cleaning",
                remover1.computeParentCleaningFlag(patternWithSlashInDate));

        // Pattern with '/' in the literal part after the date token
        FileNamePattern patternWithSlashInLiteral = new FileNamePattern("%d{yyyy-MM-dd}/app.log", context);
        TimeBasedArchiveRemover remover2 = new TimeBasedArchiveRemover(patternWithSlashInLiteral,
                new RollingCalendar("yyyy-MM-dd"));
        assertTrue("Slash in literal part should trigger parent cleaning",
                remover2.computeParentCleaningFlag(patternWithSlashInLiteral));

        // Pattern without any slash
        FileNamePattern patternWithoutSlash = new FileNamePattern("%d{yyyy-MM-dd}-app.log", context);
        TimeBasedArchiveRemover remover3 = new TimeBasedArchiveRemover(patternWithoutSlash,
                new RollingCalendar("yyyy-MM-dd"));
        assertFalse("Pattern without slash must not trigger parent cleaning",
                remover3.computeParentCleaningFlag(patternWithoutSlash));
    }

    /**
     * {@code removeFolderIfEmpty} must delete an empty directory and recurse up to
     * three levels, but no further.
     */
    @Test
    public void testRemoveFolderIfEmptyRecursesUpToThreeLevels() throws IOException {
        // Build a three‑level hierarchy: root/level1/level2/level3
        File level1 = new File(tempDir, "level1");
        File level2 = new File(level1, "level2");
        File level3 = new File(level2, "level3");
        assertTrue(level1.mkdir());
        assertTrue(level2.mkdir());
        assertTrue(level3.mkdir());

        // Create a file inside level3 and then delete it to make all dirs empty
        File innerFile = new File(level3, "inner.txt");
        assertTrue(innerFile.createNewFile());
        assertTrue(innerFile.delete());

        // Use a normal remover (parentClean flag irrelevant here)
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                new FileNamePattern("dummy", context),
                new RollingCalendar("yyyy-MM-dd"));
        remover.setContext(context);

        // Invoke removal on level3
        remover.removeFolderIfEmpty(level3);

        // level3, level2, level1 must be gone (3 levels)
        assertFalse("level3 should be removed", level3.exists());
        assertFalse("level2 should be removed", level2.exists());
        assertFalse("level1 should be removed", level1.exists());

        // The original tempDir must still exist (depth limit)
        assertTrue("Root temp directory must still exist", tempDir.exists());
    }

    /**
     * The inner {@link TimeBasedArchiveRemover.ArchiveRemoverRunnable} should invoke
     * {@code clean} and, when a total‑size cap is configured, also {@code capTotalSize}.
     */
    @Test
    public void testArchiveRemoverRunnableInvokesCleanAndCapWhenSizeCapIsSet() {
        // Subclass to record method invocations
        class RecordingRemover extends TimeBasedArchiveRemover {
            boolean cleanCalled = false;
            boolean capCalled = false;

            RecordingRemover(FileNamePattern fnp, RollingCalendar rc) {
                super(fnp, rc);
            }

            @Override
            public void clean(Instant now) {
                cleanCalled = true;
            }

            @Override
            void capTotalSize(Instant now) {
                capCalled = true;
            }
        }

        RecordingRemover remover = new RecordingRemover(
                new FileNamePattern("dummy", context),
                new RollingCalendar("yyyy-MM-dd"));
        remover.setContext(context);
        remover.setTotalSizeCap(1024L); // any non‑unbounded value

        Instant now = Instant.now();
        TimeBasedArchiveRemover.ArchiveRemoverRunnable runnable = remover.new ArchiveRemoverRunnable(now);
        runnable.run();

        assertTrue("clean() must have been called by the runnable", remover.cleanCalled);
        assertTrue("capTotalSize() must have been called when a size cap is set", remover.capCalled);
    }

    /**
     * Simple sanity check for {@code toString()} – it must return the fully‑qualified
     * class name.
     */
    @Test
    public void testToString() {
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                new FileNamePattern("dummy", context),
                new RollingCalendar("yyyy-MM-dd"));
        assertEquals("c.q.l.core.rolling.helper.TimeBasedArchiveRemover",
                remover.toString());
    }
}
