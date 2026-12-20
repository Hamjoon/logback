package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.File;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicyTest {

    /* -------------------------------------------------------------
     * Helper / stub implementations used by the tests
     * ------------------------------------------------------------- */

    /** Simple RenameUtil that records rename operations. */
    private static class RecordingRenameUtil extends RenameUtil {
        final List<String> renameCalls = new ArrayList<>();

        @Override
        public void rename(String src, String target) throws RolloverFailure {
            renameCalls.add(src + "->" + target);
        }
    }

    /** Simple Compressor that records asyncCompress calls. */
    private static class RecordingCompressor extends Compressor {
        final List<String> asyncCompressCalls = new ArrayList<>();

        public RecordingCompressor(CompressionMode mode) {
            super(mode);
        }

        @Override
        public Future<?> asyncCompress(String src, String dest, String entry) throws RolloverFailure {
            asyncCompressCalls.add(src + "->" + dest + ":" + entry);
            return CompletableFuture.completedFuture(null);
        }
    }

    /** Minimal ArchiveRemover that records cleanAsynchronously invocations. */
    private static class RecordingArchiveRemover extends ContextAwareBase implements ArchiveRemover {
        final List<Instant> cleanCalls = new ArrayList<>();

        @Override
        public void clean(Instant instant) {
            cleanCalls.add(instant);
        }

        @Override
        public void setMaxHistory(int maxHistory) {
            // no‑op for test
        }

        @Override
        public void setTotalSizeCap(long totalSizeCap) {
            // no‑op for test
        }

        @Override
        public Future<?> cleanAsynchronously(Instant now) {
            cleanCalls.add(now);
            return CompletableFuture.completedFuture(null);
        }
    }

    /** Very small implementation of the naming & triggering policy. */
    private static class SimpleNamingPolicy extends ContextAwareBase
            implements TimeBasedFileNamingAndTriggeringPolicy<String> {

        private TimeBasedRollingPolicy<String> tbrp;
        private String elapsedFileName = "elapsed.log";
        private String currentFileNameWithoutComp = "current.log";
        private final RecordingArchiveRemover archiveRemover = new RecordingArchiveRemover();
        private long currentTime = System.currentTimeMillis();

        @Override
        public void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<String> tbrp) {
            this.tbrp = tbrp;
        }

        @Override
        public String getElapsedPeriodsFileName() {
            return elapsedFileName;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return currentFileNameWithoutComp;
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

        // ----- TriggeringPolicy methods ------------------------------------------------

        @Override
        public boolean isTriggeringEvent(File activeFile, String event) {
            // simple deterministic rule for test purposes
            return activeFile != null && activeFile.length() > 0;
        }

        @Override
        public void start() {
            // nothing to do
        }

        @Override
        public void stop() {
            // nothing to do
        }

        @Override
        public boolean isStarted() {
            return true;
        }
    }

    /* -------------------------------------------------------------
     * 1.  Public method signatures (extracted for reference)
     * -------------------------------------------------------------
     *
     * public void start()
     * public void stop()
     * public void setTimeBasedFileNamingAndTriggeringPolicy(TimeBasedFileNamingAndTriggeringPolicy<E>)
     * public TimeBasedFileNamingAndTriggeringPolicy<E> getTimeBasedFileNamingAndTriggeringPolicy()
     * public void rollover() throws RolloverFailure
     * public String getActiveFileName()
     * public boolean isTriggeringEvent(File activeFile, E event)
     * public int getMaxHistory()
     * public void setMaxHistory(int maxHistory)
     * public boolean isCleanHistoryOnStart()
     * public void setCleanHistoryOnStart(boolean cleanHistoryOnStart)
     * public String toString()
     * public void setTotalSizeCap(FileSize totalSizeCap)
     *
     */

    /* -------------------------------------------------------------
     * 2.  Basic functionality tests
     * ------------------------------------------------------------- */

    @Test
    public void testStartWithoutFileNamePatternThrows() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase()); // context required
        try {
            policy.start();
            fail("Expected IllegalStateException because fileNamePattern is not set");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains(TimeBasedRollingPolicy.FNP_NOT_SET));
        }
    }

    @Test
    public void testStartInitialisesComponents() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log"); // no compression

        SimpleNamingPolicy namingPolicy = new SimpleNamingPolicy();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(namingPolicy);

        // replace renameUtil with a recording version
        RecordingRenameUtil renameUtil = new RecordingRenameUtil();
        setPrivateField(policy, "renameUtil", renameUtil);

        policy.start();
        assertTrue(policy.isStarted());

        // after start, the compressor must be non‑null and have the correct mode
        CompressionMode mode = policy.getCompressionMode();
        assertEquals(CompressionMode.NONE, mode);
    }

    @Test
    public void testGetActiveFileNameUsesParentWhenSet() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        SimpleNamingPolicy namingPolicy = new SimpleNamingPolicy();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(namingPolicy);
        policy.start();

        // create a dummy FileAppender with a file property
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());
        appender.setFile("parentActive.log");
        policy.setParent(appender);

        String active = policy.getActiveFileName();
        assertEquals("parentActive.log", active);
    }

    @Test
    public void testGetActiveFileNameFallsBackToNamingPolicy() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        SimpleNamingPolicy namingPolicy = new SimpleNamingPolicy();
        namingPolicy.currentFileNameWithoutComp = "fallbackActive.log";
        policy.setTimeBasedFileNamingAndTriggeringPolicy(namingPolicy);
        policy.start();

        // no parent set, so fallback to naming policy
        assertEquals("fallbackActive.log", policy.getActiveFileName());
    }

    @Test
    public void testRolloverNoCompressionNoParent() throws Exception {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log"); // NONE
        SimpleNamingPolicy namingPolicy = new SimpleNamingPolicy();
        namingPolicy.elapsedFileName = "old.log";
        policy.setTimeBasedFileNamingAndTriggeringPolicy(namingPolicy);
        policy.start();

        // no parent – getParentsRawFileProperty() returns null
        policy.rollover(); // should complete without invoking rename or asyncCompress
        // nothing to assert – just ensure no exception
    }

    @Test
    public void testRolloverNoCompressionWithParentRenames() throws Exception {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log"); // NONE
        SimpleNamingPolicy namingPolicy = new SimpleNamingPolicy();
        namingPolicy.elapsedFileName = "old.log";
        policy.setTimeBasedFileNamingAndTriggeringPolicy(namingPolicy);
        policy.start();

        // attach a parent appender so that getParentsRawFileProperty() is non‑null
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());
        appender.setFile("parent.log");
        policy.setParent(appender);

        // replace renameUtil with a recording version
        RecordingRenameUtil renameUtil = new RecordingRenameUtil();
        setPrivateField(policy, "renameUtil", renameUtil);

        policy.rollover();

        assertEquals(1, renameUtil.renameCalls.size());
        assertEquals("parent.log->old.log", renameUtil.renameCalls.get(0));
    }

    @Test
    public void testRolloverWithCompressionAndParentRenamesAndCompresses() throws Exception {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());
        // pattern ending with .gz forces GZ compression mode
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.gz");
        SimpleNamingPolicy namingPolicy = new SimpleNamingPolicy();
        namingPolicy.elapsedFileName = "old.log.gz";
        policy.setTimeBasedFileNamingAndTriggeringPolicy(namingPolicy);
        policy.start();

        // parent appender to provide a raw file name
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());
        appender.setFile("parent.log");
        policy.setParent(appender);

        // replace renameUtil and compressor with recording versions
        RecordingRenameUtil renameUtil = new RecordingRenameUtil();
        RecordingCompressor compressor = new RecordingCompressor(CompressionMode.GZ);
        setPrivateField(policy, "renameUtil", renameUtil);
        setPrivateField(policy, "compressor", compressor);

        policy.rollover();

        // verify rename of the raw file to a temporary name
        assertEquals(1, renameUtil.renameCalls.size());
        String renameCall = renameUtil.renameCalls.get(0);
        assertTrue(renameCall.startsWith("parent.log->"));
        assertTrue(renameCall.endsWith(".tmp"));

        // verify asyncCompress was invoked once
        assertEquals(1, compressor.asyncCompressCalls.size());
        String asyncCall = compressor.asyncCompressCalls.get(0);
        // source should be the temporary file, destination the final compressed name
        assertTrue(asyncCall.contains("->old.log.gz:"));
    }

    @Test
    public void testIsTriggeringEventDelegatesToNamingPolicy() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        SimpleNamingPolicy namingPolicy = new SimpleNamingPolicy() {
            @Override
            public boolean isTriggeringEvent(File activeFile, String event) {
                return true; // force true for test
            }
        };
        policy.setTimeBasedFileNamingAndTriggeringPolicy(namingPolicy);
        policy.start();

        File dummyFile = new File("dummy");
        assertTrue(policy.isTriggeringEvent(dummyFile, "anyEvent"));
    }

    @Test
    public void testCleanHistoryOnStartTriggersArchiveRemover() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        SimpleNamingPolicy namingPolicy = new SimpleNamingPolicy();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(namingPolicy);
        policy.setMaxHistory(3);
        policy.setCleanHistoryOnStart(true);

        // replace the ArchiveRemover with a recording version
        RecordingArchiveRemover archiveRemover = new RecordingArchiveRemover();
        // the naming policy will return this remover
        namingPolicy.archiveRemover = archiveRemover;

        policy.start();

        // cleanAsynchronously should have been called once during start()
        assertEquals(1, archiveRemover.cleanCalls.size());
        // the instant used for cleaning should be close to the current time
        Instant now = Instant.now();
        long diff = Math.abs(archiveRemover.cleanCalls.get(0).toEpochMilli() - now.toEpochMilli());
        assertTrue("cleanAsynchronously called with a recent instant", diff < 5000);
    }

    @Test
    public void testSetAndGetMaxHistory() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setMaxHistory(10);
        assertEquals(10, policy.getMaxHistory());
    }

    @Test
    public void testToStringContainsClassName() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        String s = policy.toString();
        assertTrue(s.contains("TimeBasedRollingPolicy@"));
    }

    @Test
    public void testSetTotalSizeCapUpdatesField() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        FileSize size = new FileSize(1024L);
        policy.setTotalSizeCap(size);
        // use reflection to read the private field
        FileSize stored = (FileSize) getPrivateField(policy, "totalSizeCap");
        assertEquals(1024L, stored.getSize());
    }

    /* -------------------------------------------------------------
     * 3.  Helper reflection utilities (used to inject test doubles)
     * ------------------------------------------------------------- */

    private static void setPrivateField(Object target, String fieldName, Object value) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Object getPrivateField(Object target, String fieldName) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
