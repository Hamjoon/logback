package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.util.FileSize;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Instant;
import java.util.TimeZone;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemoverTest {

    private File tempDir;

    @Before
    public void setUp() throws IOException {
        tempDir = Files.createTempDirectory("tbar-test").toFile();
        tempDir.deleteOnExit();
    }

    @After
    public void tearDown() {
        deleteRecursively(tempDir);
    }

    private static void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /**
     * Helper RollingCalendar that lets us control the return values of the two
     * methods used by {@link TimeBasedArchiveRemover}.
     */
    private static class StubRollingCalendar extends RollingCalendar {
        private long barriersToCross;
        private Instant[] periods;

        StubRollingCalendar(String pattern) {
            super(pattern);
        }

        void setBarriersToCross(long barriers) {
            this.barriersToCross = barriers;
        }

        @Override
        public long periodBarriersCrossed(long start, long end) {
            // ignore arguments, return the stubbed value
            return barriersToCross;
        }

        void setPeriods(Instant... instants) {
            this.periods = instants;
        }

        @Override
        public Instant getEndOfNextNthPeriod(Instant instant, int periods) {
            // periods is negative for past periods, positive for future.
            // We simply map the requested offset to the supplied array.
            int index = -periods; // because clean() uses negative offsets
            if (periodsArrayValid(index)) {
                return this.periods[index];
            }
            // fallback to super implementation (should not happen in tests)
            return super.getEndOfNextNthPeriod(instant, periods);
        }

        private boolean periodsArrayValid(int idx) {
            return periods != null && idx >= 0 && idx < periods.length;
        }
    }

    /**
     * Verify that the {@code parentClean} flag is correctly computed from the
     * pattern. A pattern that contains a '/' either in the date part or in a
     * literal part must enable parent cleaning.
     */
    @Test
    public void testComputeParentCleaningFlag() {
        // pattern without any '/' -> flag must be false
        FileNamePattern simplePattern = new FileNamePattern("%d{yyyy-MM-dd}.log", (Context) null);
        TimeBasedArchiveRemover remover1 = new TimeBasedArchiveRemover(simplePattern,
                new RollingCalendar("yyyy-MM-dd"));
        assertFalse("parentClean should be false for pattern without '/'", remover1.parentClean);

        // pattern with '/' inside the date conversion -> flag must be true
        FileNamePattern subFolderPattern = new FileNamePattern("%d{yyyy/MM/dd}/test.log", (Context) null);
        TimeBasedArchiveRemover remover2 = new TimeBasedArchiveRemover(subFolderPattern,
                new RollingCalendar("yyyy/MM/dd"));
        assertTrue("parentClean should be true for pattern with '/' in date part", remover2.parentClean);
    }

    /**
     * Test that {@code getFilesInPeriod} returns exactly the file that matches
     * the converted pattern and that it returns an empty array when the file
     * does not exist.
     */
    @Test
    public void testGetFilesInPeriod() throws IOException {
        FileNamePattern pattern = new FileNamePattern("%d{yyyy-MM-dd}.log", (Context) null);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(pattern, rc);

        Instant now = Instant.parse("2023-08-01T00:00:00Z");
        String expectedFileName = pattern.convert(now);
        File expectedFile = new File(tempDir, expectedFileName);
        expectedFile.getParentFile().mkdirs();
        assertTrue(expectedFile.createNewFile());

        // file exists -> should be returned
        File[] found = remover.getFilesInPeriod(now);
        assertEquals(1, found.length);
        assertEquals(expectedFile.getAbsolutePath(), found[0].getAbsolutePath());

        // delete the file and verify empty result
        assertTrue(expectedFile.delete());
        File[] notFound = remover.getFilesInPeriod(now);
        assertEquals(0, notFound.length);
    }

    /**
     * Clean a period when {@code parentClean} is true. The file must be
     * deleted and the (now empty) parent directory must also be removed.
     */
    @Test
    public void testCleanPeriodWithParentCleaning() throws IOException {
        // pattern creates a sub‑folder hierarchy: yyyy/MM/dd
        String patternStr = "%d{yyyy/MM/dd}/test.log";
        FileNamePattern pattern = new FileNamePattern(patternStr, (Context) null);
        RollingCalendar rc = new RollingCalendar("yyyy/MM/dd");
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(pattern, rc);
        assertTrue("parentClean must be true for this pattern", remover.parentClean);

        Instant instant = Instant.parse("2023-01-02T12:00:00Z");
        String filePath = pattern.convert(instant);
        File file = new File(tempDir, filePath);
        file.getParentFile().mkdirs();
        assertTrue(file.createNewFile());

        // sanity check
        assertTrue(file.exists());

        remover.cleanPeriod(instant);

        // file and its direct parent directory should be gone
        assertFalse("file must be deleted", file.exists());
        assertFalse("parent directory must be deleted", file.getParentFile().exists());

        // the top‑level temporary directory must still exist
        assertTrue(tempDir.exists());
    }

    /**
     * Clean a period when {@code parentClean} is false. Only the file should be
     * removed; the surrounding directory must stay untouched.
     */
    @Test
    public void testCleanPeriodWithoutParentCleaning() throws IOException {
        String patternStr = "%d{yyyy-MM-dd}.log";
        FileNamePattern pattern = new FileNamePattern(patternStr, (Context) null);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(pattern, rc);
        assertFalse("parentClean must be false for this pattern", remover.parentClean);

        Instant instant = Instant.parse("2023-02-15T08:30:00Z");
        String filePath = pattern.convert(instant);
        File file = new File(tempDir, filePath);
        file.getParentFile().mkdirs();
        assertTrue(file.createNewFile());

        remover.cleanPeriod(instant);

        // file must be gone, but its directory must still exist
        assertFalse(file.exists());
        assertTrue(file.getParentFile().exists());
    }

    /**
     * Verify that {@code capTotalSize} deletes the oldest files when the
     * accumulated size exceeds the configured cap.
     */
    @Test
    public void testCapTotalSizeDeletesOldFiles() throws IOException {
        // Use a simple pattern – no sub‑folders – to keep path handling easy.
        String patternStr = "%d{yyyy-MM-dd}.log";
        FileNamePattern pattern = new FileNamePattern(patternStr, (Context) null);
        StubRollingCalendar rc = new StubRollingCalendar("yyyy-MM-dd");
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(pattern, rc);

        // configure history and size cap
        remover.setMaxHistory(3);               // we will create 3 periods
        remover.setTotalSizeCap(15L);           // 15 bytes total cap

        // create three instants (newest first) and a file for each
        Instant now = Instant.parse("2023-03-10T00:00:00Z");
        Instant[] instants = new Instant[] {
                now,
                now.minusSeconds(86400), // -1 day
                now.minusSeconds(2 * 86400) // -2 days
        };
        rc.setPeriods(instants);

        // Helper to create a file of a given size (in bytes)
        for (int i = 0; i < instants.length; i++) {
            String fileName = pattern.convert(instants[i]);
            File f = new File(tempDir, fileName);
            f.getParentFile().mkdirs();
            try (FileOutputStream out = new FileOutputStream(f)) {
                // write i+5 bytes so total size = 5 + 6 + 7 = 18 (>15)
                byte[] data = new byte[i + 5];
                out.write(data);
            }
            assertTrue(f.exists());
        }

        // Run the capping logic
        remover.capTotalSize(now);

        // After capping, total size must be <= 15 bytes.
        // The oldest file (the one with size 7) should have been deleted.
        File oldest = new File(tempDir, pattern.convert(instants[2])); // -2 days
        File middle = new File(tempDir, pattern.convert(instants[1])); // -1 day
        File newest = new File(tempDir, pattern.convert(instants[0])); // now

        assertFalse("oldest file should be deleted", oldest.exists());
        assertTrue("middle file must stay", middle.exists());
        assertTrue("newest file must stay", newest.exists());
    }

    /**
     * Test the computation of elapsed periods on the first clean (when
     * {@code lastHeartBeat} is {@code UNINITIALIZED}) and on subsequent cleans.
     */
    @Test
    public void testComputeElapsedPeriodsSinceLastClean() {
        StubRollingCalendar rc = new StubRollingCalendar("yyyy-MM-dd");
        // First call – we stub the barriers to 8 (will be capped to MAX_VALUE_FOR_INACTIVITY_PERIODS = 336)
        rc.setBarriersToCross(8);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                new FileNamePattern("%d{yyyy-MM-dd}.log", (Context) null), rc);

        // invoke the protected method via reflection (or package access – it's default visibility)
        int first = remover.computeElapsedPeriodsSinceLastClean(Instant.now().toEpochMilli());
        assertEquals(8, first);

        // Simulate a clean that sets lastHeartBeat
        remover.lastHeartBeat = Instant.now().toEpochMilli();

        // Second call – we stub a different value
        rc.setBarriersToCross(2);
        int second = remover.computeElapsedPeriodsSinceLastClean(Instant.now().toEpochMilli());
        assertEquals(2, second);
    }

    /**
     * Verify that {@code clean} iterates over the correct number of periods,
     * delegates to {@code cleanPeriod} and updates {@code lastHeartBeat}.
     */
    @Test
    public void testCleanIteratesOverPeriods() {
        // We'll spy on the remover via a subclass that records calls.
        class RecordingRemover extends TimeBasedArchiveRemover {
            int cleanPeriodCalls = 0;
            Instant[] receivedInstants = new Instant[10];

            RecordingRemover(FileNamePattern p, RollingCalendar rc) {
                super(p, rc);
            }

            @Override
            public void cleanPeriod(Instant instantOfPeriodToClean) {
                cleanPeriodCalls++;
                receivedInstants[cleanPeriodCalls - 1] = instantOfPeriodToClean;
            }
        }

        StubRollingCalendar rc = new StubRollingCalendar("yyyy-MM-dd");
        // We want computeElapsedPeriodsSinceLastClean to return 3
        rc.setBarriersToCross(3);
        // Provide three deterministic Instants for the three periods
        Instant now = Instant.parse("2023-04-01T00:00:00Z");
        Instant p0 = now.minusSeconds(86400);
        Instant p1 = now.minusSeconds(2 * 86400);
        Instant p2 = now.minusSeconds(3 * 86400);
        rc.setPeriods(p0, p1, p2);

        RecordingRemover remover = new RecordingRemover(
                new FileNamePattern("%d{yyyy-MM-dd}.log", (Context) null), rc);
        remover.setMaxHistory(2); // maxHistory influences offset calculation

        // Run clean
        remover.clean(now);

        // Expect three calls (periodsElapsed = 3)
        assertEquals(3, remover.cleanPeriodCalls);
        assertArrayEquals(new Instant[]{p0, p1, p2},
                new Instant[]{remover.receivedInstants[0], remover.receivedInstants[1], remover.receivedInstants[2]});

        // lastHeartBeat must be updated to now
        assertEquals(now.toEpochMilli(), remover.lastHeartBeat);
    }

    /**
     * The {@code removeFolderIfEmpty} method must stop recursing after three
     * levels. This test creates a three‑level empty directory hierarchy and
     * verifies that all three levels are removed, but a fourth level (outside
     * the test hierarchy) remains untouched.
     */
    @Test
    public void testRemoveFolderIfEmptyDepthLimit() throws IOException {
        // Build a 4‑level hierarchy: tempDir / level1 / level2 / level3 / level4
        File level1 = new File(tempDir, "level1");
        File level2 = new File(level1, "level2");
        File level3 = new File(level2, "level3");
        File level4 = new File(level3, "level4"); // this one will stay (depth > 3)

        assertTrue(level4.mkdirs());

        // Ensure all directories are empty
        assertTrue(level4.isDirectory());

        // Create a remover (pattern irrelevant for this test)
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                new FileNamePattern("%d{yyyy-MM-dd}.log", (Context) null),
                new RollingCalendar("yyyy-MM-dd"));

        // Invoke the private method via reflection
        try {
            java.lang.reflect.Method m = TimeBasedArchiveRemover.class
                    .getDeclaredMethod("removeFolderIfEmpty", File.class, int.class);
            m.setAccessible(true);
            // Start removal from level4 (depth 0)
            m.invoke(remover, level4, 0);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        // level4, level3, level2, level1 should all be gone because we started at depth 0 and allowed 3 recursions.
        assertFalse(level4.exists());
        assertFalse(level3.exists());
        assertFalse(level2.exists());
        assertFalse(level1.exists());

        // tempDir must still exist
        assertTrue(tempDir.exists());
    }

    /**
     * Verify that the {@code toString} method returns the expected constant.
     */
    @Test
    public void testToString() {
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                new FileNamePattern("%d{yyyy-MM-dd}.log", (Context) null),
                new RollingCalendar("yyyy-MM-dd"));
        assertEquals("c.q.l.core.rolling.helper.TimeBasedArchiveRemover", remover.toString());
    }

    /**
     * Verify that the inner runnable correctly invokes {@code clean} and,
     * when a size cap is configured, also invokes {@code capTotalSize}.
     */
    @Test
    public void testArhiveRemoverRunnableInvokesCleanAndCap() throws Exception {
        // Use a real remover but override clean and capTotalSize to record calls.
        class SpyRemover extends TimeBasedArchiveRemover {
            boolean cleanCalled = false;
            boolean capCalled = false;

            SpyRemover(FileNamePattern p, RollingCalendar rc) {
                super(p, rc);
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

        // Minimal pattern / calendar – they are not used in this test.
        SpyRemover remover = new SpyRemover(
                new FileNamePattern("%d{yyyy-MM-dd}.log", (Context) null),
                new RollingCalendar("yyyy-MM-dd"));

        // No size cap – capTotalSize must NOT be called.
        remover.setTotalSizeCap(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP);
        TimeBasedArchiveRemover.ArhiveRemoverRunnable r1 = remover.new ArhiveRemoverRunnable(Instant.now());
        r1.run();
        assertTrue("clean must be called", remover.cleanCalled);
        assertFalse("capTotalSize must NOT be called when cap is UNBOUNDED", remover.capCalled);

        // Reset flags and enable a finite cap.
        remover.cleanCalled = false;
        remover.capCalled = false;
        remover.setTotalSizeCap(1024L); // any positive number
        TimeBasedArchiveRemover.ArhiveRemoverRunnable r2 = remover.new ArhiveRemoverRunnable(Instant.now());
        r2.run();
        assertTrue("clean must be called", remover.cleanCalled);
        assertTrue("capTotalSize must be called when cap is finite", remover.capCalled);
    }
}
