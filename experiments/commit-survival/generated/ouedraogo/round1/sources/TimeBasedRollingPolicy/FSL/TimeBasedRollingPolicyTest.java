package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicyTest {

    // -------------------------------------------------------------------------
    // Helper / stub implementations
    // -------------------------------------------------------------------------

    /**
     * Minimal stub for {@link TimeBasedFileNamingAndTriggeringPolicy}.  It
     * extends {@link ContextAwareBase} so we get default implementations of the
     * {@link ch.qos.logback.core.spi.ContextAware} methods.
     */
    private static class StubTimeBasedFileNamingAndTriggeringPolicy<E>
            extends ContextAwareBase
            implements TimeBasedFileNamingAndTriggeringPolicy<E> {

        private TimeBasedRollingPolicy<E> policy;
        private String elapsedPeriodsFileName = "elapsed.log";
        private String currentPeriodsFileNameWithoutCompressionSuffix = "current.log";
        private ArchiveRemover archiveRemover = new StubArchiveRemover();
        private long currentTime = System.currentTimeMillis();
        private boolean started = false;
        private boolean triggerResult = false;

        @Override
        public void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<E> tbrp) {
            this.policy = tbrp;
        }

        @Override
        public String getElapsedPeriodsFileName() {
            return elapsedPeriodsFileName;
        }

        void setElapsedPeriodsFileName(String name) {
            this.elapsedPeriodsFileName = name;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return currentPeriodsFileNameWithoutCompressionSuffix;
        }

        void setCurrentPeriodsFileNameWithoutCompressionSuffix(String name) {
            this.currentPeriodsFileNameWithoutCompressionSuffix = name;
        }

        @Override
        public ArchiveRemover getArchiveRemover() {
            return archiveRemover;
        }

        @Override
        public long getCurrentTime() {
            return currentTime;
        }

        @Override
        public void setCurrentTime(long now) {
            this.currentTime = now;
        }

        // ----- TriggeringPolicy contract ------------------------------------
        @Override
        public boolean isTriggeringEvent(File activeFile, E event) {
            return triggerResult;
        }

        void setTriggerResult(boolean result) {
            this.triggerResult = result;
        }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }
    }

    /**
     * Minimal {@link ArchiveRemover} implementation that records the values it
     * receives.  It also returns a completed {@link Future} from
     * {@code cleanAsynchronously}.
     */
    private static class StubArchiveRemover extends ContextAwareBase implements ArchiveRemover {

        int maxHistory = CoreConstants.UNBOUNDED_HISTORY;
        long totalSizeCap = CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP;
        boolean cleanCalled = false;
        Instant cleanInstant = null;

        @Override
        public void clean(Instant instant) {
            cleanCalled = true;
            cleanInstant = instant;
        }

        @Override
        public void setMaxHistory(int maxHistory) {
            this.maxHistory = maxHistory;
        }

        @Override
        public void setTotalSizeCap(long totalSizeCap) {
            this.totalSizeCap = totalSizeCap;
        }

        @Override
        public Future<?> cleanAsynchronously(Instant now) {
            cleanCalled = true;
            cleanInstant = now;
            return CompletableFuture.completedFuture(null);
        }
    }

    /**
     * Stub {@link Compressor} that records the arguments of
     * {@code asyncCompress} and returns a completed {@link Future}.
     */
    private static class StubCompressor extends Compressor {

        String srcFile;
        String targetFile;
        String innerEntryName;

        StubCompressor(CompressionMode mode) {
            super(mode);
        }

        @Override
        public Future<?> asyncCompress(String nameOfFile2Compress,
                                       String nameOfCompressedFile,
                                       String innerEntryName) throws RolloverFailure {
            this.srcFile = nameOfFile2Compress;
            this.targetFile = nameOfCompressedFile;
            this.innerEntryName = innerEntryName;
            // No real compression – just return a completed future.
            return CompletableFuture.completedFuture(null);
        }
    }

    /**
     * Simple {@link FileAppender} implementation that only stores the file
     * name.  It is sufficient for {@link RollingPolicyBase#getParentsRawFileProperty()}
     * which simply returns {@code getFile()}.
     */
    private static class DummyFileAppender<E> extends FileAppender<E> {
        DummyFileAppender() {
            // No-op constructor
        }

        @Override
        protected void append(E eventObject) {
            // No real appending needed for the tests.
        }
    }

    // -------------------------------------------------------------------------
    // Test cases
    // -------------------------------------------------------------------------

    @Test(expected = IllegalStateException.class)
    public void testStartWithoutFileNamePatternThrows() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        Context ctx = new ContextBase();
        policy.setContext(ctx);
        // Do NOT set a file name pattern – start() must fail.
        policy.start();
    }

    @Test
    public void testStartInitializesComponentsAndCleansOnStart() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        Context ctx = new ContextBase();
        policy.setContext(ctx);
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");

        // Stub policy that will provide an ArchiveRemover.
        StubTimeBasedFileNamingAndTriggeringPolicy<String> stubTrigger = new StubTimeBasedFileNamingAndTriggeringPolicy<>();
        stubTrigger.setCurrentTime(1_600_000_000_000L); // deterministic instant
        policy.setTimeBasedFileNamingAndTriggeringPolicy(stubTrigger);

        // Configure maxHistory and request clean‑up on start.
        policy.setMaxHistory(3);
        policy.setCleanHistoryOnStart(true);
        policy.start();

        assertTrue("Policy should be started", policy.isStarted());

        // The stub ArchiveRemover should have received the maxHistory value.
        StubArchiveRemover remover = (StubArchiveRemover) stubTrigger.getArchiveRemover();
        assertEquals(3, remover.maxHistory);
        // cleanAsynchronously should have been invoked.
        assertTrue(remover.cleanCalled);
        assertEquals(Instant.ofEpochMilli(stubTrigger.getCurrentTime()), remover.cleanInstant);
    }

    @Test
    public void testGetActiveFileNameWithParent() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        Context ctx = new ContextBase();
        policy.setContext(ctx);
        policy.setFileNamePattern("app-%d{yyyy-MM-dd}.log");

        DummyFileAppender<String> appender = new DummyFileAppender<>();
        appender.setContext(ctx);
        appender.setFile("parent.log");
        policy.setParent(appender);
        policy.start();

        assertEquals("parent.log", policy.getActiveFileName());
    }

    @Test
    public void testGetActiveFileNameWithoutParentDelegatesToTrigger() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        Context ctx = new ContextBase();
        policy.setContext(ctx);
        policy.setFileNamePattern("app-%d{yyyy-MM-dd}.log");

        StubTimeBasedFileNamingAndTriggeringPolicy<String> stubTrigger = new StubTimeBasedFileNamingAndTriggeringPolicy<>();
        stubTrigger.setCurrentPeriodsFileNameWithoutCompressionSuffix("computed.log");
        policy.setTimeBasedFileNamingAndTriggeringPolicy(stubTrigger);
        policy.start();

        assertEquals("computed.log", policy.getActiveFileName());
    }

    @Test
    public void testIsTriggeringEventDelegatesToUnderlyingPolicy() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        Context ctx = new ContextBase();
        policy.setContext(ctx);
        policy.setFileNamePattern("app-%d{yyyy-MM-dd}.log");

        StubTimeBasedFileNamingAndTriggeringPolicy<String> stubTrigger = new StubTimeBasedFileNamingAndTriggeringPolicy<>();
        stubTrigger.setTriggerResult(true);
        policy.setTimeBasedFileNamingAndTriggeringPolicy(stubTrigger);
        policy.start();

        File dummyFile = new File("dummy.log");
        assertTrue(policy.isTriggeringEvent(dummyFile, "anyEvent"));
        stubTrigger.setTriggerResult(false);
        assertFalse(policy.isTriggeringEvent(dummyFile, "anyEvent"));
    }

    @Test
    public void testSetAndGetMaxHistory() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setMaxHistory(10);
        assertEquals(10, policy.getMaxHistory());
    }

    @Test
    public void testCleanHistoryOnStartFlag() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        assertFalse(policy.isCleanHistoryOnStart());
        policy.setCleanHistoryOnStart(true);
        assertTrue(policy.isCleanHistoryOnStart());
    }

    @Test
    public void testToStringContainsClassNameAndHashCode() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        String s = policy.toString();
        assertTrue(s.startsWith("c.q.l.core.rolling.TimeBasedRollingPolicy@"));
        // hashCode part should be present after '@'
        String hashPart = s.substring(s.indexOf('@') + 1);
        assertEquals(Integer.toHexString(policy.hashCode()), hashPart);
    }

    @Test
    public void testSetTotalSizeCapUpdatesField() throws Exception {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        Context ctx = new ContextBase();
        policy.setContext(ctx);
        policy.setFileNamePattern("app-%d{yyyy-MM-dd}.log");
        policy.start();

        FileSize size = FileSize.valueOf("10MB");
        policy.setTotalSizeCap(size);

        // Use reflection to read the private totalSizeCap field.
        java.lang.reflect.Field f = TimeBasedRollingPolicy.class.getDeclaredField("totalSizeCap");
        f.setAccessible(true);
        FileSize stored = (FileSize) f.get(policy);
        assertEquals(10L * FileSize.MB_COEFFICIENT, stored.getSize());
    }

    @Test
    public void testRolloverCompressionNoneWithParentRenamesFile() throws IOException, RolloverFailure {
        // Prepare a temporary source file that represents the "active" log file.
        File src = Files.createTempFile("src", ".log").toFile();
        src.deleteOnExit();
        // Destination (elapsed) file.
        File dest = new File(src.getParentFile(), "archived.log");
        dest.deleteOnExit();

        // Policy with CompressionMode.NONE
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        Context ctx = new ContextBase();
        policy.setContext(ctx);
        policy.setFileNamePattern("app-%d{yyyy-MM-dd}.log");
        policy.setCompressionMode(CompressionMode.NONE);

        // Dummy appender supplies the parent raw file property.
        DummyFileAppender<String> appender = new DummyFileAppender<>();
        appender.setContext(ctx);
        appender.setFile(src.getAbsolutePath());
        policy.setParent(appender);

        // Stub trigger that returns the destination name.
        StubTimeBasedFileNamingAndTriggeringPolicy<String> stubTrigger = new StubTimeBasedFileNamingAndTriggeringPolicy<>();
        stubTrigger.setElapsedPeriodsFileName(dest.getAbsolutePath());
        policy.setTimeBasedFileNamingAndTriggeringPolicy(stubTrigger);

        policy.start();
        policy.rollover();

        // After rollover the source file must have been renamed to dest.
        assertFalse("Source file should be renamed", src.exists());
        assertTrue("Destination file should exist", dest.exists());
    }

    @Test
    public void testRolloverWithCompressionAndParentUsesRenameRawAndAsyncCompress()
            throws Exception {
        // Create a temporary file that will act as the parent's raw file.
        File raw = Files.createTempFile("raw", ".log").toFile();
        raw.deleteOnExit();

        // Destination (compressed) file name (the policy will add .gz suffix later).
        String compressedFileName = raw.getParent() + File.separator + "archived.log.gz";

        // Policy with GZ compression.
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        Context ctx = new ContextBase();
        policy.setContext(ctx);
        policy.setFileNamePattern("app-%d{yyyy-MM-dd}.log");
        policy.setCompressionMode(CompressionMode.GZ);

        // Parent appender supplies the raw file property.
        DummyFileAppender<String> appender = new DummyFileAppender<>();
        appender.setContext(ctx);
        appender.setFile(raw.getAbsolutePath());
        policy.setParent(appender);

        // Stub trigger supplying the elapsed periods file name.
        StubTimeBasedFileNamingAndTriggeringPolicy<String> stubTrigger = new StubTimeBasedFileNamingAndTriggeringPolicy<>();
        stubTrigger.setElapsedPeriodsFileName(compressedFileName);
        policy.setTimeBasedFileNamingAndTriggeringPolicy(stubTrigger);

        // Install a StubCompressor via reflection.
        StubCompressor stubCompressor = new StubCompressor(CompressionMode.GZ);
        java.lang.reflect.Field compField = TimeBasedRollingPolicy.class.getDeclaredField("compressor");
        compField.setAccessible(true);
        // The compressor field is set during start(), so we invoke start() first.
        policy.start();
        compField.set(policy, stubCompressor);

        // Perform rollover.
        policy.rollover();

        // Verify that the raw file has been renamed (it should no longer exist).
        assertFalse("Raw file should have been renamed", raw.exists());

        // Verify that the StubCompressor recorded the correct arguments.
        assertEquals(compressedFileName, stubCompressor.targetFile);
        // The source passed to asyncCompress should be the temporary renamed file.
        assertNotNull(stubCompressor.srcFile);
        assertTrue("Temp source file should be in same directory",
                new File(stubCompressor.srcFile).getParentFile().equals(raw.getParentFile()));
        // The inner entry name is the stem without path.
        String expectedStem = FileFilterUtil.afterLastSlash(compressedFileName);
        assertEquals(expectedStem, stubCompressor.innerEntryName);
    }

    @Test
    public void testStopWaitsForAsynchronousJobs() throws Exception {
        // Create a policy with a stub compressor that returns a Future that we can
        // control (it will not complete immediately).
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        Context ctx = new ContextBase();
        policy.setContext(ctx);
        policy.setFileNamePattern("app-%d{yyyy-MM-dd}.log");
        policy.setCompressionMode(CompressionMode.GZ);
        policy.start();

        // Replace the internal compressor with a stub that returns a never‑completing Future.
        CompletableFuture<Void> neverDone = new CompletableFuture<>();
        Compressor blockingCompressor = new Compressor(CompressionMode.GZ) {
            @Override
            public Future<?> asyncCompress(String nameOfFile2Compress,
                                           String nameOfCompressedFile,
                                           String innerEntryName) {
                return neverDone;
            }
        };
        java.lang.reflect.Field compField = TimeBasedRollingPolicy.class.getDeclaredField("compressor");
        compField.setAccessible(true);
        compField.set(policy, blockingCompressor);

        // Trigger a rollover which will store the Future in compressionFuture.
        StubTimeBasedFileNamingAndTriggeringPolicy<String> stubTrigger = new StubTimeBasedFileNamingAndTriggeringPolicy<>();
        stubTrigger.setElapsedPeriodsFileName("dummy.gz");
        policy.setTimeBasedFileNamingAndTriggeringPolicy(stubTrigger);
        policy.rollover();

        // Now stop the policy – it should attempt to wait for the future but
        // timeout after the configured number of seconds, resulting in an error
        // status being added.
        policy.stop();

        // Verify that an error status was added due to the timeout.
        StatusManager sm = ctx.getStatusManager();
        boolean timeoutErrorFound = false;
        for (Status s : sm.getCopyOfStatusList()) {
            if (s.getLevel() == Status.ERROR && s.getMessage().contains("Timeout while waiting for compression job")) {
                timeoutErrorFound = true;
                break;
            }
        }
        assertTrue("Expected a timeout error status after stop()", timeoutErrorFound);
    }
}
