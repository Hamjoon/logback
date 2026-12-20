package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.FileSize;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Instant;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemoverTest {

    private File tempDir;
    private ContextBase context;
    private RollingCalendar rollingCalendar;

    @Before
    public void setUp() throws IOException {
        // a temporary directory that will be used for all tests
        tempDir = Files.createTempDirectory("tbar-test").toFile();
        context = new ContextBase();
        // a daily rolling calendar – the pattern must match the one used in the FileNamePattern
        rollingCalendar = new RollingCalendar("yyyy-MM-dd");
    }

    @After
    public void tearDown() {
        deleteRecursively(tempDir);
        context.stop();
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
     * Helper that creates a file that matches the supplied pattern for the given instant.
     */
    private File createFileForInstant(FileNamePattern fnp, Instant instant) throws IOException {
        String name = fnp.convert(instant);
        File file = new File(name);
        File parent = file.getParentFile();
        if (parent != null) {
            assertTrue("could not create parent directories", parent.mkdirs() || parent.isDirectory());
        }
        assertTrue("could not create file " + file, file.createNewFile());
        return file;
    }

    @Test
    public void testComputeParentCleaningFlag_WithSlashInPattern() {
        FileNamePattern fnp = new FileNamePattern("logs/%d{yyyy-MM-dd}/log.txt", context);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rollingCalendar);
        assertTrue("parentClean should be true when pattern contains '/'", remover.parentClean);
    }

    @Test
    public void testComputeParentCleaningFlag_WithSlashInLiteral() {
        // the slash is after the date token, inside a literal part
        FileNamePattern fnp = new FileNamePattern("%d{yyyy-MM-dd}log/sub.txt", context);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rollingCalendar);
        assertTrue("parentClean should be true when literal part contains '/'", remover.parentClean);
    }

    @Test
    public void testComputeParentCleaningFlag_NoSlash() {
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rollingCalendar);
        assertFalse("parentClean should be false when pattern has no '/'", remover.parentClean);
    }

    @Test
    public void testCleanPeriod_DeletesFileAndParentWhenParentCleanIsTrue() throws Exception {
        // pattern that creates a sub‑folder
        FileNamePattern fnp = new FileNamePattern(tempDir.getAbsolutePath() + "/logs/%d{yyyy-MM-dd}/log.txt", context);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rollingCalendar);
        remover.setMaxHistory(0); // not relevant for this test

        Instant instant = Instant.now().minusSeconds(86400); // yesterday
        File file = createFileForInstant(fnp, instant);
        assertTrue("file must exist before cleaning", file.exists());

        // invoke cleanPeriod directly
        remover.cleanPeriod(instant);

        assertFalse("file must be deleted", file.exists());

        // parent directory (logs/<date>) must also be gone because it is empty
        File parentDir = file.getParentFile();
        assertFalse("parent dir must be removed", parentDir.exists());

        // the top‑level 'logs' directory should also be removed (depth 1)
        File logsDir = parentDir.getParentFile();
        assertFalse("logs dir must be removed", logsDir.exists());
    }

    @Test
    public void testCleanPeriod_DeletesFileOnlyWhenParentCleanIsFalse() throws Exception {
        FileNamePattern fnp = new FileNamePattern(tempDir.getAbsolutePath() + "/log-%d{yyyy-MM-dd}.txt", context);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rollingCalendar);
        remover.setMaxHistory(0);

        Instant instant = Instant.now().minusSeconds(86400);
        File file = createFileForInstant(fnp, instant);
        assertTrue(file.exists());

        remover.cleanPeriod(instant);

        assertFalse("file must be deleted", file.exists());

        // parent directory is the temporary directory itself – it must stay
        assertTrue("temp directory must stay", tempDir.exists());
    }

    @Test
    public void testCapTotalSize_DeletesFilesWhenSizeCapExceeded() throws Exception {
        // simple pattern without sub‑folders
        FileNamePattern fnp = new FileNamePattern(tempDir.getAbsolutePath() + "/log-%d{yyyy-MM-dd}.txt", context);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rollingCalendar);
        remover.setMaxHistory(2);
        remover.setTotalSizeCap(250L); // 250 bytes

        // create two files: one 200 bytes, another 300 bytes
        Instant now = Instant.now();
        Instant yesterday = now.minusSeconds(86400);

        File file1 = createFileForInstant(fnp, now);
        File file2 = createFileForInstant(fnp, yesterday);

        // write dummy data
        writeBytes(file1, 200);
        writeBytes(file2, 300);

        assertEquals(200, file1.length());
        assertEquals(300, file2.length());

        remover.capTotalSize(now);

        // the larger file (file2) should have been deleted
        assertTrue("file1 must stay", file1.exists());
        assertFalse("file2 must be deleted", file2.exists());
    }

    private void writeBytes(File file, int size) throws IOException {
        byte[] data = new byte[size];
        Files.write(file.toPath(), data);
    }

    @Test
    public void testRemoveFolderIfEmpty_StopsAtDepthThree() throws IOException {
        // build a 4‑level directory tree: a/b/c/d (all empty)
        File dirA = new File(tempDir, "a");
        File dirB = new File(dirA, "b");
        File dirC = new File(dirB, "c");
        File dirD = new File(dirC, "d");
        assertTrue(dirD.mkdirs());

        // sanity check
        assertTrue(dirD.isDirectory());

        // use a pattern that does NOT require parent cleaning – we just need the remover instance
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rollingCalendar);

        // invoke the public helper (which delegates to the private depth‑aware method)
        remover.removeFolderIfEmpty(dirD);

        // depth 0 -> d removed, depth 1 -> c removed, depth 2 -> b removed, depth 3 stop => a stays
        assertFalse("d should be removed", dirD.exists());
        assertFalse("c should be removed", dirC.exists());
        assertFalse("b should be removed", dirB.exists());
        assertTrue("a should remain (depth limit)", dirA.exists());
    }

    @Test
    public void testComputeElapsedPeriodsSinceLastClean_FirstRunInitialisesLastHeartBeat() {
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rollingCalendar);

        long now = Instant.now().toEpochMilli();
        int periods = remover.computeElapsedPeriodsSinceLastClean(now);
        // periods should be >=0 and <= MAX_VALUE_FOR_INACTIVITY_PERIODS
        assertTrue("periods should be non‑negative", periods >= 0);
        assertTrue("periods should not exceed max allowed", periods <= TimeBasedArchiveRemover.MAX_VALUE_FOR_INACTIVITY_PERIODS);
        // after the call lastHeartBeat must be updated
        assertEquals("lastHeartBeat must be set", now, remover.lastHeartBeat);
    }

    @Test
    public void testArchiveRemoverRunnable_ExecutesCleanAndCapTotalSize() throws Exception {
        // pattern without sub‑folders
        FileNamePattern fnp = new FileNamePattern(tempDir.getAbsolutePath() + "/log-%d{yyyy-MM-dd}.txt", context);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rollingCalendar);
        remover.setContext(context);
        remover.setMaxHistory(1);
        remover.setTotalSizeCap(100L); // tiny cap to force deletion

        // create one file that will be older than the period we will clean
        Instant now = Instant.now();
        Instant yesterday = now.minusSeconds(86400);
        File oldFile = createFileForInstant(fnp, yesterday);
        writeBytes(oldFile, 150); // larger than cap

        // ensure the file exists before the runnable runs
        assertTrue(oldFile.exists());

        // run the runnable directly
        TimeBasedArchiveRemover.ArchiveRemoverRunnable runnable = remover.new ArchiveRemoverRunnable(now);
        runnable.run();

        // after execution the old file must have been removed by capTotalSize()
        assertFalse("file must be removed by capTotalSize", oldFile.exists());
    }

    @Test
    public void testCleanAsynchronously_ReturnsFutureAndExecutes() throws Exception {
        // pattern that creates a simple file
        FileNamePattern fnp = new FileNamePattern(tempDir.getAbsolutePath() + "/log-%d{yyyy-MM-dd}.txt", context);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rollingCalendar);
        remover.setContext(context);
        remover.setMaxHistory(0);
        remover.setTotalSizeCap(TimeBasedArchiveRemover.UNBOUNDED_TOTAL_SIZE_CAP); // no size cap

        Instant now = Instant.now();
        Instant yesterday = now.minusSeconds(86400);
        File file = createFileForInstant(fnp, yesterday);
        assertTrue(file.exists());

        // invoke asynchronous clean
        Future<?> future = remover.cleanAsynchronously(now);
        // wait for completion
        future.get(5, TimeUnit.SECONDS);

        // file should have been deleted by the asynchronous clean
        assertFalse("file must be deleted by async clean", file.exists());
    }
}
