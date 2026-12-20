package ch.qos.logback.core.rolling;
import ch.qos.logback.core.FileAppender;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.rolling.helper.*;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicyTest {

    /* -------------------------------------------------------------
     * Helper / stub implementations required for the tests
     * ------------------------------------------------------------- */

    /** Minimal {@link Context} implementation – all methods are no‑ops. */
    private static class SimpleContext implements Context {
        @Override public String getName() { return "test"; }
        @Override public void setName(String name) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void addInstanceListener(Object listener) {}
        @Override public void removeInstanceListener(Object listener) {}
        @Override public StatusManager getStatusManager() { return null; }
    }

    /** Simple {@link ArchiveRemover} that records values set by the policy. */
    private static class DummyArchiveRemover implements ArchiveRemover {
        int maxHistory = CoreConstants.UNBOUNDED_HISTORY;
        long totalSizeCap = CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP;

        @Override public void clean(Instant instant) {}
        @Override public void setMaxHistory(int maxHistory) { this.maxHistory = maxHistory; }
        @Override public void setTotalSizeCap(long totalSizeCap) { this.totalSizeCap = totalSizeCap; }
        @Override public Future<?> cleanAsynchronously(Instant now) {
            return CompletableFuture.completedFuture(null);
        }

        // ContextAware methods – no‑op implementations
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** Stub {@link TimeBasedFileNamingAndTriggeringPolicy}. */
    private static class DummyTimeBasedPolicy implements TimeBasedFileNamingAndTriggeringPolicy<String> {
        private boolean started = false;
        private TimeBasedRollingPolicy<String> tbrp;
        private String elapsedFile = "log-2022-01-01.log";
        private String currentFile = "log-2022-01-02.log";
        private final DummyArchiveRemover remover = new DummyArchiveRemover();
        private long currentTime = System.currentTimeMillis();

        @Override public void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<String> t) { this.tbrp = t; }
        @Override public String getElapsedPeriodsFileName() { return elapsedFile; }
        @Override public String getCurrentPeriodsFileNameWithoutCompressionSuffix() { return currentFile; }
        @Override public ArchiveRemover getArchiveRemover() { return remover; }
        @Override public long getCurrentTime() { return currentTime; }
        @Override public void setCurrentTime(long now) { this.currentTime = now; }

        // LifeCycle
        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }

        // TriggeringPolicy
        @Override public boolean isTriggeringEvent(File activeFile, String event) { return false; }

        // ContextAware – no‑op
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** {@link Compressor} that records the arguments passed to asyncCompress. */
    private static class RecordingCompressor extends Compressor {
        String lastSrc;
        String lastTarget;
        String lastInnerEntry;

        public RecordingCompressor(CompressionMode mode) {
            super(mode);
        }

        @Override
        public Future<?> asyncCompress(String nameOfFile2Compress,
                                       String nameOfCompressedFile,
                                       String innerEntryName) throws RolloverFailure {
            this.lastSrc = nameOfFile2Compress;
            this.lastTarget = nameOfCompressedFile;
            this.lastInnerEntry = innerEntryName;
            return CompletableFuture.completedFuture(null);
        }
    }

    /** {@link RenameUtil} that records the rename operation. */
    private static class RecordingRenameUtil extends RenameUtil {
        String src;
        String target;

        @Override
        public void rename(String src, String target) throws RolloverFailure {
            this.src = src;
            this.target = target;
        }
    }

    /** Minimal {@link FileAppender} that supplies a raw file name. */
    private static class DummyFileAppender extends FileAppender<Object> {
        private final String fileName;

        DummyFileAppender(String fileName) {
            this.fileName = fileName;
        }

        @Override protected void append(Object eventObject) {}
        @Override public String getFile() { return fileName; }
        @Override public void start() {}
        @Override public void stop() {}
    }

    /* -------------------------------------------------------------
     * 1. Public method extraction (for documentation – not a test)
     * ------------------------------------------------------------- */
    // The public API of TimeBasedRollingPolicy<E> is:
    //   void start()
    //   void stop()
    //   void setTimeBasedFileNamingAndTriggeringPolicy(TimeBasedFileNamingAndTriggeringPolicy<E>)
    //   TimeBasedFileNamingAndTriggeringPolicy<E> getTimeBasedFileNamingAndTriggeringPolicy()
    //   void rollover() throws RolloverFailure
    //   String getActiveFileName()
    //   boolean isTriggeringEvent(File activeFile, E event)
    //   int getMaxHistory()
    //   void setMaxHistory(int maxHistory)
    //   boolean isCleanHistoryOnStart()
    //   void setCleanHistoryOnStart(boolean cleanHistoryOnStart)
    //   String toString()
    //   void setTotalSizeCap(FileSize totalSizeCap)

    /* -------------------------------------------------------------
     * 2. Basic test cases for each public method
     * ------------------------------------------------------------- */

    @Test(expected = IllegalStateException.class)
    public void start_withoutFileNamePattern_throws() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        // do NOT set a file name pattern
        policy.start(); // should throw IllegalStateException
    }

    @Test
    public void start_initializesComponents() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new SimpleContext());
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log"); // no compression suffix -> NONE
        DummyTimeBasedPolicy dummyTP = new DummyTimeBasedPolicy();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(dummyTP);

        policy.start();

        assertTrue("Policy should be started", policy.isStarted());
        assertSame("The supplied TimeBasedFileNamingAndTriggeringPolicy must be used",
                dummyTP, policy.getTimeBasedFileNamingAndTriggeringPolicy());
    }

    @Test
    public void getActiveFileName_returnsCurrentPeriodWhenParentIsNull() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new SimpleContext());
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        DummyTimeBasedPolicy dummyTP = new DummyTimeBasedPolicy();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(dummyTP);
        policy.start();

        String active = policy.getActiveFileName();
        assertEquals("When parent raw file is null, active file name must be the current period name",
                dummyTP.getCurrentPeriodsFileNameWithoutCompressionSuffix(), active);
    }

    @Test
    public void isTriggeringEvent_delegatesToUnderlyingPolicy() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new SimpleContext());
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        DummyTimeBasedPolicy dummyTP = new DummyTimeBasedPolicy() {
            @Override public boolean isTriggeringEvent(File activeFile, String event) {
                // return true only for a particular dummy condition
                return "trigger".equals(event);
            }
        };
        policy.setTimeBasedFileNamingAndTriggeringPolicy(dummyTP);
        policy.start();

        assertTrue(policy.isTriggeringEvent(new File("any.log"), "trigger"));
        assertFalse(policy.isTriggeringEvent(new File("any.log"), "nope"));
    }

    @Test
    public void getSetMaxHistory_works() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setMaxHistory(7);
        assertEquals(7, policy.getMaxHistory());
    }

    @Test
    public void getSetCleanHistoryOnStart_works() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setCleanHistoryOnStart(true);
        assertTrue(policy.isCleanHistoryOnStart());
        policy.setCleanHistoryOnStart(false);
        assertFalse(policy.isCleanHistoryOnStart());
    }

    @Test
    public void toString_containsClassNameAndHashCode() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        String s = policy.toString();
        assertTrue(s.contains("TimeBasedRollingPolicy@"));
    }

    @Test
    public void setTotalSizeCap_isStored() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        FileSize size = new FileSize(1024L);
        policy.setTotalSizeCap(size);
        // totalSizeCap is private – use reflection to verify
        try {
            Field f = TimeBasedRollingPolicy.class.getDeclaredField("totalSizeCap");
            f.setAccessible(true);
            FileSize stored = (FileSize) f.get(policy);
            assertEquals(1024L, stored.getSize());
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    /* -------------------------------------------------------------
     * 3. Edge‑case / exception tests
     * ------------------------------------------------------------- */

    @Test
    public void start_withTotalSizeCapButUnboundedHistory_logsWarningButContinues() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new SimpleContext());
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        policy.setTotalSizeCap(new FileSize(2048L)); // set a cap
        // maxHistory remains UNBOUNDED_HISTORY (default)
        DummyTimeBasedPolicy dummyTP = new DummyTimeBasedPolicy();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(dummyTP);
        // should not throw
        policy.start();
        assertTrue(policy.isStarted());
    }

    @Test
    public void rollover_withoutCompression_andWithoutParent_doesNothingSpecial() throws Exception {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new SimpleContext());
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log"); // compression NONE
        DummyTimeBasedPolicy dummyTP = new DummyTimeBasedPolicy();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(dummyTP);
        policy.start();

        // No parent → getParentsRawFileProperty() returns null
        policy.rollover(); // should complete without exception
    }

    @Test
    public void rollover_withCompressionAndParent_usesRenameAndAsyncCompress() throws Exception {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new SimpleContext());
        // pattern ending with .gz forces GZ compression mode
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log.gz");
        DummyTimeBasedPolicy dummyTP = new DummyTimeBasedPolicy();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(dummyTP);

        // set a dummy parent that supplies a raw file name
        DummyFileAppender parent = new DummyFileAppender("parent.log");
        policy.setParent(parent);

        // inject recording compressor and rename util via reflection
        RecordingCompressor recComp = new RecordingCompressor(CompressionMode.GZ);
        RecordingRenameUtil recRename = new RecordingRenameUtil();

        setPrivateField(policy, "compressor", recComp);
        setPrivateField(policy, "renameUtil", recRename);

        policy.start();

        // invoke rollover – it should trigger renameRawAndAsyncCompress
        policy.rollover();

        // verify that rename was called with the parent's raw file as source
        assertEquals("parent.log", recRename.src);
        assertTrue("Target name should contain a '.tmp' suffix", recRename.target.contains(".tmp"));

        // verify asyncCompress arguments
        assertEquals(recRename.target, recComp.lastSrc); // file that was renamed
        assertEquals(policy.fileNamePatternWithoutCompSuffix.convert(new java.util.Date()), recComp.lastTarget);
        // inner entry name is the stem of the elapsed period file
        String expectedStem = FileFilterUtil.afterLastSlash(dummyTP.getElapsedPeriodsFileName());
        assertEquals(expectedStem, recComp.lastInnerEntry);
    }

    @Test
    public void setMaxHistory_createsArchiveRemover_andRespectsCleanHistoryOnStart() throws Exception {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new SimpleContext());
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        policy.setMaxHistory(3);
        policy.setCleanHistoryOnStart(true);
        DummyTimeBasedPolicy dummyTP = new DummyTimeBasedPolicy();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(dummyTP);
        policy.start();

        // archiveRemover should have been created and configured
        Field arField = TimeBasedRollingPolicy.class.getDeclaredField("archiveRemover");
        arField.setAccessible(true);
        DummyArchiveRemover remover = (DummyArchiveRemover) arField.get(policy);
        assertNotNull("ArchiveRemover must be instantiated when maxHistory is set", remover);
        assertEquals(3, remover.maxHistory);
        // totalSizeCap should be passed (default UNBOUNDED_TOTAL_SIZE_CAP)
        assertEquals(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP, remover.totalSizeCap);

        // cleanUpFuture should be non‑null because cleanHistoryOnStart is true
        Field cuField = TimeBasedRollingPolicy.class.getDeclaredField("cleanUpFuture");
        cuField.setAccessible(true);
        Future<?> future = (Future<?>) cuField.get(policy);
        assertNotNull("cleanUpFuture must be set when cleanHistoryOnStart=true", future);
        assertTrue("cleanUpFuture should already be completed", future.isDone());
    }

    @Test
    public void transformFileNamePattern2ZipEntry_returnsFileNameAfterLastSlash() throws Exception {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        // use reflection to invoke the private method
        java.lang.reflect.Method m = TimeBasedRollingPolicy.class
                .getDeclaredMethod("transformFileNamePattern2ZipEntry", String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(policy, "some/dir/app.log.gz");
        assertEquals("app.log.gz", result);
    }

    /* -------------------------------------------------------------
     * Helper to set private fields via reflection
     * ------------------------------------------------------------- */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
