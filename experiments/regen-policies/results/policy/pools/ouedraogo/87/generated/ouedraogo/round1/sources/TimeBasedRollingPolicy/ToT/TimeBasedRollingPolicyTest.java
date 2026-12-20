package ch.qos.logback.core.rolling;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.File;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link TimeBasedRollingPolicy}.
 *
 * The tests cover:
 * <ul>
 *   <li>start() – normal start, missing pattern, maxHistory handling</li>
 *   <li>stop() – asynchronous job waiting</li>
 *   <li>transformFileNamePattern2ZipEntry()</li>
 *   <li>getActiveFileName()</li>
 *   <li>rollover() – different compression modes and archive removal</li>
 *   <li>renameRawAndAsyncCompress()</li>
 *   <li>setter / getter pairs (maxHistory, cleanHistoryOnStart, totalSizeCap)</li>
 *   <li>toString()</li>
 * </ul>
 *
 * Only concrete classes from the supplied API are instantiated.
 * Helper stub implementations are provided for the interfaces
 * {@link TimeBasedFileNamingAndTriggeringPolicy} and {@link ArchiveRemover}.
 */
public class TimeBasedRollingPolicyTest {

    // -------------------------------------------------------------------------
    // Helper / stub implementations
    // -------------------------------------------------------------------------

    /** Minimal {@link Context} implementation – all methods are no‑ops. */
    private static class SimpleContext implements Context {
        @Override public String getName() { return "test"; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatusListener(ch.qos.logback.core.status.StatusListener listener) {}
        @Override public void removeStatusListener(ch.qos.logback.core.status.StatusListener listener) {}
        @Override public java.util.List<Status> getStatusManager() { return null; }
        @Override public void setStatusManager(StatusManager statusManager) {}
        @Override public void reset() {}
        @Override public void register(Object obj) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void pushObject(String key, Object value) {}
        @Override public Object popObject(String key) { return null; }
        @Override public void detachObject(String key) {}
        @Override public java.util.Map<String, Object> getCopyOfPropertyMap() { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMapString() { return null; }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
    }

    /** Stub {@link ArchiveRemover} that records invocations. */
    private static class TestArchiveRemover extends ContextAwareBase implements ArchiveRemover {

        volatile boolean cleanCalled = false;
        volatile Instant cleanInstant = null;

        @Override
        public void clean(Instant instant) {
            cleanCalled = true;
            cleanInstant = instant;
        }

        @Override
        public void setMaxHistory(int maxHistory) { /* no‑op */ }

        @Override
        public void setTotalSizeCap(long totalSizeCap) { /* no‑op */ }

        @Override
        public Future<?> cleanAsynchronously(Instant now) {
            cleanCalled = true;
            cleanInstant = now;
            return CompletableFuture.completedFuture(null);
        }
    }

    /** Stub {@link TimeBasedFileNamingAndTriggeringPolicy}. */
    private static class DummyTimeBasedPolicy<E> extends ContextAwareBase
            implements TimeBasedFileNamingAndTriggeringPolicy<E> {

        private TimeBasedRollingPolicy<E> tbrp;
        private String elapsedFile = "elapsed.log";
        private String currentFileWithoutComp = "current.log";
        private final ArchiveRemover remover = new TestArchiveRemover();
        private long currentTime = System.currentTimeMillis();
        private boolean started = false;

        @Override public void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<E> tbrp) {
            this.tbrp = tbrp;
        }

        @Override public String getElapsedPeriodsFileName() {
            return elapsedFile;
        }

        @Override public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return currentFileWithoutComp;
        }

        @Override public ArchiveRemover getArchiveRemover() {
            return remover;
        }

        @Override public long getCurrentTime() {
            return currentTime;
        }

        @Override public void setCurrentTime(long now) {
            this.currentTime = now;
        }

        @Override public boolean isTriggeringEvent(File activeFile, E event) {
            return false; // not needed for current tests
        }

        @Override public void start() { started = true; }

        @Override public void stop() { started = false; }

        @Override public boolean isStarted() { return started; }
    }

    /** Testable {@link Compressor} that records arguments passed to asyncCompress. */
    private static class TestCompressor extends Compressor {

        volatile String srcFile;
        volatile String targetFile;
        volatile String innerEntry;

        public TestCompressor(CompressionMode mode) {
            super(mode);
        }

        @Override
        public Future<?> asyncCompress(String nameOfFile2Compress,
                                       String nameOfCompressedFile,
                                       String innerEntryName) throws RolloverFailure {
            this.srcFile = nameOfFile2Compress;
            this.targetFile = nameOfCompressedFile;
            this.innerEntry = innerEntryName;
            return CompletableFuture.completedFuture(null);
        }
    }

    /** Testable {@link RenameUtil} that records rename calls. */
    private static class TestRenameUtil extends RenameUtil {

