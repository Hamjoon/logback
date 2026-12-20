package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.util.FileSize;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Method;
import java.time.Instant;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link TimeBasedArchiveRemover}.
 *
 * The tests are written in the same package as the class under test so that
 * package‑private members can be accessed directly.
 */
public class TimeBasedArchiveRemoverTest {

    // -------------------------------------------------------------------------
    // Helper classes
    // -------------------------------------------------------------------------

    /**
     * Minimal {@link Context} implementation – only the methods required for the
     * test are provided.  All other methods return harmless defaults.
     */
    private static class DummyContext implements Context {
        private final ExecutorService executor = Executors.newSingleThreadExecutor();

        @Override public String getName() { return "dummy"; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        @Override public void setStatusManager(ch.qos.logback.core.status.StatusManager sm) {}
        @Override public ExecutorService getExecutorService() { return executor; }
        @Override public ExecutorService getAlternateExecutorService() { return executor; }
    }

    /**
     * A {@link FileNamePattern} that simply returns a pre‑determined absolute
     * file name when {@code convert()} is invoked.
     */
    private static class FixedFileNamePattern extends FileNamePattern {
        private final String fixedPath;

        public FixedFileNamePattern(String fixedPath, Context ctx) {
            super(fixedPath, ctx);
            this.fixedPath = fixedPath;
        }

        @Override
        public String convert(Object o) {
            return fixedPath;
        }
    }

    /**
     * A {@link RollingCalendar} stub that returns deterministic values for the
     * methods used by {@link TimeBasedArchiveRemover}.
     */
    private static class StubRollingCalendar extends RollingCalendar {
        private long barriersCrossedResult = 0;
        private Instant endOfPeriodResult = Instant.now();

        public StubRollingCalendar() {
            super("yyyy-MM-dd");
        }

        public void setBarriersCrossedResult(long v) {
            this.barriersCrossedResult = v;
        }

        @Override
        public long periodBarriersCrossed(long start, long end) {
            return barriersCrossedResult;
        }

        @Override
        public Instant getEndOfNextNthPeriod(Instant instant, int periods) {
            return endOfPeriodResult.plusSeconds(periods * 86400L); // 1 day per period
        }
    }

    /**
     * Subclass of {@link TimeBasedArchiveRemover} exposing protected/private
     * members for testing.
     */
    private static class TestableArchiveRemover extends TimeBasedArchiveRemover {
        public TestableArchiveRemover(FileNamePattern fnp, RollingCalendar rc) {
            super(fnp, rc);
        }

        // expose the private {@code checkAndDeleteFile}
        public boolean invokeCheckAndDeleteFile(File f) throws Exception {
            Method m = TimeBasedArchiveRemover.class.getDeclaredMethod("checkAndDeleteFile", File.class);
            m.setAccessible(true);
            return (boolean) m.invoke(this, f);
        }

        // expose the private {@code computeElapsedPeriodsSinceLastClean}
        public int invokeComputeElapsedPeriodsSinceLastClean(long now) {
            return super.computeElapsedPeriodsSinceLastClean(now);
        }

        // expose {@code getPeriodOffsetForDeletionTarget}
        @Override
        public int getPeriodOffsetForDeletionTarget() {
            return super.getPeriodOffsetForDeletionTarget();
        }

        // expose {@code descendingSort} so we can verify it is called (no‑op in super)
        @Override
        protected void descendingSort(File[] matchingFileArray, Instant instant) {
            // no‑op – kept for completeness
        }
    }

    // -------------------------------------------------------------------------
    // JUnit rule for temporary files/folders
    // -------------------------------------------------------------------------

    @Rule
    public TemporaryFolder tmpFolder = new TemporaryFolder();

    private DummyContext dummyContext;

    @Before
    public void setUp() {
        dummyContext = new DummyContext();
    }

    @After
    public void tearDown() {
        // shut down the executor used by DummyContext
        dummyContext.getExecutorService().shutdownNow();
    }

    // -------------------------------------------------------------------------
    // 1. Public method signatures (extracted for documentation)
    // -------------------------------------------------------------------------
    //
    //   TimeBasedArchiveRemover(FileNamePattern fileNamePattern, RollingCalendar rc)
    //   Future<?> cleanAsynchronously(Instant now)
    //   void clean(Instant now)
    //   void cleanPeriod(Instant instantOfPeriodToClean)
    //   void setMaxHistory(int maxHistory)
    //   void setTotalSizeCap(long totalSizeCap)
    //   String toString()
    //   // inner class
    //   class ArchiveRemoverRunnable implements Runnable { void run(); }
    //
    // -------------------------------------------------------------------------

