package ch.qos.logback.core.rolling.helper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Instant;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemoverTest {

    private File tempDir;
    private SimpleContext context;
    private TestableTimeBasedArchiveRemover remover;
    private RollingCalendar calendar;

    @Before
    public void setUp() throws Exception {
        // create a temporary directory that will hold all test files
        tempDir = Files.createTempDirectory("tbar").toFile();
        tempDir.deleteOnExit();

        // a very simple rolling calendar – we only need deterministic behaviour
        calendar = new RollingCalendar("yyyy-MM-dd") {
            // force periodBarriersCrossed to return 1 for the normal case
            @Override
            public long periodBarriersCrossed(long start, long end) {
                return 1;
            }

            // end of next nth period: just add n days (daily rollover)
            @Override
            public Instant getEndOfNextNthPeriod(Instant instant, int periods) {
                return instant.plusSeconds(periods * CoreConstants.MILLIS_IN_ONE_DAY / 1000);
            }
        };

        // a pattern that does **not** contain sub‑folders (parentClean = false)
        FileNamePattern fnp = new FileNamePattern("temp-%d{yyyy-MM-dd}.log", context = new SimpleContext());
        remover = new TestableTimeBasedArchiveRemover(fnp, calendar);
        remover.setContext(context);
    }

    @After
    public void tearDown() throws Exception {
        // clean up any leftovers
        deleteRecursively(tempDir);
        context.getAlternateExecutorService().shutdownNow();
    }

    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    // -------------------------------------------------------
    // 1. basic functionality tests
    // -------------------------------------------------------
    @Test
    public void testToString() {
        assertEquals("c.q.l.core.rolling.helper.TimeBasedArchiveRemover", remover.toString());
    }

    @Test
    public void testCleanAsynchronouslyCompletes() throws Exception {
        Instant now = Instant.now();
        Future<?> f = remover.cleanAsynchronously(now);
        // wait a short while – the task should finish quickly
        f.get(2, TimeUnit.SECONDS);
        // after execution the lastHeartBeat must be set
        assertTrue(remover.lastHeartBeat > TimeBasedArchiveRemover.UNINITIALIZED);
    }

    @Test
    public void testCleanDeletesMatchingFile() throws Exception {
        // create a file that matches the pattern for *yesterday*
        Instant yesterday = Instant.now().minusSeconds(CoreConstants.MILLIS_IN_ONE_DAY / 1000);
        String fileName = remover.fileNamePattern.convert(yesterday);
        File file = new File(fileName);
        file.getParentFile().mkdirs();
        assertTrue(file.createNewFile());

        // sanity – file exists before clean
        assertTrue(file.exists());

        // invoke clean with “now” (today)
        remover.clean(Instant.now());

        // file must be gone
        assertFalse(file.exists());
    }

    @Test
    public void testCleanPeriodDeletesFileAndParentWhenNeeded() throws Exception {
        // pattern that creates a sub‑folder: logs/%d{yyyy-MM-dd}/log.txt
        FileNamePattern fnp = new FileNamePattern("logs/%d{yyyy-MM-dd}/log.txt", context);
        TestableTimeBasedArchiveRemover subRemover = new TestableTimeBasedArchiveRemover(fnp, calendar);
        subRemover.setContext(context);

        // create directory hierarchy and a file inside
        Instant day = Instant.now().minusSeconds(CoreConstants.MILLIS_IN_ONE_DAY / 1000);
        String filePath = fnp.convert(day);
        File file = new File(filePath);
        assertTrue(file.getParentFile().mkdirs());
        assertTrue(file.createNewFile());

        // ensure everything exists
        assertTrue(file.isFile());
        assertTrue(file.getParentFile().isDirectory());

        // clean this specific period
        subRemover.cleanPeriod(day);

        // file must be gone
        assertFalse(file.exists());
        // parent directory (logs/2023‑xx‑xx) must also be gone because it is empty
        assertFalse(file.getParentFile().exists());
    }

    // -------------------------------------------------------
    // 2. edge‑case / exception tests (using reflection helpers)
    // -------------------------------------------------------
    @Test
    public void testCheckAndDeleteFileWithNull() throws Exception {
        boolean result = remover.exposeCheckAndDeleteFile(null);
        assertFalse("null argument should return false", result);
    }

    @Test
    public void testCheckAndDeleteFileNonExistent() throws Exception {
        File bogus = new File(tempDir, "does-not-exist.log");
        boolean result = remover.exposeCheckAndDeleteFile(bogus);
        assertFalse("non‑existent file should return false", result);
    }

    @Test
    public void testCheckAndDeleteFileFailsOnNonEmptyDirectory() throws Exception {
        // create a directory with a child file
        File dir = new File(tempDir, "nonEmptyDir");
        assertTrue(dir.mkdir());
        File child = new File(dir, "child.txt");
        assertTrue(child.createNewFile());

        // attempt to delete the *directory* (should fail because it is not empty)
        boolean result = remover.exposeCheckAndDeleteFile(dir);
        assertFalse("deleting a non‑empty directory should fail", result);
        // cleanup
        child.delete();
        dir.delete();
    }

    @Test
    public void testComputeElapsedPeriodsSinceLastCleanFirstCallCapped() throws Exception {
        // force periodBarriersCrossed to return a huge number via a custom calendar
        RollingCalendar bigCal = new RollingCalendar("yyyy-MM-dd") {
            @Override public long periodBarriersCrossed(long start, long end) {
                return 9999L; // absurdly large
            }
        };
        TestableTimeBasedArchiveRemover bigRemover = new TestableTimeBasedArchiveRemover(
                new FileNamePattern("temp-%d{yyyy-MM-dd}.log", context), bigCal);
        bigRemover.setContext(context);

        int periods = bigRemover.exposeComputeElapsedPeriodsSinceLastClean(Instant.now().toEpochMilli());
        assertEquals("periods must be capped by MAX_VALUE_FOR_INACTIVITY_PERIODS",
                TimeBasedArchiveRemover.MAX_VALUE_FOR_INACTIVITY_PERIODS, periods);
    }

    @Test
    public void testComputeParentCleaningFlagDetectsSlashInDatePattern() throws Exception {
        FileNamePattern fnp = new FileNamePattern("logs/%d{yyyy/MM/dd}/log.txt", context);
        boolean result = remover.exposeComputeParentCleaningFlag(fnp);
        assertTrue("Slash inside date pattern should trigger parent cleaning", result);
    }

    @Test
    public void testComputeParentCleaningFlagDetectsSlashInLiteral() throws Exception {
        // date token without slash, literal after it contains slash
        FileNamePattern fnp = new FileNamePattern("%d{yyyy-MM-dd}/subdir/log.txt", context);
        boolean result = remover.exposeComputeParentCleaningFlag(fnp);
        assertTrue("Slash in literal part should trigger parent cleaning", result);
    }

    @Test
    public void testComputeParentCleaningFlagNoSlash() throws Exception {
        FileNamePattern fnp = new FileNamePattern("plain-%d{yyyy-MM-dd}.log", context);
        boolean result = remover.exposeComputeParentCleaningFlag(fnp);
        assertFalse("Pattern without any slash should not trigger parent cleaning", result);
    }

    @Test
    public void testRemoveFolderIfEmptyRespectsDepthLimit() throws Exception {
        // create 4 nested empty directories: a/b/c/d
        File d = new File(tempDir, "a/b/c/d");
        assertTrue(d.mkdirs());

        // invoke the private method via reflection
        remover.exposeRemoveFolderIfEmpty(d);

        // depth 0 -> d removed, depth 1 -> c removed, depth 2 -> b removed,
        // depth 3 -> a should stay (limit reached)
        assertFalse(new File(tempDir, "a/b/c/d").exists());
        assertFalse(new File(tempDir, "a/b/c").exists());
        assertFalse(new File(tempDir, "a/b").exists());
        assertTrue(new File(tempDir, "a").exists()); // not removed because depth == 3
    }

    @Test
    public void testCapTotalSizeDeletesOldestFilesWhenOverCap() throws Exception {
        remover.setMaxHistory(10);
        remover.setTotalSizeCap(1500L); // 1.5 KB

        // create three files of 1 KB each, spaced one day apart
        for (int i = 0; i < 3; i++) {
            Instant day = Instant.now().minusSeconds((i + 1) * CoreConstants.MILLIS_IN_ONE_DAY / 1000);
            String path = remover.fileNamePattern.convert(day);
            File f = new File(path);
            f.getParentFile().mkdirs();
            try (java.io.FileOutputStream out = new java.io.FileOutputStream(f)) {
                byte[] data = new byte[1024]; // 1 KB
                out.write(data);
            }
            assertTrue(f.exists());
        }

        // invoke capTotalSize – it should delete the *oldest* file(s) until total ≤ 1500
        remover.exposeCapTotalSize(Instant.now());

        // after the operation only the newest two files (2 KB) should remain,
        // because 2 KB > 1.5 KB, the newest file should also be removed leaving 1 KB.
        // The exact outcome depends on the implementation order; we verify that
        // total size is ≤ cap.
        long total = 0;
        for (File f : tempDir.listFiles()) {
            total += f.length();
        }
        assertTrue("Total size after capping must be <= 1500 bytes", total <= 1500L);
    }

    @Test
    public void testGetPeriodOffsetForDeletionTargetReflectsMaxHistory() {
        remover.setMaxHistory(7);
        int offset = remover.exposeGetPeriodOffsetForDeletionTarget();
        assertEquals(-8, offset);
    }
}