        volatile String src;
        volatile String target;

        @Override
        public void rename(String src, String target) throws RolloverFailure {
            this.src = src;
            this.target = target;
        }
    }

    // -------------------------------------------------------------------------
    // Test fixtures
    // -------------------------------------------------------------------------

    private TimeBasedRollingPolicy<Object> policy;
    private DummyTimeBasedPolicy<Object> dummyPolicy;
    private TestArchiveRemover testArchiveRemover;
    private TestCompressor testCompressor;
    private TestRenameUtil testRenameUtil;

    @Before
    public void setUp() throws Exception {
        policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new SimpleContext());

        dummyPolicy = new DummyTimeBasedPolicy<>();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(dummyPolicy);
    }

    @After
    public void tearDown() throws Exception {
        if (policy.isStarted()) {
            policy.stop();
        }
    }

    // -------------------------------------------------------------------------
    // start() related tests
    // -------------------------------------------------------------------------

    @Test
    public void start_WithValidPattern_InitialisesComponents() {
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log.gz"); // ZIP compression
        policy.start();

        assertTrue("Policy should be started", policy.isStarted());
        assertEquals("Compression mode should be ZIP",
                CompressionMode.ZIP, policy.getCompressionMode());

        // maxHistory default is UNBOUNDED_HISTORY → archiveRemover stays null
        assertNull("ArchiveRemover should be null when maxHistory is unbounded",
                getPrivateField(policy, "archiveRemover"));
    }

    @Test(expected = IllegalStateException.class)
    public void start_WithoutFileNamePattern_ThrowsException() {
        // No call to setFileNamePattern()
        policy.start(); // should throw IllegalStateException
    }

    @Test
    public void start_WithMaxHistory_InitialisesArchiveRemover() {
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        policy.setMaxHistory(3);
        policy.start();

        ArchiveRemover remover = (ArchiveRemover) getPrivateField(policy, "archiveRemover");
        assertNotNull("ArchiveRemover must be created when maxHistory is set", remover);
        // Verify that the remover received the configured maxHistory
        // (the stub does not expose it, we just ensure it is not null)
    }

    @Test
    public void start_WithCleanHistoryOnStart_TriggersAsyncClean() throws Exception {
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        policy.setMaxHistory(2);
        policy.setCleanHistoryOnStart(true);
        policy.start();

        Future<?> cleanFuture = (Future<?>) getPrivateField(policy, "cleanUpFuture");
        assertNotNull("cleanUpFuture must be set when cleanHistoryOnStart is true", cleanFuture);
        assertTrue("cleanUpFuture should be already completed", cleanFuture.isDone());
    }

    // -------------------------------------------------------------------------
    // transformFileNamePattern2ZipEntry()
    // -------------------------------------------------------------------------

    @Test
    public void transformFileNamePattern2ZipEntry_RemovesPathAndLeavesFileName() throws Exception {
        String pattern = "logs/dir/app-%d{yyyy-MM-dd}.log.gz";
        // Use reflection to invoke the protected method
        java.lang.reflect.Method m = TimeBasedRollingPolicy.class
                .getDeclaredMethod("transformFileNamePattern2ZipEntry", String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(policy, pattern);
        assertEquals("app-%d{yyyy-MM-dd}.log.gz", result);
    }

    // -------------------------------------------------------------------------
    // getActiveFileName()
    // -------------------------------------------------------------------------

    @Test
    public void getActiveFileName_UsesParentWhenSet() throws Exception {
        // Create a dummy parent appender that returns a non‑null file name
        FileAppender<Object> dummyAppender = new FileAppender<Object>() {
            @Override public String getFile() { return "parent.log"; }
        };
        policy.setParent(dummyAppender);
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        policy.start();

        String active = policy.getActiveFileName();
        assertEquals("parent.log", active);
    }

    @Test
    public void getActiveFileName_FallsBackToPolicyWhenParentMissing() {
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        policy.start();

        String active = policy.getActiveFileName();
        assertEquals(dummyPolicy.getCurrentPeriodsFileNameWithoutCompressionSuffix(), active);
    }

    // -------------------------------------------------------------------------
    // rollover()
    // -------------------------------------------------------------------------

    @Test
    public void rollover_WithNoCompressionAndNoParent_DoesNotRenameButCleansArchive() throws Exception {
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log"); // NONE compression
        policy.setMaxHistory(1);
        policy.start();

        // replace archive remover with a test double that records clean calls
        TestArchiveRemover remover = new TestArchiveRemover();
        setPrivateField(policy, "archiveRemover", remover);

        // invoke rollover
        policy.rollover();

        // No rename should happen – we cannot inspect directly, but we can ensure
        // that the remover was called.
        assertTrue("ArchiveRemover.cleanAsynchronously should have been invoked", remover.cleanCalled);
        assertNotNull("Instant passed to cleanAsynchronously must not be null", remover.cleanInstant);
    }

    @Test
    public void rollover_WithCompressionAndParent_PerformsRenameAndAsyncCompress() throws Exception {
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log.gz"); // ZIP compression
        // set a dummy parent so that getParentsRawFileProperty() returns a value
        FileAppender<Object> dummyAppender = new FileAppender<Object>() {
            @Override public String getFile() { return "parent.log"; }
        };
        policy.setParent(dummyAppender);
        policy.setMaxHistory(1);
        policy.start();

        // swap compressor and renameUtil with test doubles
        testCompressor = new TestCompressor(CompressionMode.ZIP);
        testRenameUtil = new TestRenameUtil();
        setPrivateField(policy, "compressor", testCompressor);
        setPrivateField(policy, "renameUtil", testRenameUtil);

        // invoke rollover
        policy.rollover();

        // Verify rename of the parent raw file to a temporary name
        assertEquals("parent.log", testRenameUtil.src);
        assertThat(testRenameUtil.target, containsString(".tmp"));

        // Verify asyncCompress was called with the temporary file as source
        assertEquals(testRenameUtil.target, testCompressor.srcFile);
        assertEquals("parent.log.gz", testCompressor.targetFile); // nameOfCompressedFile
        assertEquals("parent.log", testCompressor.innerEntry);
    }

    // -------------------------------------------------------------------------
    // renameRawAndAsyncCompress()
    // -------------------------------------------------------------------------

    @Test
    public void renameRawAndAsyncCompress_ProducesTmpFileAndCallsCompressor() throws Exception {
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log.gz");
        FileAppender<Object> dummyAppender = new FileAppender<Object>() {
            @Override public String getFile() { return "rawParent.log"; }
        };
        policy.setParent(dummyAppender);
        policy.start();

        testCompressor = new TestCompressor(CompressionMode.ZIP);
        testRenameUtil = new TestRenameUtil();
        setPrivateField(policy, "compressor", testCompressor);
        setPrivateField(policy, "renameUtil", testRenameUtil);

        // Directly call the package‑private method
        Future<?> f = policy.renameRawAndAsyncCompress("compressed.log.gz", "compressed.log");

        // Verify rename
        assertEquals("rawParent.log", testRenameUtil.src);
        assertThat(testRenameUtil.target, containsString(".tmp"));

        // Verify asyncCompress parameters
        assertEquals(testRenameUtil.target, testCompressor.srcFile);
        assertEquals("compressed.log.gz", testCompressor.targetFile);
        assertEquals("compressed.log", testCompressor.innerEntry);
        assertTrue("Future returned by renameRawAndAsyncCompress must be completed", f.isDone());
    }

    // -------------------------------------------------------------------------
    // Miscellaneous getters / setters
    // -------------------------------------------------------------------------

    @Test
    public void maxHistory_SetAndGet_Work() {
        policy.setMaxHistory(7);
        assertEquals(7, policy.getMaxHistory());
    }

    @Test
    public void cleanHistoryOnStart_SetAndGet_Work() {
        policy.setCleanHistoryOnStart(true);
        assertTrue(policy.isCleanHistoryOnStart());
        policy.setCleanHistoryOnStart(false);
        assertFalse(policy.isCleanHistoryOnStart());
    }

    @Test
    public void setTotalSizeCap_UpdatesInternalState() {
        FileSize size = new FileSize(10L * FileSize.MB_COEFFICIENT);
        policy.setTotalSizeCap(size);
        // Use reflection to read the private field
        FileSize actual = (FileSize) getPrivateField(policy, "totalSizeCap");
        assertEquals(size, actual);
    }

    @Test
    public void toString_ReturnsClassNameAndHashCode() {
        String s = policy.toString();
        assertThat(s, startsWith("c.q.l.core.rolling.TimeBasedRollingPolicy@"));
    }

    // -------------------------------------------------------------------------
    // stop() – ensures asynchronous jobs are awaited
    // -------------------------------------------------------------------------

    @Test
    public void stop_WaitsForCompressionFuture() throws Exception {
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log.gz");
        policy.start();

        // Provide a future that completes after a short delay
        CompletableFuture<Void> future = new CompletableFuture<>();
        setPrivateField(policy, "compressionFuture", future);

        // Run stop in a separate thread to avoid blocking the test forever
        Thread stopper = new Thread(() -> policy.stop());
        stopper.start();

        // Let the future complete
        future.complete(null);
        stopper.join(2000); // wait for stop() to finish

        assertFalse("Policy should be stopped", policy.isStarted());
    }

    // -------------------------------------------------------------------------
    // Utility methods for reflection access (allowed for testing private fields)
    // -------------------------------------------------------------------------

    private static Object getPrivateField(Object target, String name) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void setPrivateField(Object target, String name, Object value) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
