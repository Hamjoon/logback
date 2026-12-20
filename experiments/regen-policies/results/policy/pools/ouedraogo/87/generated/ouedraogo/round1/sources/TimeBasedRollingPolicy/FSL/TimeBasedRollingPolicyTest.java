package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.rolling.TriggeringPolicy;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicyTest {

    /** -----------------------------------------------------------------------
     *  Minimal stub implementations required for the tests
     * ----------------------------------------------------------------------- */
    private static class StubContext implements Context {
        @Override public String getName() { return "stub"; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public StatusManager getStatusManager() { return null; }
        @Override public void setName(String name) {}
        @Override public void setStatusManager(StatusManager statusManager) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    /** Simple ArchiveRemover that records the arguments it receives. */
    private static class TestArchiveRemover implements ArchiveRemover {
        int maxHistorySet = -1;
        long totalSizeCapSet = -1;
        Instant cleanedAt = null;

        @Override public void clean(Instant instant) { cleanedAt = instant; }

        @Override public void setMaxHistory(int maxHistory) { this.maxHistorySet = maxHistory; }

        @Override public void setTotalSizeCap(long totalSizeCap) { this.totalSizeCapSet = totalSizeCap; }

        @Override public Future<?> cleanAsynchronously(Instant now) {
            cleanedAt = now;
            return CompletableFuture.completedFuture(null);
        }

        // ContextAware methods
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
    }

    /** Simple TimeBasedFileNamingAndTriggeringPolicy implementation. */
    private static class TestTimeBasedPolicy implements TimeBasedFileNamingAndTriggeringPolicy<String> {
        private TimeBasedRollingPolicy<String> tbrp;
        private String elapsedFileName = "log-2023-01-01.log";
        private String currentFileNameWithoutComp = "log-2023-01-02.log";
        private ArchiveRemover archiveRemover = new TestArchiveRemover();
        private long currentTime = System.currentTimeMillis();
        private boolean started = false;

        @Override public void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<String> tbrp) {
            this.tbrp = tbrp;
        }

        @Override public String getElapsedPeriodsFileName() {
            return elapsedFileName;
        }

        @Override public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return currentFileNameWithoutComp;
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

        @Override public boolean isTriggeringEvent(File activeFile, String event) {
            // simple rule: trigger when event equals "TRIGGER"
            return "TRIGGER".equals(event);
        }

        // LifeCycle methods
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        // ContextAware methods
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
    }

    /** Test Compressor that records the arguments passed to asyncCompress. */
    private static class TestCompressor extends Compressor {
        String lastFileToCompress;
        String lastCompressedFile;
        String lastInnerEntry;

        public TestCompressor(CompressionMode mode) {
            super(mode);
        }

        @Override
        public Future<?> asyncCompress(String nameOfFile2Compress, String nameOfCompressedFile, String innerEntryName) {
            this.lastFileToCompress = nameOfFile2Compress;
            this.lastCompressedFile = nameOfCompressedFile;
            this.lastInnerEntry = innerEntryName;
            return CompletableFuture.completedFuture(null);
        }
    }

    /** Test RenameUtil that records the rename operation. */
    private static class TestRenameUtil extends RenameUtil {
        String src;
        String target;

        @Override
        public void rename(String src, String target) throws RolloverFailure {
            this.src = src;
            this.target = target;
            // perform a real file rename if both files exist (used in one test)
            File srcFile = new File(src);
            File tgtFile = new File(target);
            if (srcFile.exists()) {
                if (!srcFile.renameTo(tgtFile)) {
                    // fallback: just copy the path information
                    // (the test only checks that rename was attempted)
                }
            }
        }
    }

    /** -----------------------------------------------------------------------
     *  Helper method to create a TimeBasedRollingPolicy with a stub context.
     * ----------------------------------------------------------------------- */
    private TimeBasedRollingPolicy<String> createPolicy() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new StubContext());
        return policy;
    }

    /** -----------------------------------------------------------------------
     *  Test start() with a simple pattern (no compression) and verify that
     *  the internal compressor and renameUtil are created.
     * ----------------------------------------------------------------------- */
    @Test
    public void testStartWithNoCompression() {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log"); // no suffix -> NONE
        policy.setTimeBasedFileNamingAndTriggeringPolicy(new TestTimeBasedPolicy());

        policy.start();

        // compression mode should be NONE (indirectly verified by the fact that
        // no zip entry pattern is created and that the compressor exists)
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());

        // internal objects must be non‑null after start()
        assertNotNull(policy.compressor);
        assertNotNull(policy.renameUtil);
        assertTrue(policy.isStarted());
    }

    /** -----------------------------------------------------------------------
     *  Verify that isUnboundedTotalSizeCap() works for default and when a size
     *  cap is set.
     * ----------------------------------------------------------------------- */
    @Test
    public void testUnboundedTotalSizeCap() {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        policy.setTimeBasedFileNamingAndTriggeringPolicy(new TestTimeBasedPolicy());

        // default -> unbounded
        policy.start();
        assertTrue(policy.isUnboundedTotalSizeCap());

        // set a finite size cap
        policy.setTotalSizeCap(FileSize.valueOf("10MB"));
        assertFalse(policy.isUnboundedTotalSizeCap());
    }

    /** -----------------------------------------------------------------------
     *  Test getActiveFileName() when the parent raw file property is null.
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetActiveFileNameWhenParentNull() {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        TestTimeBasedPolicy tbp = new TestTimeBasedPolicy();
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        policy.setTimeBasedFileNamingAndTriggeringPolicy(tbp);
        policy.start();

        // No parent raw file property => should delegate to the time based policy
        assertEquals(tbp.getCurrentPeriodsFileNameWithoutCompressionSuffix(),
                policy.getActiveFileName());
    }

    /** -----------------------------------------------------------------------
     *  Test the delegation of isTriggeringEvent().
     * ----------------------------------------------------------------------- */
    @Test
    public void testIsTriggeringEventDelegation() {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        TestTimeBasedPolicy tbp = new TestTimeBasedPolicy();
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        policy.setTimeBasedFileNamingAndTriggeringPolicy(tbp);
        policy.start();

        File dummyFile = new File("dummy");
        assertTrue(policy.isTriggeringEvent(dummyFile, "TRIGGER"));
        assertFalse(policy.isTriggeringEvent(dummyFile, "NOPE"));
    }

    /** -----------------------------------------------------------------------
     *  Verify maxHistory getters / setters and cleanHistoryOnStart flag.
     * ----------------------------------------------------------------------- */
    @Test
    public void testHistoryConfiguration() {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        assertEquals(CoreConstants.UNBOUNDED_HISTORY, policy.getMaxHistory());

        policy.setMaxHistory(5);
        assertEquals(5, policy.getMaxHistory());

        assertFalse(policy.isCleanHistoryOnStart());
        policy.setCleanHistoryOnStart(true);
        assertTrue(policy.isCleanHistoryOnStart());
    }

    /** -----------------------------------------------------------------------
     *  Test toString() contains class name and hash code.
     * ----------------------------------------------------------------------- */
    @Test
    public void testToStringContainsHashCode() {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        String s = policy.toString();
        assertTrue(s.startsWith("c.q.l.core.rolling.TimeBasedRollingPolicy@"));
        String hashPart = s.substring(s.indexOf('@') + 1);
        assertEquals(Integer.toHexString(System.identityHashCode(policy)), hashPart);
    }

    /** -----------------------------------------------------------------------
     *  Test the private transformFileNamePattern2ZipEntry method via reflection.
     * ----------------------------------------------------------------------- */
    @Test
    public void testTransformFileNamePattern2ZipEntry() throws Exception {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        Method m = TimeBasedRollingPolicy.class.getDeclaredMethod("transformFileNamePattern2ZipEntry", String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(policy, "logs/app-%d{yyyy}.log.gz");
        assertEquals("app-%d{yyyy}.log.gz", result);
    }

    /** -----------------------------------------------------------------------
     *  Test rollover() when a parent raw file property is present (rename+compress).
     * ----------------------------------------------------------------------- */
    @Test
    public void testRolloverWithParentRawFile() throws IOException, RolloverFailure {
        // Create a temporary source file that will act as the parent's raw file
        File srcFile = File.createTempFile("srcLog", ".log");
        srcFile.deleteOnExit();

        // Subclass the policy to return the path of srcFile as the parent property
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<String>() {
            @Override
            public String getParentsRawFileProperty() {
                return srcFile.getAbsolutePath();
            }
        };
        policy.setContext(new StubContext());

        // inject a test compressor and rename util
        TestCompressor testCompressor = new TestCompressor(CompressionMode.GZ);
        TestRenameUtil testRenameUtil = new TestRenameUtil();

        // set up the time based policy
        TestTimeBasedPolicy tbp = new TestTimeBasedPolicy();
        tbp.elapsedFileName = srcFile.getAbsolutePath(); // simulate that the elapsed period file is the same as the raw file
        policy.setTimeBasedFileNamingAndTriggeringPolicy(tbp);
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log.gz"); // pattern with .gz => compression mode GZ
        policy.start();

        // replace internal fields with our test doubles
        try {
            java.lang.reflect.Field compField = TimeBasedRollingPolicy.class.getDeclaredField("compressor");
            compField.setAccessible(true);
            compField.set(policy, testCompressor);

            java.lang.reflect.Field renameField = TimeBasedRollingPolicy.class.getDeclaredField("renameUtil");
            renameField.setAccessible(true);
            renameField.set(policy, testRenameUtil);
        } catch (Exception e) {
            fail("Failed to inject test compressor/renameUtil: " + e);
        }

        // Perform rollover
        policy.rollover();

        // Verify that rename was attempted (srcFile should no longer exist, a .tmp file should exist)
        assertFalse("Source file should have been renamed", srcFile.exists());
        assertNotNull("RenameUtil should have recorded src", testRenameUtil.src);
        assertNotNull("RenameUtil should have recorded target", testRenameUtil.target);
        assertTrue("Target name should contain .tmp", testRenameUtil.target.endsWith(".tmp"));

        // Verify that asyncCompress was called with the temporary file as the source
        assertNotNull(testCompressor.lastFileToCompress);
        assertEquals(testRenameUtil.target, testCompressor.lastFileToCompress);
        assertEquals(srcFile.getAbsolutePath(), testCompressor.lastCompressedFile);
        // inner entry name is the stem (file name without path)
        String expectedStem = FileFilterUtil.afterLastSlash(srcFile.getAbsolutePath());
        assertEquals(expectedStem, testCompressor.lastInnerEntry);
    }

    /** -----------------------------------------------------------------------
     *  Test stop() waits for asynchronous jobs without throwing.
     * ----------------------------------------------------------------------- */
    @Test
    public void testStopWaitsForAsyncJobs() {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        policy.setTimeBasedFileNamingAndTriggeringPolicy(new TestTimeBasedPolicy());

        // start the policy to initialise internal fields
        policy.start();

        // inject dummy futures that complete immediately
        CompletableFuture<Void> compressionFuture = CompletableFuture.completedFuture(null);
        CompletableFuture<Void> cleanUpFuture = CompletableFuture.completedFuture(null);
        try {
            java.lang.reflect.Field compF = TimeBasedRollingPolicy.class.getDeclaredField("compressionFuture");
            compF.setAccessible(true);
            compF.set(policy, compressionFuture);
            java.lang.reflect.Field cleanF = TimeBasedRollingPolicy.class.getDeclaredField("cleanUpFuture");
            cleanF.setAccessible(true);
            cleanF.set(policy, cleanUpFuture);
        } catch (Exception e) {
            fail("Reflection error: " + e);
        }

        // stop should not throw any exception
        policy.stop();
        assertFalse(policy.isStarted());
    }
}
