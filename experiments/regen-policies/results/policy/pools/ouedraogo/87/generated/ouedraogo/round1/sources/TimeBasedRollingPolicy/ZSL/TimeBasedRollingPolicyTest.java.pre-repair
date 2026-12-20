package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.File;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicyTest {

    private TimeBasedRollingPolicy<String> policy;
    private SimpleContext context;

    @Before
    public void setUp() {
        policy = new TimeBasedRollingPolicy<>();
        context = new SimpleContext();
        policy.setContext(context);
    }

    @After
    public void tearDown() {
        if (policy.isStarted()) {
            policy.stop();
        }
    }

    /*** Helper stubs ***/

    /** Minimal Context implementation – all methods are no‑ops. */
    private static class SimpleContext implements Context {
        @Override public String getName() { return "test"; }
        @Override public void setName(String name) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void removeObject(String key) {}
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public StatusManager getStatusManager() { return null; }
    }

    /** Stub ArchiveRemover that records calls. */
    private static class StubArchiveRemover implements ArchiveRemover {
        boolean cleanCalled = false;
        int maxHistorySet = -1;
        long totalSizeCapSet = -1L;

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        @Override public void setMaxHistory(int maxHistory) {
            this.maxHistorySet = maxHistory;
        }

        @Override public void setTotalSizeCap(long totalSizeCap) {
            this.totalSizeCapSet = totalSizeCap;
        }

        @Override public void clean(Instant instant) {
            cleanCalled = true;
        }

        @Override public Future<?> cleanAsynchronously(Instant now) {
            cleanCalled = true;
            return CompletableFuture.completedFuture(null);
        }
    }

    /** Stub implementation of the time‑based naming & triggering policy. */
    private static class StubTimeBasedPolicy<E> extends ContextAwareBase
            implements TimeBasedFileNamingAndTriggeringPolicy<E> {

        private TimeBasedRollingPolicy<E> tbrp;
        private String elapsedFileName = "elapsed.log";
        private String currentFileName = "current.log";
        private ArchiveRemover archiveRemover = new StubArchiveRemover();
        private long currentTime = System.currentTimeMillis();

        @Override public void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<E> tbrp) {
            this.tbrp = tbrp;
        }

        @Override public String getElapsedPeriodsFileName() {
            return elapsedFileName;
        }

        @Override public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return currentFileName;
        }

        @Override public ArchiveRemover getArchiveRemover() {
            return archiveRemover;
        }

        @Override public long getCurrentTime() {
            return currentTime;
        }

        @Override public void setCurrentTime(long now) {
            this.currentTime = now;
        }

        @Override public boolean isTriggeringEvent(File activeFile, E event) {
            // simple deterministic rule for the test
            return activeFile != null && activeFile.length() > 0;
        }

        // LifeCycle methods
        @Override public void start() { }
        @Override public void stop() { }
        @Override public boolean isStarted() { return true; }
    }

    /** Stub Compressor that records asyncCompress invocations. */
    private static class StubCompressor extends Compressor {
        boolean asyncCompressCalled = false;
        String receivedSrc;
        String receivedTarget;
        String receivedInner;

        public StubCompressor(CompressionMode mode) {
            super(mode);
        }

        @Override
        public Future<?> asyncCompress(String src, String target, String innerEntryName) throws RolloverFailure {
            asyncCompressCalled = true;
            receivedSrc = src;
            receivedTarget = target;
            receivedInner = innerEntryName;
            return CompletableFuture.completedFuture(null);
        }
    }

    /** Stub RenameUtil that records rename calls. */
    private static class StubRenameUtil extends RenameUtil {
        boolean renameCalled = false;
        String src;
        String target;

        @Override
        public void rename(String src, String target) throws RolloverFailure {
            renameCalled = true;
            this.src = src;
            this.target = target;
        }
    }

    /** Simple FileAppender that returns a configurable file name. */
    private static class SimpleFileAppender extends FileAppender<Object> {
        private String file;

        @Override public String getFile() {
            return file;
        }

        public void setFile(String file) {
            this.file = file;
        }
    }

    /*** Tests ***/

    @Test(expected = IllegalStateException.class)
    public void testStartWithoutFileNamePatternThrows() {
        // No pattern supplied – start() must fail.
        policy.start();
    }

    @Test
    public void testStartWithPatternAndMaxHistoryAndCleanHistory() throws Exception {
        // configure a valid pattern
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        // set maxHistory and request clean on start
        policy.setMaxHistory(3);
        policy.setCleanHistoryOnStart(true);

        // inject stub time‑based policy
        StubTimeBasedPolicy<String> stubPolicy = new StubTimeBasedPolicy<>();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(stubPolicy);

        // start the policy
        policy.start();

        assertTrue("Policy should be started", policy.isStarted());

        // Verify that the ArchiveRemover inside the stub was configured
        StubArchiveRemover remover = (StubArchiveRemover) stubPolicy.getArchiveRemover();
        assertEquals("maxHistory should be propagated", 3, remover.maxHistorySet);
        assertEquals("totalSizeCap should be UNBOUNDED_TOTAL_SIZE_CAP",
                CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP, remover.totalSizeCapSet);

        // cleanAsynchronously should have been called because cleanHistoryOnStart = true
        assertTrue("cleanAsynchronously should be invoked", remover.cleanCalled);
    }

    @Test
    public void testGetActiveFileNameWithParentFile() throws Exception {
        // parent appender supplies a file name
        SimpleFileAppender appender = new SimpleFileAppender();
        appender.setFile("parentActive.log");
        appender.setContext(context);
        policy.setParent(appender);

        // pattern required for start()
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        policy.start();

        assertEquals("parentActive.log", policy.getActiveFileName());
    }

    @Test
    public void testGetActiveFileNameWithoutParentFile() throws Exception {
        // No parent file – policy must fall back to the current period name
        StubTimeBasedPolicy<String> stubPolicy = new StubTimeBasedPolicy<>();
        stubPolicy.currentFileName = "generated-2023-01-01.log";
        policy.setTimeBasedFileNamingAndTriggeringPolicy(stubPolicy);

        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        policy.start();

        assertEquals("generated-2023-01-01.log", policy.getActiveFileName());
    }

    @Test
    public void testRolloverCompressionNoneWithParentRenamesFile() throws Exception {
        // Use a pattern without compression suffix → CompressionMode.NONE
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        policy.setParent(createAppenderWithFile("active.log"));

        // stub naming policy returning a deterministic elapsed file name
        StubTimeBasedPolicy<String> stubPolicy = new StubTimeBasedPolicy<>();
        stubPolicy.elapsedFileName = "old.log";
        policy.setTimeBasedFileNamingAndTriggeringPolicy(stubPolicy);

        // inject a stub RenameUtil to capture the rename operation
        StubRenameUtil stubRename = new StubRenameUtil();
        setPrivateField(policy, "renameUtil", stubRename);

        policy.start();
        policy.rollover();

        assertTrue("rename should be called", stubRename.renameCalled);
        assertEquals("active.log", stubRename.src);
        assertEquals("old.log", stubRename.target);
    }

    @Test
    public void testRolloverWithCompressionAndParentInvokesRenameAndCompress() throws Exception {
        // pattern ending with .gz triggers CompressionMode.GZ
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log.gz");
        policy.setParent(createAppenderWithFile("active.log"));

        StubTimeBasedPolicy<String> stubPolicy = new StubTimeBasedPolicy<>();
        stubPolicy.elapsedFileName = "old.log";
        policy.setTimeBasedFileNamingAndTriggeringPolicy(stubPolicy);

        // replace compressor with a stub that records asyncCompress
        StubCompressor stubCompressor = new StubCompressor(CompressionMode.GZ);
        setPrivateField(policy, "compressor", stubCompressor);

        // replace renameUtil with a stub
        StubRenameUtil stubRename = new StubRenameUtil();
        setPrivateField(policy, "renameUtil", stubRename);

        policy.start();
        policy.rollover();

        // verify rename of the parent file to a temporary file
        assertTrue("rename should be called", stubRename.renameCalled);
        assertEquals("active.log", stubRename.src);
        assertTrue("target should end with .tmp", stubRename.target.endsWith(".tmp"));

        // verify asyncCompress was called on the temporary file
        assertTrue("asyncCompress should be called", stubCompressor.asyncCompressCalled);
        assertEquals(stubRename.target, stubCompressor.receivedSrc);
        assertEquals(stubPolicy.elapsedFileName, stubCompressor.receivedTarget);
        assertEquals(FileFilterUtil.afterLastSlash(stubPolicy.elapsedFileName),
                stubCompressor.receivedInner);
    }

    @Test
    public void testStopWaitsForAsyncJobs() throws Exception {
        // pattern with compression to create a non‑null compressionFuture
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log.gz");
        policy.setParent(createAppenderWithFile("active.log"));

        StubTimeBasedPolicy<String> stubPolicy = new StubTimeBasedPolicy<>();
        stubPolicy.elapsedFileName = "old.log";
        policy.setTimeBasedFileNamingAndTriggeringPolicy(stubPolicy);

        // Stub compressor that returns a completed future
        StubCompressor stubCompressor = new StubCompressor(CompressionMode.GZ);
        setPrivateField(policy, "compressor", stubCompressor);
        // Stub rename util
        setPrivateField(policy, "renameUtil", new StubRenameUtil());

        policy.start();
        policy.rollover(); // creates compressionFuture (completed)

        // stop should wait for the already‑completed future without throwing
        policy.stop();
        assertFalse("Policy should be stopped", policy.isStarted());
    }

    /*** Utility methods ***/

    private SimpleFileAppender createAppenderWithFile(String fileName) {
        SimpleFileAppender appender = new SimpleFileAppender();
        appender.setFile(fileName);
        appender.setContext(context);
        return appender;
    }

    /**
     * Uses reflection to set a private field on the policy.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
