package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Instant;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemoverTest {

    /*** -----------------------------------------------------------------------
     *  1.  PUBLIC METHODS OF TimeBasedArchiveRemover (signatures)
     * ----------------------------------------------------------------------- ***/
    // public Future<?> cleanAsynchronously(Instant now)
    // public void clean(Instant now)
    // public void cleanPeriod(Instant instantOfPeriodToClean)
    // public void setMaxHistory(int maxHistory)
    // public void setTotalSizeCap(long totalSizeCap)
    // public String toString()

    /*** -----------------------------------------------------------------------
     *  Helper test doubles
     * ----------------------------------------------------------------------- ***/
    /** Simple Context implementation that supplies a single‑thread executor. */
    private static class SimpleContext implements Context {
        private final ExecutorService executor = Executors.newSingleThreadExecutor();

        public ExecutorService getAlternateExecutorService() {
            return executor;
        }

        // --------------------------------------------------------------
        // The remaining Context methods are not used by the class under test.
        // They are implemented as no‑ops just to satisfy the interface.
        // --------------------------------------------------------------
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void setName(String name) {}
        @Override public String getName() { return null; }
        @Override public void setObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key, Object defaultValue) { return defaultValue; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public boolean isStopped() { return false; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return this; }
        @Override public void addStatusListener(ch.qos.logback.core.status.StatusListener listener) {}
        @Override public void removeStatusListener(ch.qos.logback.core.status.StatusListener listener) {}
        @Override public void addInfo(String msg, Object... args) {}
        @Override public void addWarn(String msg, Object... args) {}
        @Override public void addError(String msg, Object... args) {}
    }

    /** FileNamePattern that always returns a pre‑determined absolute file name. */
    private static class FixedFileNamePattern extends FileNamePattern {
        private final String fixedFileName;

        public FixedFileNamePattern(String fixedFileName, Context ctx) {
            super(fixedFileName, ctx);          // pattern string is irrelevant for the test
            this.fixedFileName = fixedFileName;
        }

        @Override
        public String convert(Object o) {
            return fixedFileName;
        }
    }

    /** RollingCalendar that returns the supplied instant (or an instant shifted by days). */
    private static class StubRollingCalendar extends RollingCalendar {
        private final long shiftDays; // number of days to shift when getEndOfNextNthPeriod is called

        public StubRollingCalendar(long shiftDays) {
            super("yyyy-MM-dd"); // pattern not used
            this.shiftDays = shiftDays;
        }

        @Override
        public Instant getEndOfNextNthPeriod(Instant instant, int periods) {
            // shift by (periods + shiftDays) days – sufficient for the tests
            return instant.plusSeconds(86400L * (periods + shiftDays));
        }

        @Override
        public long periodBarriersCrossed(long start, long end) {
            // simple deterministic implementation: one period crossed if end > start
            return end > start ? 1 : 0;
        }
    }

    /** Subclass that forces parent cleaning to be true (used for folder‑deletion tests). */
    private static class ParentCleaningArchiveRemover extends TimeBasedArchiveRemover {
        public ParentCleaningArchiveRemover(FileNamePattern fnp, RollingCalendar rc) {
            super(fnp, rc);
        }

        @Override
        boolean computeParentCleaningFlag(FileNamePattern fileNamePattern) {
            return true; // force parent cleaning irrespective of the pattern
        }

        /** expose protected capTotalSize for testing */
        void invokeCapTotalSize(Instant now) {
            super.capTotalSize(now);
        }

        /** expose protected computeElapsedPeriodsSinceLastClean for testing */
        int invokeComputeElapsedPeriodsSinceLastClean(long nowInMillis) {
            return super.computeElapsedPeriodsSinceLastClean(nowInMillis);
        }
    }

    private Path tempDir;
    private SimpleContext simpleContext;

    @Before
    public void setUp() throws IOException {
        tempDir = Files.createTempDirectory("tbar");
        simpleContext = new SimpleContext();
    }

    @After
    public void tearDown() throws IOException {
        // recursively delete the temporary directory
        Files.walk(tempDir)
                .map(Path::toFile)
                .sorted((a, b) -> b.compareTo(a)) // delete children first
                .forEach(File::delete);
        simpleContext.getAlternateExecutorService().shutdownNow();
    }

    /*** -----------------------------------------------------------------------
     *  2.  BASIC TEST CASES – one per public method
     * ----------------------------------------------------------------------- ***/

    @Test
    public void testToString() {
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                new FixedFileNamePattern("dummy", simpleContext),
                new StubRollingCalendar(0));
        assertEquals("c.q.l.core.rolling.helper.TimeBasedArchiveRemover", remover.toString());
    }

    @Test
    public void testSetMaxHistory() {
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                new FixedFileNamePattern("dummy", simpleContext),
                new StubRollingCalendar(0));
        remover.setMaxHistory(5);
        // the effect of setMaxHistory is visible through getPeriodOffsetForDeletionTarget()
        assertEquals(-6, remover.getPeriodOffsetForDeletionTarget());
    }

    @Test
    public void testSetTotalSizeCap() {
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                new FixedFileNamePattern("dummy", simpleContext),
                new StubRollingCalendar(0));
        remover.setTotalSizeCap(12345L);
        // totalSizeCap is private; we verify that the runnable respects it later
        // (no direct assertion possible here – the test simply ensures no exception)
    }

    @Test
    public void testCleanAsynchronously() throws Exception {
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                new FixedFileNamePattern("dummy", simpleContext),
                new StubRollingCalendar(0));
        remover.setContext(simpleContext);

        Instant now = Instant.now();
        Future<?> future = remover.cleanAsynchronously(now);
        // the future should complete without throwing
        future.get(5, TimeUnit.SECONDS);
    }

    @Test
    public void testCleanPeriodDeletesFileAndParentDir() throws IOException {
        // create a sub‑directory and a file inside it
        File subDir = new File(tempDir.toFile(), "logs");
        assertTrue(subDir.mkdir());

        File targetFile = new File(subDir, "app.log");
        assertTrue(targetFile.createNewFile());

        // pattern that resolves to the absolute path of the file we just created
        FixedFileNamePattern fnp = new FixedFileNamePattern(targetFile.getAbsolutePath(), simpleContext);
        StubRollingCalendar rc = new StubRollingCalendar(0);

        ParentCleaningArchiveRemover remover = new ParentCleaningArchiveRemover(fnp, rc);
        remover.setContext(simpleContext);

        // invoke the method under test
        remover.cleanPeriod(Instant.now());

        // the file must be gone
        assertFalse("File should have been deleted", targetFile.exists());

        // because parentClean == true, the empty parent directory must also have been removed
        assertFalse("Parent directory should have been removed", subDir.exists());
    }

    @Test
    public void testCleanPeriodWhenNoFileExists() throws IOException {
        // pattern points to a non‑existent file
        File nonExistent = new File(tempDir.toFile(), "does-not-exist.log");
        FixedFileNamePattern fnp = new FixedFileNamePattern(nonExistent.getAbsolutePath(), simpleContext);
        StubRollingCalendar rc = new StubRollingCalendar(0);

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);
        remover.setContext(simpleContext);

        // should complete without throwing any exception
        remover.cleanPeriod(Instant.now());

        // confirm that nothing was created accidentally
        assertFalse(nonExistent.exists());
    }

    /*** -----------------------------------------------------------------------
     *  3.  EDGE‑CASE & EXCEPTION TESTS
     * ----------------------------------------------------------------------- ***/

    @Test
    public void testComputeElapsedPeriodsSinceLastClean_FirstInvocation() {
        StubRollingCalendar rc = new StubRollingCalendar(0) {
            @Override
            public long periodBarriersCrossed(long start, long end) {
                // simulate that 3 periods have elapsed
                return 3;
            }
        };
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                new FixedFileNamePattern("dummy", simpleContext),
                rc);
        remover.setContext(simpleContext);

        // first call – lastHeartBeat is UNINITIALIZED
        int periods = remover.invokeComputeElapsedPeriodsSinceLastClean(Instant.now().toEpochMilli());
        // capped by MAX_VALUE_FOR_INACTIVITY_PERIODS (which is 336) – we expect 3
        assertEquals(3, periods);
    }

    @Test
    public void testComputeElapsedPeriodsSinceLastClean_SubsequentInvocation() {
        StubRollingCalendar rc = new StubRollingCalendar(0) {
            @Override
            public long periodBarriersCrossed(long start, long end) {
                // after first clean we pretend exactly one period crossed
                return 1;
            }
        };
        ParentCleaningArchiveRemover remover = new ParentCleaningArchiveRemover(
                new FixedFileNamePattern("dummy", simpleContext),
                rc);
        remover.setContext(simpleContext);

        // simulate a first clean to set lastHeartBeat
        remover.clean(Instant.now());

        // second call – should use the overridden periodBarriersCrossed (returning 1)
        int periods = remover.invokeComputeElapsedPeriodsSinceLastClean(Instant.now().toEpochMilli());
        assertEquals(1, periods);
    }

    @Test
    public void testCapTotalSizeDeletesFilesWhenSizeCapExceeded() throws IOException {
        // create two files of known sizes
        File fileA = new File(tempDir.toFile(), "a.log");
        File fileB = new File(tempDir.toFile(), "b.log");

        Files.write(fileA.toPath(), new byte[200]); // 200 bytes
        Files.write(fileB.toPath(), new byte[300]); // 300 bytes

        // pattern resolves to the absolute path of the file that matches the instant we will pass
        FixedFileNamePattern fnp = new FixedFileNamePattern(fileA.getAbsolutePath(), simpleContext);
        // stub calendar returns the same instant for both offsets (so both files are inspected)
        StubRollingCalendar rc = new StubRollingCalendar(0);

        ParentCleaningArchiveRemover remover = new ParentCleaningArchiveRemover(fnp, rc);
        remover.setContext(simpleContext);
        remover.setMaxHistory(2);               // two offsets will be inspected
        remover.setTotalSizeCap(250L);          // cap is lower than total (500)

        // invoke capTotalSize via the exposed helper
        remover.invokeCapTotalSize(Instant.now());

        // The file that makes the total exceed the cap (the 300‑byte file) must have been deleted.
        // Since the stub always returns the same instant, the order of inspection is fileA then fileB.
        // After adding size 200 (total 200) the next 300 would exceed 250 → fileB is deleted.
        assertTrue("File A must still exist", fileA.exists());
        assertFalse("File B must have been deleted", fileB.exists());
    }

    @Test
    public void testCleanCallsCapTotalSizeWhenCapIsSet() throws Exception {
        // This test verifies that the runnable inside cleanAsynchronously runs capTotalSize
        // when totalSizeCap is configured.

        // Prepare a tiny file that will be removed by capTotalSize
        File file = new File(tempDir.toFile(), "tiny.log");
        Files.write(file.toPath(), new byte[500]); // 500 bytes

        FixedFileNamePattern fnp = new FixedFileNamePattern(file.getAbsolutePath(), simpleContext);
        StubRollingCalendar rc = new StubRollingCalendar(0);

        ParentCleaningArchiveRemover remover = new ParentCleaningArchiveRemover(fnp, rc);
        remover.setContext(simpleContext);
        remover.setMaxHistory(1);
        remover.setTotalSizeCap(100L); // smaller than file size → should trigger deletion

        // Run asynchronously and wait for completion
        Future<?> f = remover.cleanAsynchronously(Instant.now());
        f.get(5, TimeUnit.SECONDS);

        // After the async run, the file should be gone
        assertFalse("File should have been removed by capTotalSize", file.exists());
    }

    /*** -----------------------------------------------------------------------
     *  4.  COMPLETED TEST CLASS
     * ----------------------------------------------------------------------- ***/
}