    // -------------------------------------------------------------------------
    // 2. Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testCleanPeriodDeletesExistingFile() throws IOException {
        // arrange
        File target = tmpFolder.newFile("log-2023-01-01.txt");
        assertTrue(target.exists());

        FixedFileNamePattern fnp = new FixedFileNamePattern(target.getAbsolutePath(), dummyContext);
        StubRollingCalendar rc = new StubRollingCalendar();

        TestableArchiveRemover remover = new TestableArchiveRemover(fnp, rc);
        remover.setContext(dummyContext);

        // act
        remover.cleanPeriod(Instant.now());

        // assert
        assertFalse("File should have been deleted by cleanPeriod()", target.exists());
    }

    @Test
    public void testCleanPeriodHandlesMissingFileGracefully() {
        // arrange – a file that does not exist
        File nonExisting = new File(tmpFolder.getRoot(), "nonexistent.log");
        assertFalse(nonExisting.exists());

        FixedFileNamePattern fnp = new FixedFileNamePattern(nonExisting.getAbsolutePath(), dummyContext);
        StubRollingCalendar rc = new StubRollingCalendar();

        TestableArchiveRemover remover = new TestableArchiveRemover(fnp, rc);
        remover.setContext(dummyContext);

        // act – should not throw any exception
        remover.cleanPeriod(Instant.now());

        // assert – nothing to assert beyond the fact that no exception was thrown
    }

    @Test
    public void testCleanPeriodRemovesEmptyParentWhenParentCleanIsTrue() throws IOException {
        // arrange – create a nested directory structure: parent/child/file
        File parent = tmpFolder.newFolder("parent");
        File child = new File(parent, "child");
        assertTrue(child.mkdir());

        File logFile = new File(child, "log.txt");
        assertTrue(logFile.createNewFile());

        // pattern points to the file inside the nested structure
        FixedFileNamePattern fnp = new FixedFileNamePattern(logFile.getAbsolutePath(), dummyContext);
        StubRollingCalendar rc = new StubRollingCalendar();

        // force parentClean = true by using a pattern that contains a '/'
        FileNamePattern slashPattern = new FileNamePattern("yyyy/MM/dd", dummyContext);
        TestableArchiveRemover remover = new TestableArchiveRemover(slashPattern, rc);
        remover.setContext(dummyContext);

        // act
        remover.cleanPeriod(Instant.now());

        // assert – the file, its child directory and the parent directory should all be gone
        assertFalse("log file should be deleted", logFile.exists());
        assertFalse("child directory should be removed because it became empty", child.exists());
        assertFalse("parent directory should be removed because it became empty", parent.exists());
    }

    // -------------------------------------------------------------------------
    // 3. Edge‑case and exception handling tests
    // -------------------------------------------------------------------------

    @Test
    public void testComputeParentCleaningFlagDetectsSlashInDatePattern() {
        FileNamePattern patternWithSlash = new FileNamePattern("yyyy/MM/dd", dummyContext);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(patternWithSlash,
                new StubRollingCalendar());
        assertTrue("Pattern containing '/' should set parentClean to true",
                remover.parentClean);
    }

    @Test
    public void testComputeParentCleaningFlagDetectsNoSlash() {
        FileNamePattern patternWithoutSlash = new FileNamePattern("yyyy-MM-dd", dummyContext);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(patternWithoutSlash,
                new StubRollingCalendar());
        assertFalse("Pattern without '/' should set parentClean to false",
                remover.parentClean);
    }

    @Test
    public void testRemoveFolderIfEmptyStopsAtDepthThree() throws IOException {
        // arrange – create a 4‑level deep empty directory tree
        File level1 = tmpFolder.newFolder("lvl1");
        File level2 = new File(level1, "lvl2");
        assertTrue(level2.mkdir());
        File level3 = new File(level2, "lvl3");
        assertTrue(level3.mkdir());
        File level4 = new File(level3, "lvl4");
        assertTrue(level4.mkdir());

        // sanity check – all directories exist
        assertTrue(level4.isDirectory());

        // use the package‑private method directly (test class is in the same package)
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                new FileNamePattern("yyyy-MM-dd", dummyContext),
                new StubRollingCalendar());
        remover.setContext(dummyContext);

        // act – attempt to delete starting at level4
        remover.removeFolderIfEmpty(level4);

