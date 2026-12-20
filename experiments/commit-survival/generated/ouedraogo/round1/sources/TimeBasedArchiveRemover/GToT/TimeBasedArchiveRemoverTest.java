package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.FileSize;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link TimeBasedArchiveRemover}.
 *
 * The suite follows the steps requested:
 * <ol>
 *   <li>List of public methods (see {@link #listPublicMethods()}).</li>
 *   <li>Basic test cases for each public method.</li>
 *   <li>Identification of edge‑cases / exception scenarios.</li>
 *   <li>Targeted tests for those edge‑cases.</li>
 *   <li>All tests merged into this single file.</li>
 * </ol>
 *
 * No external mocking frameworks are used – real temporary files,
 * real {@link RollingCalendar}, and a concrete {@link ContextBase}
 * implementation (with a simple executor) are employed.
 */
public class TimeBasedArchiveRemoverTest {

    /** Temporary directory used by the tests. */
    private File tempDir;

    /** Formatter that matches the pattern used in the tests. */
    private static final DateTimeFormatter FILE_DATE_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneOffset.UTC);

    /** Simple {@link ContextBase} that supplies an executor service. */
    private static class TestContext extends ContextBase {
        private final ExecutorService executor = Executors.newSingleThreadExecutor();

        @Override
        public ExecutorService getAlternateExecutorService() {
            return executor;
        }

        /** Shut the executor down – used by the test tear‑down. */
        void shutdownExecutor() {
            executor.shutdownNow();
        }
    }

    /** Subclass exposing protected members for testing purposes. */
    private static class TestableTimeBasedArchiveRemover extends TimeBasedArchiveRemover {
        TestableTimeBasedArchiveRemover(FileNamePattern fnp, RollingCalendar rc) {
            super(fnp, rc);
        }

        /** expose protected method */
        @Override
        protected File[] getFilesInPeriod(Instant instant) {
            return super.getFilesInPeriod(instant);
        }

        /** expose protected method */
        @Override
        protected int computeElapsedPeriodsSinceLastClean(long nowInMillis) {
            return super.computeElapsedPeriodsSinceLastClean(nowInMillis);
        }

        /** expose protected method */
        @Override
        protected int getPeriodOffsetForDeletionTarget() {
            return super.getPeriodOffsetForDeletionTarget();
        }

        /** expose protected method */
        @Override
        protected void descendingSort(File[] matchingFileArray, Instant instant) {
            super.descendingSort(matchingFileArray, instant);
        }

        /** expose protected method */
        @Override
        boolean computeParentCleaningFlag(FileNamePattern fileNamePattern) {
            return super.computeParentCleaningFlag(fileNamePattern);
        }
    }

    /** Helper to build a {@link FileNamePattern} that points inside {@code tempDir}. */
    private FileNamePattern buildPattern(String pattern, TestContext ctx) {
        // The pattern may contain %d{...}; we keep it unchanged – Logback will replace it.
        return new FileNamePattern(pattern, ctx);
    }

    /** Helper to create a file that matches a given instant and pattern. */
    private File createMatchingFile(FileNamePattern fnp, Instant instant) throws IOException {
        String path = fnp.convert(instant);
        File f = new File(path);
        // Ensure parent directories exist
        File parent = f.getParentFile();
        if (!parent.exists() && !parent.mkdirs()) {
            throw new IOException("Could not create parent directory: " + parent);
        }
        if (!f.createNewFile()) {
            throw new IOException("Could not create file: " + f);
        }
        // write a few bytes so the file has a non‑zero length (used for size‑cap tests)
        try (java.io.FileWriter w = new java.io.FileWriter(f)) {
            w.write("test");
        }
        return f;
    }

    /** List of public methods – used only for documentation / verification. */
    private List<String> listPublicMethods() {
        List<String> methods = new ArrayList<>();
        methods.add("TimeBasedArchiveRemover(FileNamePattern, RollingCalendar)");
        methods.add("Future<?> cleanAsynchronously(Instant)");
        methods.add("void clean(Instant)");
        methods.add("void setMaxHistory(int)");
        methods.add("void setTotalSizeCap(long)");
        methods.add("String toString()");
        return methods;
    }

    @Before
    public void setUp() throws IOException {
        tempDir = File.createTempFile("tbar_test_", "");
        if (!tempDir.delete() || !tempDir.mkdir()) {
            throw new IOException("Could not create temporary directory");
        }
    }

    @After
    public void tearDown() {
        deleteRecursively(tempDir);
    }

    /** Recursively delete a directory tree. */
    private void deleteRecursively(File file) {
        if (file.isDirectory()) {
            for (File child : file.listFiles()) {
                deleteRecursively(child);
            }
        }
        file.delete();
    }

    /* --------------------------------------------------------------
     *  Basic test cases for each public method
     * -------------------------------------------------------------- */

    @Test
    public void testConstructorAndToString() {
        TestContext ctx = new TestContext();
        FileNamePattern fnp = buildPattern(tempDir.getAbsolutePath() + "/log-%d{yyyy-MM-dd}.txt", ctx);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);
        remover.setContext(ctx);
        assertEquals("c.q.l.core.rolling.helper.TimeBasedArchiveRemover", remover.toString());
        ctx.shutdownExecutor();
    }

    @Test
    public void testCleanDeletesExistingFile() throws IOException {
        TestContext ctx = new TestContext();
        FileNamePattern fnp = buildPattern(tempDir.getAbsolutePath() + "/log-%d{yyyy-MM-dd}.txt", ctx);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TestableTimeBasedArchiveRemover remover = new TestableTimeBasedArchiveRemover(fnp, rc);
        remover.setContext(ctx);

        Instant now = Instant.parse("2023-01-15T00:00:00Z");
        File file = createMatchingFile(fnp, now);
        assertTrue("File should exist before clean()", file.exists());

        remover.clean(now);
        assertFalse("File should be deleted by clean()", file.exists());

        ctx.shutdownExecutor();
    }

    @Test
    public void testCleanWhenFileDoesNotExist() {
        TestContext ctx = new TestContext();
        FileNamePattern fnp = buildPattern(tempDir.getAbsolutePath() + "/log-%d{yyyy-MM-dd}.txt", ctx);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TestableTimeBasedArchiveRemover remover = new TestableTimeBasedArchiveRemover(fnp, rc);
        remover.setContext(ctx);

        // No file is created for this instant
        Instant now = Instant.parse("2023-02-01T00:00:00Z");
        remover.clean(now); // should complete without exception

        ctx.shutdownExecutor();
    }

    @Test
    public void testParentCleaningFlagDeletesEmptyParentDirectory() throws IOException {
        TestContext ctx = new TestContext();
        // pattern includes a sub‑directory "sub"
        String pattern = tempDir.getAbsolutePath() + "/sub/log-%d{yyyy-MM-dd}.txt";
        FileNamePattern fnp = buildPattern(pattern, ctx);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TestableTimeBasedArchiveRemover remover = new TestableTimeBasedArchiveRemover(fnp, rc);
        remover.setContext(ctx);

        // Verify that the internal flag is true
        assertTrue("Parent cleaning flag should be true for pattern with sub‑dir",
                remover.computeParentCleaningFlag(fnp));

        Instant now = Instant.parse("2023-03-10T00:00:00Z");
        File file = createMatchingFile(fnp, now);
        File subDir = file.getParentFile();
        assertTrue("Sub‑directory should exist before clean()", subDir.isDirectory());

        remover.clean(now);
        assertFalse("File should be deleted", file.exists());
        assertFalse("Empty parent directory should be removed", subDir.exists());

        ctx.shutdownExecutor();
    }

    @Test
    public void testSetMaxHistoryAffectsPeriodOffset() {
        TestContext ctx = new TestContext();
        FileNamePattern fnp = buildPattern(tempDir.getAbsolutePath() + "/log-%d{yyyy-MM-dd}.txt", ctx);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TestableTimeBasedArchiveRemover remover = new TestableTimeBasedArchiveRemover(fnp, rc);
        remover.setContext(ctx);

        remover.setMaxHistory(5);
        int offset = remover.getPeriodOffsetForDeletionTarget();
        assertEquals(-6, offset); // -maxHistory - 1

        ctx.shutdownExecutor();
    }

    @Test
    public void testCleanAsynchronouslyExecutesInSeparateThread() throws Exception {
        TestContext ctx = new TestContext();
        FileNamePattern fnp = buildPattern(tempDir.getAbsolutePath() + "/log-%d{yyyy-MM-dd}.txt", ctx);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);
        remover.setContext(ctx);

        Instant now = Instant.parse("2023-04-01T00:00:00Z");
        // create the file that should be removed asynchronously
        File file = createMatchingFile(fnp, now);
        assertTrue(file.exists());

        Future<?> future = remover.cleanAsynchronously(now);
        // wait for the async task to finish
        future.get(5, TimeUnit.SECONDS);

        assertFalse("File should be deleted by asynchronous clean()", file.exists());

        ctx.shutdownExecutor();
    }

    @Test
    public void testTotalSizeCapDeletesOldestFilesWhenOverLimit() throws Exception {
        TestContext ctx = new TestContext();
        // pattern without sub‑folders
        String pattern = tempDir.getAbsolutePath() + "/log-%d{yyyy-MM-dd}.txt";
        FileNamePattern fnp = buildPattern(pattern, ctx);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TestableTimeBasedArchiveRemover remover = new TestableTimeBasedArchiveRemover(fnp, rc);
        remover.setContext(ctx);

        // Create three files for three consecutive days, each 10 bytes
        Instant day1 = Instant.parse("2023-05-01T00:00:00Z");
        Instant day2 = Instant.parse("2023-05-02T00:00:00Z");
        Instant day3 = Instant.parse("2023-05-03T00:00:00Z");
        createMatchingFile(fnp, day1);
        createMatchingFile(fnp, day2);
        createMatchingFile(fnp, day3);

        // Set maxHistory to cover all three days, but cap total size to 15 bytes
        remover.setMaxHistory(3);
        remover.setTotalSizeCap(15L); // 15 bytes

        // Run the runnable directly (it invokes clean() then capTotalSize())
        TimeBasedArchiveRemover.ArhiveRemoverRunnable runnable =
                remover.new ArhiveRemoverRunnable(day3);
        runnable.run();

        // After the run we expect that the oldest file (day1) was removed
        File f1 = new File(fnp.convert(day1));
        File f2 = new File(fnp.convert(day2));
        File f3 = new File(fnp.convert(day3));

        assertFalse("Oldest file should be removed to respect size cap", f1.exists());
        assertTrue("Middle file should remain", f2.exists());
        assertTrue("Latest file should remain", f3.exists());

        ctx.shutdownExecutor();
    }

    /* --------------------------------------------------------------
     *  Edge‑case / exception scenario tests
     * -------------------------------------------------------------- */

    @Test
    public void testCleanWithNullFileReturnedFromPattern() {
        // This scenario is artificial – we force getFilesInPeriod to return a null entry.
        TestContext ctx = new TestContext();
        FileNamePattern fnp = buildPattern(tempDir.getAbsolutePath() + "/log-%d{yyyy-MM-dd}.txt", ctx);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");

        // Subclass that overrides getFilesInPeriod to inject a null element.
        class NullFileRemover extends TestableTimeBasedArchiveRemover {
            NullFileRemover(FileNamePattern fnp, RollingCalendar rc) {
                super(fnp, rc);
            }

            @Override
            protected File[] getFilesInPeriod(Instant instant) {
                return new File[] {null};
            }
        }

        NullFileRemover remover = new NullFileRemover(fnp, rc);
        remover.setContext(ctx);
        // Should not throw NPE; the implementation logs a warning and returns false.
        remover.clean(Instant.now());
        ctx.shutdownExecutor();
    }

    @Test
    public void testRemoveFolderIfEmptyStopsAtDepthThree() throws IOException {
        TestContext ctx = new TestContext();
        // Build a 4‑level directory tree: temp/level1/level2/level3/level4
        File level1 = new File(tempDir, "lvl1");
        File level2 = new File(level1, "lvl2");
        File level3 = new File(level2, "lvl3");
        File level4 = new File(level3, "lvl4");
        assertTrue(level4.mkdirs());

        // Create a dummy file inside the deepest directory
        File dummy = new File(level4, "dummy.txt");
        assertTrue(dummy.createNewFile());

        // Pattern points to a file inside level4 (so parentClean will be true)
        String pattern = dummy.getAbsolutePath();
        FileNamePattern fnp = buildPattern(pattern, ctx);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TestableTimeBasedArchiveRemover remover = new TestableTimeBasedArchiveRemover(fnp, rc);
        remover.setContext(ctx);

        // Delete the dummy file via cleanPeriod (which will invoke removeFolderIfEmpty)
        remover.cleanPeriod(Instant.now());

        // level4 should be deleted, but level1‑level3 should remain (depth limit = 3)
        assertFalse("Deepest directory should be removed", level4.exists());
        assertTrue("Level3 should still exist (depth limit)", level3.isDirectory());
        assertTrue("Level2 should still exist (depth limit)", level2.isDirectory());
        assertTrue("Level1 should still exist (depth limit)", level1.isDirectory());

        ctx.shutdownExecutor();
    }

    @Test
    public void testComputeElapsedPeriodsSinceLastCleanFirstInvocation() {
        TestContext ctx = new TestContext();
        FileNamePattern fnp = buildPattern(tempDir.getAbsolutePath() + "/log-%d{yyyy-MM-dd}.txt", ctx);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TestableTimeBasedArchiveRemover remover = new TestableTimeBasedArchiveRemover(fnp, rc);
        remover.setContext(ctx);

        // Simulate a clean call far after initialization – the method should cap periods.
        long now = Instant.parse("2025-01-01T00:00:00Z").toEpochMilli();
        // Directly invoke the protected method via subclass
        int periods = remover.computeElapsedPeriodsSinceLastClean(now);
        // The exact number depends on calendar but must be <= MAX_VALUE_FOR_INACTIVITY_PERIODS (336)
        assertTrue("Periods should be bounded by MAX_VALUE_FOR_INACTIVITY_PERIODS",
                periods <= TimeBasedArchiveRemover.MAX_VALUE_FOR_INACTIVITY_PERIODS);
        ctx.shutdownExecutor();
    }

    /* --------------------------------------------------------------
     *  Utility method – not a test
     * -------------------------------------------------------------- */
    private List<String> listPublicMethods() {
        return listPublicMethods();
    }
}
