package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.FileSize;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemoverTest {

    /** -----------------------------------------------------------------------
     *  Helper implementations that give us deterministic behaviour without
     *  pulling in the whole Logback implementation.
     * ----------------------------------------------------------------------- */

    /**
     * Simple {@link FileNamePattern} that ignores the real pattern parsing and
     * simply builds a file name based on the supplied {@link Instant}.  The
     * pattern string is kept only because the super‑constructor requires it.
     */
    private static class TestFileNamePattern extends FileNamePattern {

        private final File baseDir;

        TestFileNamePattern(String pattern, File baseDir) {
            super(pattern, null);           // Context is not needed for our tests
            this.baseDir = baseDir;
        }

        @Override
        public String convert(Object o) {
            // o is expected to be an Instant (the code always calls it with an Instant)
            Instant instant = (Instant) o;
            // Produce a deterministic name: baseDir/log-<epochMilli>.txt
            return new File(baseDir,
                    "log-" + instant.toEpochMilli() + ".txt").getAbsolutePath();
        }
    }

    /**
     * Very small {@link RollingCalendar} that pretends each “period” is one day.
     * All calculations are performed using UTC to keep the tests simple.
     */
    private static class TestRollingCalendar extends RollingCalendar {

        private static final long MILLIS_PER_DAY = CoreConstants.MILLIS_IN_ONE_DAY;

        TestRollingCalendar() {
            super("yyyy-MM-dd", java.util.TimeZone.getTimeZone("UTC"), java.util.Locale.US);
        }

        @Override
        public Instant getEndOfNextNthPeriod(Instant instant, int periods) {
            // Return the *end* of the period that is N periods after the supplied instant.
            // For our test a period is exactly one day, so we add N days.
            return instant.plusSeconds(periods * 24L * 60L * 60L);
        }

        @Override
        public long periodBarriersCrossed(long start, long end) {
            // Number of day boundaries crossed between start and end (inclusive of start,
            // exclusive of end).  Positive if end > start.
            long diff = end - start;
            if (diff <= 0) {
                return 0;
            }
            return diff / MILLIS_PER_DAY;
        }
    }

    /**
     * Minimal {@link Context} implementation that only supplies an
     * {@link ExecutorService}.  All other methods are no‑ops because the
     * {@link TimeBasedArchiveRemover} never calls them in the code paths we test.
     */
    private static class SimpleContext implements ch.qos.logback.core.Context {

        private final ExecutorService executor = Executors.newSingleThreadExecutor();

        @Override
        public String getName() { return "simple"; }

        @Override
        public void setName(String name) { /* no‑op */ }

        @Override
        public void start() { /* no‑op */ }

        @Override
        public void stop() { executor.shutdownNow(); }

        @Override
        public boolean isStarted() { return true; }

        @Override
        public void addStatus(ch.qos.logback.core.status.Status status) { /* no‑op */ }

        @Override
        public void addInfo(String msg) { /* no‑op */ }

        @Override
        public void addInfo(String msg, Throwable ex) { /* no‑op */ }

        @Override
        public void addWarn(String msg) { /* no‑op */ }

        @Override
        public void addWarn(String msg, Throwable ex) { /* no‑op */ }

        @Override
        public void addError(String msg) { /* no‑op */ }

        @Override
        public void addError(String msg, Throwable ex) { /* no‑op */ }

        @Override
        public ch.qos.logback.core.spi.LifeCycle getLifeCycle() { return null; }

        @Override
        public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }

        @Override
        public ExecutorService getExecutorService() { return executor; }

        @Override
        public ExecutorService getAlternateExecutorService() { return executor; }

        @Override
        public ch.qos.logback.core.util.ContextUtil getUtil() { return null; }

        @Override
        public Object getObject(String key) { return null; }

        @Override
        public void putObject(String key, Object value) { /* no‑op */ }

        @Override
        public void removeObject(String key) { /* no‑op */ }

        @Override
        public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }

        @Override
        public String getProperty(String key) { return null; }

        @Override
        public void putProperty(String key, String val) { /* no‑op */ }

        @Override
        public void setPackagingDataEnabled(boolean packagingDataEnabled) { /* no‑op */ }

        @Override
        public boolean isPackagingDataEnabled() { return false; }
    }

    /** -----------------------------------------------------------------------
     *  Test fixtures
     * ----------------------------------------------------------------------- */

    private File tempDir;
    private TestFileNamePattern fileNamePattern;
    private TestRollingCalendar rollingCalendar;
    private TimeBasedArchiveRemover remover;

    @Before
    public void setUp() throws IOException {
        tempDir = java.nio.file.Files.createTempDirectory("tbar").toFile();
        fileNamePattern = new TestFileNamePattern("ignored-pattern", tempDir);
        rollingCalendar = new TestRollingCalendar();
        remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
        // give the remover a context so that asynchronous cleaning works
        remover.setContext(new SimpleContext());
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

    /** -----------------------------------------------------------------------
     *  1. getFilesInPeriod – happy path (file exists)
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetFilesInPeriodFileExists() throws Exception {
        Instant now = Instant.now();
        File expected = new File(fileNamePattern.convert(now));
        assertTrue("pre‑condition – test file must be created", expected.createNewFile());

        File[] result = remover.getFilesInPeriod(now);
        assertNotNull(result);
        assertEquals(1, result.length);
        assertEquals(expected.getAbsolutePath(), result[0].getAbsolutePath());
    }

    /** -----------------------------------------------------------------------
     *  2. getFilesInPeriod – file does not exist
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetFilesInPeriodFileMissing() {
        Instant now = Instant.now();
        File notThere = new File(fileNamePattern.convert(now));
        assertFalse("pre‑condition – file must not exist", notThere.exists());

        File[] result = remover.getFilesInPeriod(now);
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    /** -----------------------------------------------------------------------
     *  3. cleanPeriod – deletes file and (optionally) its empty parent directory
     * ----------------------------------------------------------------------- */
    @Test
    public void testCleanPeriodDeletesFileAndParentIfEmpty() throws Exception {
        // create a file inside a sub‑directory to test parent cleaning
        File subDir = new File(tempDir, "sub");
        assertTrue(subDir.mkdir());

        Instant instant = Instant.now();
        File target = new File(subDir, "log-" + instant.toEpochMilli() + ".txt");
        assertTrue(target.createNewFile());

        // replace the pattern with one that points to the file we just created
        fileNamePattern = new TestFileNamePattern("ignored", subDir) {
            @Override
            public String convert(Object o) {
                return target.getAbsolutePath();
            }
        };
        remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
        remover.setContext(new SimpleContext()); // needed for internal logging only

        // invoke cleanPeriod – it should delete the file and then the empty parent
        remover.cleanPeriod(instant);

        assertFalse("file must be deleted", target.exists());
        assertFalse("parent directory must be deleted because it is empty", subDir.exists());
    }

    /** -----------------------------------------------------------------------
     *  4. capTotalSize – respects totalSizeCap and deletes oldest files first
     * ----------------------------------------------------------------------- */
    @Test
    public void testCapTotalSizeDeletesWhenExceedingCap() throws Exception {
        // we will create three files of known size (10, 20, 30 bytes)
        Instant base = Instant.now();
        File f1 = new File(fileNamePattern.convert(base));
        File f2 = new File(fileNamePattern.convert(base.plusSeconds(24 * 60 * 60))); // +1 day
        File f3 = new File(fileNamePattern.convert(base.plusSeconds(2 * 24 * 60 * 60))); // +2 days

        writeBytes(f1, 10);
        writeBytes(f2, 20);
        writeBytes(f3, 30);

        // configure remover: keep a history long enough to see all three files
        remover.setMaxHistory(10);
        // set a very low cap (35 bytes) – only the smallest two files should survive
        remover.setTotalSizeCap(35L);

        // invoke the private capTotalSize via reflection
        Method capMethod = TimeBasedArchiveRemover.class.getDeclaredMethod("capTotalSize", Instant.class);
        capMethod.setAccessible(true);
        capMethod.invoke(remover, base.plusSeconds(3 * 24 * 60 * 60)); // now +3 days

        // After capping, total size should be <= 35 bytes -> f1 (10) + f2 (20) = 30
        // f3 (30) must have been deleted because keeping it would exceed the cap.
        assertTrue(f1.exists());
        assertTrue(f2.exists());
        assertFalse("largest file must be removed to satisfy cap", f3.exists());
    }

    private void writeBytes(File f, int size) throws IOException {
        byte[] data = new byte[size];
        try (java.io.FileOutputStream out = new java.io.FileOutputStream(f)) {
            out.write(data);
        }
    }

    /** -----------------------------------------------------------------------
     *  5. computeElapsedPeriodsSinceLastClean – first run uses inactivity tolerance
     * ----------------------------------------------------------------------- */
    @Test
    public void testComputeElapsedPeriodsSinceLastCleanFirstRun() throws Exception {
        // we need to call the private method via reflection
        Method computeMethod = TimeBasedArchiveRemover.class
                .getDeclaredMethod("computeElapsedPeriodsSinceLastClean", long.class);
        computeMethod.setAccessible(true);

        // simulate a clean that is happening now; the rolling calendar will report
        // the number of day boundaries crossed between now and now+INACTIVITY_TOLERANCE.
        // INACTIVITY_TOLERANCE is 32 days – our TestRollingCalendar will return 32.
        long nowMillis = Instant.now().toEpochMilli();
        int periods = (int) computeMethod.invoke(remover, nowMillis);
        assertEquals(32, periods);
    }

    /** -----------------------------------------------------------------------
     *  6. removeFolderIfEmpty – removes a chain of empty directories up to depth 3
     * ----------------------------------------------------------------------- */
    @Test
    public void testRemoveFolderIfEmptyDeletesEmptyHierarchy() throws Exception {
        // create three nested empty directories
        File level1 = new File(tempDir, "lvl1");
        File level2 = new File(level1, "lvl2");
        File level3 = new File(level2, "lvl3");
        assertTrue(level1.mkdir());
        assertTrue(level2.mkdir());
        assertTrue(level3.mkdir());

        // invoke the private removeFolderIfEmpty(File) method via reflection
        Method removeMethod = TimeBasedArchiveRemover.class
                .getDeclaredMethod("removeFolderIfEmpty", File.class);
        removeMethod.setAccessible(true);
        removeMethod.invoke(remover, level3);

        // All three directories should be gone because they were empty and depth limit is 3
        assertFalse(level3.exists());
        assertFalse(level2.exists());
        assertFalse(level1.exists());
    }

    /** -----------------------------------------------------------------------
     *  7. setMaxHistory / getPeriodOffsetForDeletionTarget – simple arithmetic check
     * ----------------------------------------------------------------------- */
    @Test
    public void testSetMaxHistoryAffectsDeletionOffset() {
        remover.setMaxHistory(5);
        // getPeriodOffsetForDeletionTarget is protected – use reflection to call it
        try {
            Method offsetMethod = TimeBasedArchiveRemover.class
                    .getDeclaredMethod("getPeriodOffsetForDeletionTarget");
            offsetMethod.setAccessible(true);
            int offset = (int) offsetMethod.invoke(remover);
            assertEquals(-6, offset); // -maxHistory - 1
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    /** -----------------------------------------------------------------------
     *  8. toString – returns the class name
     * ----------------------------------------------------------------------- */
    @Test
    public void testToStringReturnsClassName() {
        assertEquals("c.q.l.core.rolling.helper.TimeBasedArchiveRemover",
                remover.toString());
    }

    /** -----------------------------------------------------------------------
     *  9. ArhiveRemoverRunnable – runs clean and then capTotalSize when a cap is set
     * ----------------------------------------------------------------------- */
    @Test
    public void testArhiveRemoverRunnableExecutesCleanAndCap() throws Exception {
        // create a file that will be eligible for cleaning
        Instant now = Instant.now();
        File toDelete = new File(fileNamePattern.convert(now.minusSeconds(24 * 60 * 60)));
        assertTrue(toDelete.createNewFile());

        // set a tiny totalSizeCap so capTotalSize will try to delete the same file
        remover.setMaxHistory(10);
        remover.setTotalSizeCap(1L); // 1 byte -> forces deletion

        // run the runnable directly (no threading)
        TimeBasedArchiveRemover.ArhiveRemoverRunnable runnable =
                remover.new ArhiveRemoverRunnable(now);
        runnable.run();

        // after run the file must be gone
        assertFalse("file should have been removed by clean/cap", toDelete.exists());
    }

    /** -----------------------------------------------------------------------
     * 10. cleanAsynchronously – returns a Future that completes after cleaning
     * ----------------------------------------------------------------------- */
    @Test
    public void testCleanAsynchronouslyReturnsCompletedFuture() throws Exception {
        // create a file that will be removed by the async clean
        Instant now = Instant.now();
        File target = new File(fileNamePattern.convert(now.minusSeconds(24 * 60 * 60)));
        assertTrue(target.createNewFile());

        // invoke async cleaning
        Future<?> future = remover.cleanAsynchronously(now);
        // wait for the task to finish (timeout to avoid dead‑locks)
        future.get(5, TimeUnit.SECONDS);

        // file must be gone
        assertFalse(target.exists());
    }
}
