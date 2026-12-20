package ch.qos.logback.core.rolling.helper;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.FileSize;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemoverTest {

    private File tempDir;

    @Before
    public void setUp() throws IOException {
        tempDir = File.createTempFile("tbar", "dir");
        assertTrue(tempDir.delete());
        assertTrue(tempDir.mkdir());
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

    /**
     * Helper subclass that lets us inject a deterministic {@link #getFilesInPeriod(Instant)} result
     * and suppress the noisy {@code addInfo}/{@code addWarn} output.
     */
    private static class TestableTimeBasedArchiveRemover extends TimeBasedArchiveRemover {

        private final Map<Instant, File[]> filesByInstant = new HashMap<>();

        TestableTimeBasedArchiveRemover() {
            // pattern and rolling calendar are never used because we override getFilesInPeriod.
            super(new FileNamePattern("dummy", null), new RollingCalendar("yyyy-MM-dd"));
        }

        void setFilesForInstant(Instant instant, File... files) {
            filesByInstant.put(instant, files);
        }

        @Override
        protected File[] getFilesInPeriod(Instant instant) {
            return filesByInstant.getOrDefault(instant, new File[0]);
        }

        // suppress logging – we do not want test output clutter
        @Override
        public void addInfo(String msg) { /* no‑op */ }

        @Override
        public void addWarn(String msg) { /* no‑op */ }
    }

    /**
     * Simple {@link RollingCalendar} stub that returns a fixed value for
     * {@link RollingCalendar#periodBarriersCrossed(long, long)}.
     */
    private static class StubRollingCalendar extends RollingCalendar {
        private final long fixedBarriers;

        StubRollingCalendar(long fixedBarriers) {
            super("yyyy-MM-dd");
            this.fixedBarriers = fixedBarriers;
        }

        @Override
        public long periodBarriersCrossed(long start, long end) {
            return fixedBarriers;
        }
    }

    @Test
    public void testCheckAndDeleteFileDeletesExistingFile() throws IOException {
        File file = File.createTempFile("tbar", ".tmp", tempDir);
        assertTrue(file.exists());

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                new FileNamePattern("dummy", null),
                new RollingCalendar("yyyy-MM-dd"));
        // suppress log output
        remover.addInfo("suppress");
        boolean result = remover.checkAndDeleteFile(file);
        assertTrue("File should be deleted", result);
        assertFalse("File must not exist after deletion", file.exists());
    }

    @Test
    public void testCheckAndDeleteFileNonExistingFile() {
        File file = new File(tempDir, "nonexistent.log");
        assertFalse(file.exists());

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                new FileNamePattern("dummy", null),
                new RollingCalendar("yyyy-MM-dd"));
        boolean result = remover.checkAndDeleteFile(file);
        assertFalse("Deletion should fail for non‑existent file", result);
    }

    @Test
    public void testRemoveFolderIfEmptyDeletesUpToDepthThree() throws IOException {
        // create a three‑level empty directory hierarchy: tempDir/a/b/c
        File a = new File(tempDir, "a");
        File b = new File(a, "b");
        File c = new File(b, "c");
        assertTrue(c.mkdirs());

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                new FileNamePattern("dummy", null),
                new RollingCalendar("yyyy-MM-dd"));
        remover.removeFolderIfEmpty(c);

        // all three directories should be gone, but the top‑level tempDir must stay
        assertFalse("c should be removed", c.exists());
        assertFalse("b should be removed", b.exists());
        assertFalse("a should be removed", a.exists());
        assertTrue("tempDir must still exist", tempDir.exists());
    }

    @Test
    public void testRemoveFolderIfEmptyStopsAtDepthThree() throws IOException {
        // create a four‑level empty hierarchy: tempDir/a/b/c/d
        File a = new File(tempDir, "a");
        File b = new File(a, "b");
        File c = new File(b, "c");
        File d = new File(c, "d");
        assertTrue(d.mkdirs());

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                new FileNamePattern("dummy", null),
                new RollingCalendar("yyyy-MM-dd"));
        remover.removeFolderIfEmpty(d);

        // deepest three (d, c, b) are removed; a remains.
        assertFalse(d.exists());
        assertFalse(c.exists());
        assertFalse(b.exists());
        assertTrue(a.exists());
        assertTrue(tempDir.exists());
    }

    @Test
    public void testCapTotalSizeDeletesFilesWhenOverCap() throws IOException {
        // create three files with known sizes
        File f1 = new File(tempDir, "f1.log");
        File f2 = new File(tempDir, "f2.log");
        File f3 = new File(tempDir, "f3.log");
        writeBytes(f1, 200); // 200 bytes
        writeBytes(f2, 300); // 300 bytes
        writeBytes(f3, 600); // 600 bytes

        Instant now = Instant.now();
        Instant earlier = now.minusSeconds(10);
        Instant earliest = now.minusSeconds(20);

        TestableTimeBasedArchiveRemover remover = new TestableTimeBasedArchiveRemover();
        remover.setMaxHistory(3);
        remover.setTotalSizeCap(800); // total allowed size

        // map each instant to a single file
        remover.setFilesForInstant(now, f3);          // newest, biggest
        remover.setFilesForInstant(earlier, f2);
        remover.setFilesForInstant(earliest, f1);

        remover.capTotalSize(now);

        // Expected behaviour:
        // cumulative size order: f3 (600) -> total 600 (still under 800)
        // then f2 (300) -> total 900 > 800 => f2 should be deleted
        // then f1 (200) -> total would be 1100 > 800 => f1 should be deleted
        assertTrue("f3 must stay (size fits within cap)", f3.exists());
        assertFalse("f2 must be deleted", f2.exists());
        assertFalse("f1 must be deleted", f1.exists());
    }

    private void writeBytes(File file, int size) throws IOException {
        byte[] data = new byte[size];
        java.nio.file.Files.write(file.toPath(), data);
    }

    @Test
    public void testComputeElapsedPeriodsSinceLastCleanFirstInvocation() {
        long fakeBarriers = 20L; // simulate 20 periods crossed
        StubRollingCalendar rc = new StubRollingCalendar(fakeBarriers);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                new FileNamePattern("dummy", null), rc);

        // first call – lastHeartBeat is UNINITIALIZED
        int elapsed = remover.computeElapsedPeriodsSinceLastClean(Instant.now().toEpochMilli());

        // The method caps the value at MAX_VALUE_FOR_INACTIVITY_PERIODS (= 14*24)
        int expected = (int) Math.min(fakeBarriers,
                TimeBasedArchiveRemover.MAX_VALUE_FOR_INACTIVITY_PERIODS);
        assertEquals(expected, elapsed);
    }

    @Test
    public void testComputeParentCleaningFlagDetectsSlashInPattern() {
        // pattern contains a '/' after the date token, forcing parent cleaning
        String pattern = "logs/%d{yyyy/MM/dd}/app.log";
        FileNamePattern fnp = new FileNamePattern(pattern, null);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp,
                new RollingCalendar("yyyy-MM-dd"));
        // invoke the protected method via reflection
        boolean flag = remover.computeParentCleaningFlag(fnp);
        assertTrue("Pattern contains '/' so parent cleaning flag must be true", flag);
    }

    @Test
    public void testCleanPeriodInvokesParentCleaningWhenNeeded() throws IOException {
        // Build a file inside a sub‑directory to test parent removal
        File subDir = new File(tempDir, "sub");
        assertTrue(subDir.mkdir());
        File targetFile = new File(subDir, "log.txt");
        assertTrue(targetFile.createNewFile());

        Instant instant = Instant.now();

        TestableTimeBasedArchiveRemover remover = new TestableTimeBasedArchiveRemover() {
            @Override
            protected boolean computeParentCleaningFlag(FileNamePattern fp) {
                // force parent cleaning to true for this test
                return true;
            }
        };
        remover.parentClean = true; // make the flag visible (field is final, so we use reflection)
        // set the mapping so that cleanPeriod sees the file
        remover.setFilesForInstant(instant, targetFile);

        // invoke cleanPeriod – it should delete the file and then the empty parent directory
        remover.cleanPeriod(instant);

        assertFalse("File must be deleted", targetFile.exists());
        assertFalse("Parent directory must be removed because it became empty", subDir.exists());
    }

    @Test
    public void testGetParentDirReturnsCorrectParent() {
        File file = new File("/tmp/some/dir/file.log");
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                new FileNamePattern("dummy", null),
                new RollingCalendar("yyyy-MM-dd"));
        File parent = remover.getParentDir(file);
        assertEquals(new File("/tmp/some/dir"), parent);
    }

    @Test
    public void testCleanAsynchronouslyExecutesRunnable() throws Exception {
        // This test only verifies that cleanAsynchronously returns a non‑null Future.
        // The actual asynchronous execution is exercised by the Runnable's run method.
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                new FileNamePattern("dummy", null),
                new RollingCalendar("yyyy-MM-dd")) {
            @Override
            public void addInfo(String msg) { /* suppress */ }
        };
        // Provide a minimal Context that returns a single‑thread executor.
        remover.setContext(new SimpleContext());

        Instant now = Instant.now();
        Future<?> future = remover.cleanAsynchronously(now);
        assertNotNull("Future must not be null", future);
        // Wait for the task to complete
        future.get();
        // No assertions on side‑effects – we only needed to make sure no exception is thrown.
    }

    /**
     * Very small {@link Context} implementation sufficient for {@code cleanAsynchronously}.
     */
    private static class SimpleContext implements ch.qos.logback.core.Context {
        private final java.util.concurrent.ExecutorService executor =
                java.util.concurrent.Executors.newSingleThreadExecutor();

        @Override
        public String getName() { return "simple"; }

        @Override
        public void setName(String name) { }

        @Override
        public void start() { }

        @Override
        public void stop() {
            executor.shutdownNow();
        }

        @Override
        public boolean isStarted() { return true; }

        @Override
        public void addStatus(Status status) { }

        @Override
        public void addInfo(String msg) { }

        @Override
        public void addInfo(String msg, Throwable ex) { }

        @Override
        public void addWarn(String msg) { }

        @Override
        public void addWarn(String msg, Throwable ex) { }

        @Override
        public void addError(String msg) { }

        @Override
        public void addError(String msg, Throwable ex) { }

        @Override
        public StatusManager getStatusManager() { return null; }

        @Override
        public void register(Object obj) { }

        @Override
        public void deregister(Object obj) { }

        @Override
        public java.util.List<Object> getObject(String key) { return null; }

        @Override
        public java.util.List<Object> getCopyOfObjectList() { return null; }

        @Override
        public java.util.Map<String, Object> getObjectMap() { return null; }

        @Override
        public java.util.List<ch.qos.logback.core.spi.LifeCycle> getLifeCycleList() { return null; }

        @Override
        public java.util.List<ch.qos.logback.core.spi.LifeCycle> getCopyOfLifeCycleList() { return null; }

        @Override
        public java.util.List<ch.qos.logback.core.spi.LifeCycle> getCopyOfResettableList() { return null; }

        @Override
        public java.util.List<ch.qos.logback.core.spi.LifeCycle> getCopyOfShutdownHookList() { return null; }

        @Override
        public java.util.List<ch.qos.logback.core.spi.LifeCycle> getCopyOfListenerList() { return null; }

        @Override
        public java.util.List<ch.qos.logback.core.spi.LifeCycle> getCopyOfLogbackListenerList() { return null; }

        @Override
        public java.util.List<ch.qos.logback.core.spi.LifeCycle> getCopyOfTurboFilterList() { return null; }

        @Override
        public java.util.List<ch.qos.logback.core.spi.LifeCycle> getCopyOfAppenderList() { return null; }

        @Override
        public java.util.List<ch.qos.logback.core.spi.LifeCycle> getCopyOfEncoderList() { return null; }

        @Override
        public java.util.List<ch.qos.logback.core.spi.LifeCycle> getCopyOfLayoutList() { return null; }

        @Override
        public java.util.List<ch.qos.logback.core.spi.LifeCycle> getCopyOfFilterList() { return null; }

        @Override
        public java.util.List<ch.qos.logback.core.spi.LifeCycle> getCopyOfContextAwareList() { return null; }

        @Override
        public java.util.List<ch.qos.logback.core.spi.LifeCycle> getCopyOfComponentList() { return null; }

        @Override
        public java.util.List<ch.qos.logback.core.spi.LifeCycle> getCopyOfServiceList() { return null; }

        @Override
        public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }

        @Override
        public java.util.Map<String, String> getCopyOfPropertyMap(String prefix) { return null; }

        @Override
        public String getProperty(String key) { return null; }

        @Override
        public String getProperty(String key, String defaultValue) { return defaultValue; }

        @Override
        public void putProperty(String key, String value) { }

        @Override
        public java.util.concurrent.ExecutorService getExecutorService() { return executor; }

        @Override
        public java.util.concurrent.ExecutorService getAlternateExecutorService() { return executor; }

        @Override
        public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }

        @Override
        public java.util.concurrent.ScheduledExecutorService getAlternateScheduledExecutorService() { return null; }
    }
}
