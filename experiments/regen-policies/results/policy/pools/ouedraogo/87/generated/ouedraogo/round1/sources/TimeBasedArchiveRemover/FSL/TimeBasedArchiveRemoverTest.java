package ch.qos.logback.core.rolling.helper;
import ch.qos.logback.core.status.StatusManager;


import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.TimeZone;
import java.util.Locale;
import java.util.concurrent.Future;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * Unit tests for {@link TimeBasedArchiveRemover}.
 *
 * The tests cover:
 * <ul>
 *   <li>parent‑clean flag computation (with and without sub‑folders)</li>
 *   <li>deleting a file that matches a period</li>
 *   <li>parent folder removal when it becomes empty</li>
 *   <li>size‑capping logic (capTotalSize)</li>
 *   <li>elapsed‑period calculation for first and subsequent clean runs</li>
 *   <li>the asynchronous runnable behaviour</li>
 *   <li>private helper methods via reflection (checkAndDeleteFile)</li>
 * </ul>
 */
public class TimeBasedArchiveRemoverTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    /** Simple {@link Context} implementation – all methods are no‑ops. */
    private static class DummyContext implements Context {
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public StatusManager getStatusManager() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addLifeCycleListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void removeLifeCycleListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void register(Object o) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void addInstanceListener(ch.qos.logback.core.spi.InstanceListener listener) {}
        @Override public void removeInstanceListener(ch.qos.logback.core.spi.InstanceListener listener) {}
        @Override public void addTurboFilter(ch.qos.logback.classic.turbo.TurboFilter tf) {}
        @Override public void resetTurboFilters() {}
        @Override public java.util.List<ch.qos.logback.classic.turbo.TurboFilter> getTurboFilterList() { return java.util.Collections.emptyList(); }
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void setContextBaseClassLoader(ClassLoader classLoader) {}
        @Override public ClassLoader getContextBaseClassLoader() { return null; }
        @Override public void setThreadName(String threadName) {}
        @Override public String getThreadName() { return null; }
        @Override public void setFrameworkPackages(String... packages) {}
        @Override public String[] getFrameworkPackages() { return new String[0]; }
        @Override public void setPackagingDataEnabled(boolean isEnabled) {}
    }

    /**
     * A RollingCalendar that implements {@code periodBarriersCrossed} and
     * {@code getEndOfNextNthPeriod} in a deterministic way based on days.
     */
    private static class TestRollingCalendar extends RollingCalendar {
        private static final long MILLIS_IN_DAY = CoreConstants.MILLIS_IN_ONE_DAY;

        public TestRollingCalendar(String pattern) {
            super(pattern);
        }

        @Override
        public long periodBarriersCrossed(long start, long end) {
            // simple day based calculation
            return Math.max(0, (end - start) / MILLIS_IN_DAY);
        }

        @Override
        public Instant getEndOfNextNthPeriod(Instant instant, int periods) {
            // return the instant shifted by {@code periods} days
            long shifted = instant.toEpochMilli() + periods * MILLIS_IN_DAY;
            return Instant.ofEpochMilli(shifted);
        }
    }

    /**
     * Helper that creates a temporary file with the given size (in bytes)
     * inside {@code baseDir} and returns the {@link File} object.
     */
    private File createTempFile(File baseDir, String name, int size) throws IOException {
        File f = new File(baseDir, name);
        try (FileOutputStream out = new FileOutputStream(f)) {
            byte[] data = new byte[size];
            out.write(data);
        }
        return f;
    }

    @Test
    public void testParentCleaningFlag_trueWhenPatternContainsSlash() {
        // pattern contains a '/' inside the date part
        String pattern = "logs/%d{yyyy/MM/dd}/app.log";
        FileNamePattern fnp = new FileNamePattern(pattern, new DummyContext());

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp,
                new TestRollingCalendar("yyyy-MM-dd"));
        assertTrue("parentClean must be true when pattern contains '/'", remover.parentClean);
    }

    @Test
    public void testParentCleaningFlag_falseWhenPatternHasNoSlash() {
        String pattern = "app-%d{yyyy-MM-dd}.log";
        FileNamePattern fnp = new FileNamePattern(pattern, new DummyContext());

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp,
                new TestRollingCalendar("yyyy-MM-dd"));
        assertFalse("parentClean must be false when pattern has no '/'", remover.parentClean);
    }

    @Test
    public void testCleanPeriodDeletesFileAndParentIfEmpty() throws Exception {
        // Create a sub‑directory that will be the parent of the rolled file
        File subDir = tmp.newFolder("sub");
        String fileName = "log-2023-01-01.log";
        File logFile = createTempFile(subDir, fileName, 10);
        assertTrue("log file must exist before cleaning", logFile.exists());

        // pattern that points to the sub‑directory
        String pattern = "sub/%d{yyyy-MM-dd}.log";
        FileNamePattern fnp = new FileNamePattern(pattern, new DummyContext());
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp,
                new TestRollingCalendar("yyyy-MM-dd"));

        // verify parentClean is true for this pattern
        assertTrue(remover.parentClean);

        // Build the instant that matches the file name
        ZonedDateTime zdt = ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneId.systemDefault());
        Instant instant = zdt.toInstant();

        // invoke cleanPeriod – this should delete the file and then the empty sub‑directory
        remover.cleanPeriod(instant);

        assertFalse("log file should have been deleted", logFile.exists());
        assertFalse("parent directory should have been removed because it is empty", subDir.exists());
    }

    @Test
    public void testCleanPeriodDeletesOnlyFileWhenParentNotEmpty() throws Exception {
        // Create a parent directory containing two files – one that matches the pattern and one that does not
        File parent = tmp.newFolder("parent");
        File matching = createTempFile(parent, "log-2023-01-01.log", 10);
        File other = createTempFile(parent, "unrelated.txt", 10);
        assertTrue(matching.exists());
        assertTrue(other.exists());

        String pattern = "parent/%d{yyyy-MM-dd}.log";
        FileNamePattern fnp = new FileNamePattern(pattern, new DummyContext());
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp,
                new TestRollingCalendar("yyyy-MM-dd"));

        // parentClean will be true because of the '/' in the pattern
        assertTrue(remover.parentClean);

        ZonedDateTime zdt = ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneId.systemDefault());
        Instant instant = zdt.toInstant();

        remover.cleanPeriod(instant);

        assertFalse("matching file must be removed", matching.exists());
        assertTrue("non‑matching file must stay", other.exists());
        // parent directory must still exist because it is not empty
        assertTrue("parent directory must remain because it still contains a file", parent.isDirectory());
    }

    @Test
    public void testCapTotalSizeDeletesFilesWhenSizeExceedsCap() throws Exception {
        // Create three files of known size
        File dir = tmp.newFolder("sizeCap");
        File f1 = createTempFile(dir, "log-2023-01-01.log", 30); // 30 bytes
        File f2 = createTempFile(dir, "log-2023-01-02.log", 30); // 30 bytes
        File f3 = createTempFile(dir, "log-2023-01-03.log", 30); // 30 bytes

        // pattern that matches the files above
        String pattern = "sizeCap/%d{yyyy-MM-dd}.log";
        FileNamePattern fnp = new FileNamePattern(pattern, new DummyContext());

        // Use a rolling calendar that returns the same instant for any offset – this keeps the test simple
        RollingCalendar calendar = new TestRollingCalendar("yyyy-MM-dd") {
            @Override
            public Instant getEndOfNextNthPeriod(Instant instant, int periods) {
                // All offsets map to the same instant (today)
                return Instant.ofEpochMilli(0L);
            }
        };

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, calendar);
        remover.setMaxHistory(10);
        // totalSizeCap = 50 bytes – after adding the three 30‑byte files we exceed the cap
        remover.setTotalSizeCap(50L);

        Instant now = Instant.now();
        remover.capTotalSize(now);

        // At least two files must have been removed to get total size ≤ 50
        long remainingSize = 0;
        for (File f : new File[]{f1, f2, f3}) {
            if (f.exists()) {
                remainingSize += f.length();
            }
        }
        assertThat("remaining total size must be less than or equal to the cap",
                remainingSize, lessThanOrEqualTo(50L));
    }

    @Test
    public void testComputeElapsedPeriodsSinceLastClean_firstInvocation() {
        String pattern = "app-%d{yyyy-MM-dd}.log";
        FileNamePattern fnp = new FileNamePattern(pattern, new DummyContext());

        // Use a calendar that counts days
        TestRollingCalendar calendar = new TestRollingCalendar("yyyy-MM-dd");
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, calendar);

        // Simulate the first clean – lastHeartBeat is UNINITIALIZED
        long nowInMillis = Instant.now().toEpochMilli();
        int periods = remover.computeElapsedPeriodsSinceLastClean(nowInMillis);

        // With our TestRollingCalendar the method computes:
        // periodBarriersCrossed(now, now + 32 days) == 32
        // and the max allowed is 336, so we expect 32
        assertEquals("First invocation should report 32 periods (32‑day tolerance)", 32, periods);
    }

    @Test
    public void testComputeElapsedPeriodsSinceLastClean_subsequentInvocation() {
        String pattern = "app-%d{yyyy-MM-dd}.log";
        FileNamePattern fnp = new FileNamePattern(pattern, new DummyContext());

        TestRollingCalendar calendar = new TestRollingCalendar("yyyy-MM-dd");
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, calendar);

        // set a known lastHeartBeat value (2 days ago)
        Instant twoDaysAgo = Instant.now().minusSeconds(2 * CoreConstants.MILLIS_IN_ONE_DAY / 1000);
        remover.lastHeartBeat = twoDaysAgo.toEpochMilli();

        // now is "now"
        long nowInMillis = Instant.now().toEpochMilli();
        int periods = remover.computeElapsedPeriodsSinceLastClean(nowInMillis);

        // Expected: 2 days crossed
        assertEquals("Subsequent invocation should report 2 periods", 2, periods);
    }

    @Test
    public void testArchiveRemoverRunnableRunsCleanAndCapTotalSize() throws Exception {
        // Pattern with a sub‑folder – ensures parentClean = true
        String pattern = "sub/%d{yyyy-MM-dd}.log";
        FileNamePattern fnp = new FileNamePattern(pattern, new DummyContext());

        // Create a matching file that will be deleted by the clean run
        File subDir = tmp.newFolder("sub");
        File logFile = createTempFile(subDir, "log-" + ZonedDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd")) + ".log", 10);
        assertTrue(logFile.exists());

        // Calendar that returns the instant that matches the file name
        TestRollingCalendar calendar = new TestRollingCalendar("yyyy-MM-dd");

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, calendar);
        remover.setMaxHistory(5);
        remover.setTotalSizeCap(5L); // tiny cap to force size‑capping

        // Build the runnable with "now"
        Instant now = Instant.now();
        TimeBasedArchiveRemover.ArchiveRemoverRunnable runnable = remover.new ArchiveRemoverRunnable(now);

        // Run synchronously – it will invoke clean() and then capTotalSize()
        runnable.run();

        // After clean() the file should be gone (parentClean true => folder also gone)
        assertFalse("Log file must be deleted by clean()", logFile.exists());
        assertFalse("Parent folder must be deleted because it became empty", subDir.exists());
    }

    @Test
    public void testCheckAndDeleteFile_privateMethodViaReflection() throws Exception {
        // Create a temporary file
        File f = createTempFile(tmp.getRoot(), "temp.txt", 1);
        assertTrue(f.exists());

        String pattern = "app-%d{yyyy-MM-dd}.log";
        FileNamePattern fnp = new FileNamePattern(pattern, new DummyContext());
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, new TestRollingCalendar("yyyy-MM-dd"));

        java.lang.reflect.Method m = TimeBasedArchiveRemover.class.getDeclaredMethod("checkAndDeleteFile", File.class);
        m.setAccessible(true);

        // Successful deletion
        Boolean result = (Boolean) m.invoke(remover, f);
        assertTrue("checkAndDeleteFile should return true for an existing file", result);
        assertFalse("File must be gone after successful deletion", f.exists());

        // Deleting a non‑existent file should return false
        Boolean result2 = (Boolean) m.invoke(remover, f);
        assertFalse("checkAndDeleteFile should return false for non‑existent file", result2);

        // Deleting a null reference should also return false
        Boolean result3 = (Boolean) m.invoke(remover, (Object) null);
        assertFalse("checkAndDeleteFile should return false for null argument", result3);
    }

    @Test
    public void testGetParentDir_returnsCorrectParent() {
        File file = new File("/tmp/some/dir/file.log");
        String pattern = "app-%d{yyyy-MM-dd}.log";
        FileNamePattern fnp = new FileNamePattern(pattern, new DummyContext());
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, new TestRollingCalendar("yyyy-MM-dd"));

        File parent = remover.getParentDir(file);
        assertEquals(new File("/tmp/some/dir"), parent);
    }

    @Test
    public void testToStringReturnsClassName() {
        String pattern = "app-%d{yyyy-MM-dd}.log";
        FileNamePattern fnp = new FileNamePattern(pattern, new DummyContext());
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, new TestRollingCalendar("yyyy-MM-dd"));
        assertEquals("c.q.l.core.rolling.helper.TimeBasedArchiveRemover", remover.toString());
    }

    @Test
    public void testCleanInvokesCleanPeriodForEachElapsedPeriod() {
        // Use a calendar that pretends 3 periods have elapsed
        RollingCalendar calendar = new TestRollingCalendar("yyyy-MM-dd") {
            @Override
            public int periodBarriersCrossed(long start, long end) {
                return 3; // force three elapsed periods
            }

            @Override
            public Instant getEndOfNextNthPeriod(Instant instant, int periods) {
                // return a distinct instant for each offset for verification
                return Instant.ofEpochMilli(periods * 1000L);
            }
        };

        String pattern = "app-%d{yyyy-MM-dd}.log";
        FileNamePattern fnp = new FileNamePattern(pattern, new DummyContext());
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, calendar);
        remover.setMaxHistory(0); // offset calculation not relevant for this test

        // Spy on the protected method getFilesInPeriod via subclassing
        TimeBasedArchiveRemover spyRemover = new TimeBasedArchiveRemover(fnp, calendar) {
            int callCount = 0;

            @Override
            protected File[] getFilesInPeriod(Instant instant) {
                callCount++;
                // return empty array – we only care about the number of calls
                return new File[0];
            }

            int getCallCount() {
                return callCount;
            }
        };

        spyRemover.clean(Instant.now());

        // The clean method should have invoked getFilesInPeriod three times (once per elapsed period)
        assertEquals("clean() should process three elapsed periods", 3, ((TimeBasedArchiveRemover) spyRemover).getCallCount());
    }

    @Test
    public void testCleanAsynchronouslyReturnsFuture() throws Exception {
        String pattern = "app-%d{yyyy-MM-dd}.log";
        FileNamePattern fnp = new FileNamePattern(pattern, new DummyContext());

        // Use a simple rolling calendar – we do not care about its behaviour for this test
        TestRollingCalendar calendar = new TestRollingCalendar("yyyy-MM-dd");
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, calendar);

        // Provide a dummy Context that supplies a single‑thread executor
        Context dummyContext = new DummyContext() {
            @Override public java.util.concurrent.ExecutorService getExecutorService() {
                return java.util.concurrent.Executors.newSingleThreadExecutor();
            }

            @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() {
                return java.util.concurrent.Executors.newSingleThreadExecutor();
            }
        };
        remover.setContext(dummyContext);

        Instant now = Instant.now();
        Future<?> future = remover.cleanAsynchronously(now);
        assertNotNull("cleanAsynchronously must return a non‑null Future", future);
        // Wait for completion to ensure no exceptions were thrown
        future.get(); // will re‑throw any exception from the runnable
    }
}
