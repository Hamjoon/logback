package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.FileSize;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.time.Instant;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemoverTest {

    private File tempDir;
    private RollingCalendar rc;
    private FileNamePattern fileNamePattern;
    private TimeBasedArchiveRemover remover;
    private ContextBase context;

    @Before
    public void setUp() throws Exception {
        // create a temporary directory that will hold all test files
        tempDir = Files.createTempDirectory("tbar_test").toFile();
        // simple daily pattern – the RollingCalendar will treat each day as a period
        rc = new RollingCalendar("yyyy-MM-dd");
        // pattern that resolves inside the temporary directory
        String pattern = new File(tempDir, "log-%d{yyyy-MM-dd}.txt").getAbsolutePath();
        context = new ContextBase();
        fileNamePattern = new FileNamePattern(pattern, context);
        remover = new TimeBasedArchiveRemover(fileNamePattern, rc);
        remover.setContext(context);
    }

    @After
    public void tearDown() throws Exception {
        // recursively delete the temp directory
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
     * Helper that creates a file that matches the supplied instant.
     */
    private File createFileForInstant(Instant instant, byte[] content) throws Exception {
        String filename = fileNamePattern.convert(instant);
        File f = new File(filename);
        // ensure parent directories exist
        f.getParentFile().mkdirs();
        try (FileOutputStream fos = new FileOutputStream(f)) {
            fos.write(content);
        }
        return f;
    }

    @Test
    public void testGetFilesInPeriod_returnsFileWhenExists() throws Exception {
        Instant now = Instant.now();
        File f = createFileForInstant(now, "hello".getBytes());

        File[] result = remover.getFilesInPeriod(now);
        assertNotNull(result);
        assertEquals(1, result.length);
        assertEquals(f.getAbsolutePath(), result[0].getAbsolutePath());
    }

    @Test
    public void testGetFilesInPeriod_returnsEmptyWhenFileMissing() {
        Instant now = Instant.now(); // no file created
        File[] result = remover.getFilesInPeriod(now);
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testCleanPeriod_deletesFileAndParentIfEmpty() throws Exception {
        // pattern creates a sub‑folder inside tempDir
        String subPattern = new File(tempDir, "subdir/log-%d{yyyy-MM-dd}.txt").getAbsolutePath();
        FileNamePattern subFnp = new FileNamePattern(subPattern, context);
        TimeBasedArchiveRemover subRemover = new TimeBasedArchiveRemover(subFnp, rc);
        subRemover.setContext(context);
        // parentClean should be true because the pattern contains a '/' character
        assertTrue(subRemover.parentClean);

        Instant now = Instant.now();
        File f = createFileForInstant(now, "data".getBytes());

        // ensure parent dir exists and contains only the file
        File parent = f.getParentFile();
        assertTrue(parent.isDirectory());
        assertEquals(1, parent.listFiles().length);

        subRemover.cleanPeriod(now);

        // file must be gone
        assertFalse(f.exists());
        // parent dir should be removed because it is empty after file deletion
        assertFalse(parent.exists());
    }

    @Test
    public void testComputeParentCleaningFlag_trueWhenSlashInPattern() {
        String patternWithSlash = new File(tempDir, "logs/%d{yyyy/MM/dd}/app.log").getAbsolutePath();
        FileNamePattern fnp = new FileNamePattern(patternWithSlash, context);
        TimeBasedArchiveRemover r = new TimeBasedArchiveRemover(fnp, rc);
        // field is package‑private, accessible from the same package
        assertTrue(r.parentClean);
    }

    @Test
    public void testComputeParentCleaningFlag_falseWhenNoSlash() {
        String patternNoSlash = new File(tempDir, "log-%d{yyyy-MM-dd}.log").getAbsolutePath();
        FileNamePattern fnp = new FileNamePattern(patternNoSlash, context);
        TimeBasedArchiveRemover r = new TimeBasedArchiveRemover(fnp, rc);
        assertFalse(r.parentClean);
    }

    @Test
    public void testRemoveFolderIfEmpty_deletesEmptyHierarchyUpToDepth3() throws Exception {
        // create a 3‑level empty directory tree
        File level1 = new File(tempDir, "lvl1");
        File level2 = new File(level1, "lvl2");
        File level3 = new File(level2, "lvl3");
        assertTrue(level3.mkdirs());

        // sanity check
        assertTrue(level3.isDirectory());
        assertTrue(level2.isDirectory());
        assertTrue(level1.isDirectory());

        // invoke removal on the deepest empty dir
        remover.removeFolderIfEmpty(level3);

        // all three levels should be gone, but tempDir must stay
        assertFalse(level3.exists());
        assertFalse(level2.exists());
        assertFalse(level1.exists());
        assertTrue(tempDir.isDirectory());
    }

    @Test
    public void testCapTotalSize_deletesOldestFilesWhenOverCap() throws Exception {
        remover.setMaxHistory(5);
        // set a tiny cap (10 bytes)
        remover.setTotalSizeCap(10L);

        // create 3 files of size 5, 5, 5 bytes (total 15 > 10)
        Instant now = Instant.now();
        createFileForInstant(now.minusSeconds(86400 * 2), new byte[5]); // older
        createFileForInstant(now.minusSeconds(86400), new byte[5]);     // middle
        createFileForInstant(now, new byte[5]);                       // newest

        // invoke capTotalSize
        remover.capTotalSize(now);

        // After capping, total size should be <=10, meaning at least one oldest file removed
        // Verify that the oldest file is gone, newer ones remain
        File oldest = new File(fileNamePattern.convert(now.minusSeconds(86400 * 2)));
        File middle = new File(fileNamePattern.convert(now.minusSeconds(86400)));
        File newest = new File(fileNamePattern.convert(now));

        assertFalse("Oldest file should have been deleted", oldest.exists());
        assertTrue("Middle file should remain", middle.exists());
        assertTrue("Newest file should remain", newest.exists());
    }

    @Test
    public void testComputeElapsedPeriodsSinceLastClean_firstInvocation() {
        // No previous heartbeat – method should use INACTIVITY_TOLERANCE_IN_MILLIS
        // We'll invoke clean() which internally calls computeElapsedPeriodsSinceLastClean
        Instant now = Instant.now();
        remover.clean(now);
        // After first clean, lastHeartBeat should be set
        assertTrue(remover.lastHeartBeat > 0);
    }

    @Test
    public void testCleanInvokesCleanPeriodForEachElapsedPeriod() throws Exception {
        // Set maxHistory to 0 so getPeriodOffsetForDeletionTarget() == -1
        remover.setMaxHistory(0);

        // Create a file for the period that should be cleaned
        Instant now = Instant.now();
        File f = createFileForInstant(now.minusSeconds(86400), "old".getBytes()); // previous day

        // Simulate that two periods have elapsed by calling clean twice with a gap > 1 day
        remover.clean(now.minusSeconds(86400 * 2)); // first clean (initialization)
        remover.clean(now); // second clean – should delete the file from the previous day

        assertFalse("File from previous day should be deleted", f.exists());
    }

    @Test
    public void testCleanAsynchronouslyExecutesInSeparateThread() throws Exception {
        // create a file that should be removed by the async task
        Instant now = Instant.now();
        File f = createFileForInstant(now.minusSeconds(86400), "async".getBytes());

        // set a small totalSizeCap to force capTotalSize after clean
        remover.setTotalSizeCap(1L); // 1 byte => any file will be over the cap
        remover.setMaxHistory(5);

        Future<?> future = remover.cleanAsynchronously(now);
        // wait for task completion
        future.get(5, TimeUnit.SECONDS);

        // The file should have been deleted by the async runner
        assertFalse("File should be deleted by async clean", f.exists());
    }

    @Test
    public void testToStringReturnsClassName() {
        assertEquals("c.q.l.core.rolling.helper.TimeBasedArchiveRemover", remover.toString());
    }

    @Test
    public void testArchiveRemoverRunnableRunsCleanAndCapWhenCapIsEnabled() throws Exception {
        // Prepare a file that will be removed by capTotalSize
        Instant now = Instant.now();
        File f = createFileForInstant(now, "data".getBytes());

        // Enable size cap
        remover.setTotalSizeCap(1L); // any file >1 byte will be removed
        remover.setMaxHistory(5);

        TimeBasedArchiveRemover.ArchiveRemoverRunnable runnable = remover.new ArchiveRemoverRunnable(now);
        runnable.run();

        // After running, the file must be gone
        assertFalse(f.exists());
    }
}