        // assert – level4, level3, level2 should be gone (3 levels), level1 remains
        assertFalse(level4.exists());
        assertFalse(level3.exists());
        assertFalse(level2.exists());
        assertTrue("Depth limit of 3 should leave the topmost directory", level1.exists());
    }

    @Test
    public void testCheckAndDeleteFileHandlesNullAndNonExistentFile() throws Exception {
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                new FileNamePattern("yyyy-MM-dd", dummyContext),
                new StubRollingCalendar());
        remover.setContext(dummyContext);
        TestableArchiveRemover testable = new TestableArchiveRemover(
                new FileNamePattern("yyyy-MM-dd", dummyContext),
                new StubRollingCalendar());

        // null file
        boolean nullResult = testable.invokeCheckAndDeleteFile(null);
        assertFalse("Null file should return false", nullResult);

        // non‑existent file
        File nonExisting = new File(tmpFolder.getRoot(), "doesNotExist.log");
        boolean nonExistResult = testable.invokeCheckAndDeleteFile(nonExisting);
        assertFalse("Non‑existent file should return false", nonExistResult);
    }

    @Test
    public void testComputeElapsedPeriodsSinceLastCleanFirstRunCapped() {
        StubRollingCalendar rc = new StubRollingCalendar();
        // Simulate a huge number of crossed periods
        rc.setBarriersCrossedResult(9999L);

        TestableArchiveRemover remover = new TestableArchiveRemover(
                new FileNamePattern("yyyy-MM-dd", dummyContext), rc);
        remover.setContext(dummyContext);

        // Force first‑run state (lastHeartBeat == UNINITIALIZED)
        int periods = remover.invokeComputeElapsedPeriodsSinceLastClean(Instant.now().toEpochMilli());

        assertEquals("Periods should be capped at MAX_VALUE_FOR_INACTIVITY_PERIODS",
                TimeBasedArchiveRemover.MAX_VALUE_FOR_INACTIVITY_PERIODS, periods);
    }

    @Test
    public void testCapTotalSizeDeletesFilesWhenSizeExceedsCap() throws IOException {
        // arrange – create three files of known sizes (1 KB each)
        File f1 = tmpFolder.newFile("f1.log");
        File f2 = tmpFolder.newFile("f2.log");
        File f3 = tmpFolder.newFile("f3.log");
        writeBytes(f1, 1024);
        writeBytes(f2, 1024);
        writeBytes(f3, 1024);

        // pattern that returns the absolute path of the file that corresponds to the instant
        // We'll use a simple mapping based on the file name index.
        class MappingPattern extends FileNamePattern {
            private final File[] files;

            public MappingPattern(File[] files, Context ctx) {
                super("dummy", ctx);
                this.files = files;
            }

            @Override
            public String convert(Object o) {
                // The instant is ignored – we simply return the first file name.
                // The test will invoke capTotalSize() which internally calls
                // getFilesInPeriod() for several instants; we will override that
                // method in a subclass of TimeBasedArchiveRemover to return all files.
                return "";
            }
        }

        MappingPattern dummyPattern = new MappingPattern(new File[]{f1, f2, f3}, dummyContext);
        StubRollingCalendar rc = new StubRollingCalendar();

        // Subclass that overrides getFilesInPeriod to return our three files for any instant
        class CapSizeRemover extends TestableArchiveRemover {
            private final File[] files;

            public CapSizeRemover(FileNamePattern fnp, RollingCalendar rc, File[] files) {
                super(fnp, rc);
                this.files = files;
            }

            @Override
            protected File[] getFilesInPeriod(Instant instant) {
                return files.clone(); // return a copy to avoid accidental modification
            }
        }

        CapSizeRemover remover = new CapSizeRemover(dummyPattern, rc, new File[]{f1, f2, f3});
        remover.setContext(dummyContext);
        remover.setMaxHistory(10);
        remover.setTotalSizeCap(2000L); // 2 KB – forces at least one deletion

        // act
        remover.capTotalSize(Instant.now());

        // assert – at least one file should be gone (total size after deletion ≤ 2 KB)
        int remaining = 0;
        for (File f : new File[]{f1, f2, f3}) {
            if (f.exists()) remaining++;
        }
        assertTrue("At least one file should have been deleted to satisfy the size cap", remaining < 3);
    }

    @Test
    public void testToStringReturnsClassName() {
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                new FileNamePattern("yyyy-MM-dd", dummyContext),
                new StubRollingCalendar());
        assertEquals("c.q.l.core.rolling.helper.TimeBasedArchiveRemover", remover.toString());
    }

    // -------------------------------------------------------------------------
    // Utility methods
    // -------------------------------------------------------------------------

    private void writeBytes(File file, int size) throws IOException {
        try (FileWriter fw = new FileWriter(file)) {
            char[] buf = new char[size];
            fw.write(buf);
        }
    }
}
