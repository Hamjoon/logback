package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.rolling.TriggeringPolicy;
import ch.qos.logback.core.rolling.LengthCounter;
import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicy;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;

/**
 * Unit tests for {@link TimeBasedRollingPolicy}.
 *
 * The tests use only the public API of the classes that belong to the
 * Logback core library.  All collaborators that are interfaces are replaced
 * with tiny concrete test implementations (no mocking frameworks are used).
 */
public class TimeBasedRollingPolicyTest {

    /** Simple {@link FileAppender} that returns a configurable file name. */
    private static class DummyFileAppender<E> extends FileAppender<E> {
        private final String fileName;

        DummyFileAppender(String fileName) {
            this.fileName = fileName;
        }

        @Override
        public String getFile() {
            return fileName;
        }
    }

    /** Minimal implementation of {@link TimeBasedFileNamingAndTriggeringPolicy}. */
    private static class DummyTimeBasedPolicy implements TimeBasedFileNamingAndTriggeringPolicy<String> {
        private String elapsedFileName = "dummy-elapsed.log";
        private String currentFileNameWithoutComp = "dummy-current.log";
        private ArchiveRemover archiveRemover = new DummyArchiveRemover();
        private long currentTime = System.currentTimeMillis();
        private Context context;
        private TimeBasedRollingPolicy<String> tbrp;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override
        public void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<String> tbrp) {
            this.tbrp = tbrp;
        }

        @Override
        public String getElapsedPeriodsFileName() {
            return elapsedFileName;
        }

        void setElapsedPeriodsFileName(String name) {
            this.elapsedFileName = name;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return currentFileNameWithoutComp;
        }

        void setCurrentPeriodsFileNameWithoutCompressionSuffix(String name) {
            this.currentFileNameWithoutComp = name;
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

        @Override
        public boolean isTriggeringEvent(File activeFile, String event) {
            return false;
        }

        @Override
        public LengthCounter getLengthCounter() {
            return null;
        }

        @Override
        public void start() { /* no-op */ }

        @Override
        public void stop() { /* no-op */ }

        @Override
        public boolean isStarted() { return true; }
    }

    /** Minimal {@link ArchiveRemover} that records the parameters it receives. */
    private static class DummyArchiveRemover implements ArchiveRemover {
        private int maxHistory = -1;
        private long totalSizeCap = -1L;
        private boolean cleanCalled = false;
        private Instant cleanInstant = null;

        @Override
        public void setContext(Context context) { /* no-op */ }

        @Override
        public Context getContext() { return null; }

        @Override
        public void addStatus(Status status) { /* no-op */ }

        @Override
        public void addInfo(String msg) { /* no-op */ }

        @Override
        public void addInfo(String msg, Throwable ex) { /* no-op */ }

        @Override
        public void addWarn(String msg) { /* no-op */ }

        @Override
        public void addWarn(String msg, Throwable ex) { /* no-op */ }

        @Override
        public void addError(String msg) { /* no-op */ }

        @Override
        public void addError(String msg, Throwable ex) { /* no-op */ }

        @Override
        public void setMaxHistory(int maxHistory) {
            this.maxHistory = maxHistory;
        }

        @Override
        public void setTotalSizeCap(long totalSizeCap) {
            this.totalSizeCap = totalSizeCap;
        }

        @Override
        public void clean(Instant instant) {
            this.cleanCalled = true;
            this.cleanInstant = instant;
        }

        @Override
        public Future<?> cleanAsynchronously(Instant now) {
            this.cleanCalled = true;
            this.cleanInstant = now;
            return CompletableFuture.completedFuture(null);
        }

        // getters for assertions
        int getMaxHistory() { return maxHistory; }
        long getTotalSizeCap() { return totalSizeCap; }
        boolean isCleanCalled() { return cleanCalled; }
        Instant getCleanInstant() { return cleanInstant; }
    }

    /** Test double for {@link Compressor} that records the arguments of asyncCompress. */
    private static class RecordingCompressor extends Compressor {
        String original;
        String compressed;
        String innerEntry;

        RecordingCompressor(CompressionMode mode) {
            super(mode);
        }

        @Override
        public Future<?> asyncCompress(String nameOfFile2Compress, String nameOfCompressedFile, String innerEntryName) {
            this.original = nameOfFile2Compress;
            this.compressed = nameOfCompressedFile;
            this.innerEntry = innerEntryName;
            return CompletableFuture.completedFuture(null);
        }
    }

    /** Test double for {@link RenameUtil} that records rename operations. */
    private static class RecordingRenameUtil extends RenameUtil {
        String src;
        String target;

        @Override
        public void rename(String src, String target) throws RolloverFailure {
            this.src = src;
            this.target = target;
        }
    }

    /** --------------------------------------------------------------------- **/
    /** Test that start() throws when no file name pattern is supplied. */
    @Test
    public void startWithoutFileNamePatternThrows() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        try {
            policy.start();
            fail("Expected IllegalStateException because file name pattern is missing");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString(TimeBasedRollingPolicy.FNP_NOT_SET));
        }
    }

    /** --------------------------------------------------------------------- **/
    /** Test normal start with a gzip pattern – compression mode is detected
     *  and the internal objects are created.
     */
    @Test
    public void startWithGzipPatternInitialisesComponents() throws Exception {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log.gz"); // triggers GZ mode
        // attach a dummy parent so that getParentsRawFileProperty() returns non‑null
        policy.setParent(new DummyFileAppender<>("logs/app.log"));
        // inject a deterministic time based policy
        DummyTimeBasedPolicy dummyTimePolicy = new DummyTimeBasedPolicy();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(dummyTimePolicy);

        policy.start();

        assertTrue("Policy should be started", policy.isStarted());
        assertEquals("Compression mode should be GZ", CompressionMode.GZ, policy.getCompressionMode());

        // fileNamePatternWithoutCompSuffix should not contain the .gz suffix
        FileNamePattern patternWithoutComp = (FileNamePattern) getPrivateField(policy, "fileNamePatternWithoutCompSuffix");
        assertThat(patternWithoutComp.toString(), not(containsString(".gz")));

        // archive remover should be null because maxHistory is UNBOUNDED
        assertNull("ArchiveRemover should be null when maxHistory is unbounded", getPrivateField(policy, "archiveRemover"));
    }

    /** --------------------------------------------------------------------- **/
    /** Test getActiveFileName when the parent defines a raw file property. */
    @Test
    public void getActiveFileNameReturnsParentFileWhenSet() throws Exception {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        policy.setParent(new DummyFileAppender<>("logs/parent.log"));
        DummyTimeBasedPolicy dummyTimePolicy = new DummyTimeBasedPolicy();
        dummyTimePolicy.setCurrentPeriodsFileNameWithoutCompressionSuffix("logs/generated.log");
        policy.setTimeBasedFileNamingAndTriggeringPolicy(dummyTimePolicy);

        policy.start();

        // Because the parent raw file property is non‑null, getActiveFileName must return it.
        assertEquals("logs/parent.log", policy.getActiveFileName());
    }

    /** --------------------------------------------------------------------- **/
    /** Test getActiveFileName when no parent file is configured – the policy must
     *  delegate to the time based naming policy.
     */
    @Test
    public void getActiveFileNameFallsBackToCurrentPeriodFile() throws Exception {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        // No parent is set – getParentsRawFileProperty() will be null.
        DummyTimeBasedPolicy dummyTimePolicy = new DummyTimeBasedPolicy();
        dummyTimePolicy.setCurrentPeriodsFileNameWithoutCompressionSuffix("logs/generated-2021-01-01.log");
        policy.setTimeBasedFileNamingAndTriggeringPolicy(dummyTimePolicy);

        policy.start();

        assertEquals("logs/generated-2021-01-01.log", policy.getActiveFileName());
    }

    /** --------------------------------------------------------------------- **/
    /** Test rollover when compression mode is NONE and no parent raw file property.
     *  No rename nor compression should be performed.
     */
    @Test
    public void rolloverWithNoCompressionAndNoParentDoesNothing() throws Exception {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log"); // NONE compression
        DummyTimeBasedPolicy dummyTimePolicy = new DummyTimeBasedPolicy();
        dummyTimePolicy.setElapsedPeriodsFileName("logs/app-2021-01-01.log");
        policy.setTimeBasedFileNamingAndTriggeringPolicy(dummyTimePolicy);

        policy.start();

        // Replace renameUtil with a recording version to be sure it is *not* called.
        RecordingRenameUtil renameUtil = new RecordingRenameUtil();
        setPrivateField(policy, "renameUtil", renameUtil);
        // Replace compressor with a recording version – it should stay idle.
        RecordingCompressor compressor = new RecordingCompressor(CompressionMode.NONE);
        setPrivateField(policy, "compressor", compressor);

        policy.rollover();

        // No rename → fields stay null
        assertNull(renameUtil.src);
        assertNull(renameUtil.target);
        // No compression → fields stay null
        assertNull(compressor.original);
        assertNull(compressor.compressed);
        assertNull(compressor.innerEntry);
        // No archive remover → cleanUpFuture stays null
        assertNull(getPrivateField(policy, "cleanUpFuture"));
    }

    /** --------------------------------------------------------------------- **/
    /** Test rollover with GZIP compression and no parent raw file property.
     *  The compressor must be invoked directly on the elapsed file name.
     */
    @Test
    public void rolloverWithGzipAndNoParentTriggersCompression() throws Exception {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log.gz"); // GZ mode
        DummyTimeBasedPolicy dummyTimePolicy = new DummyTimeBasedPolicy();
        dummyTimePolicy.setElapsedPeriodsFileName("logs/app-2021-01-01.log.gz");
        policy.setTimeBasedFileNamingAndTriggeringPolicy(dummyTimePolicy);
        // No parent → getParentsRawFileProperty() will be null.

        policy.start();

        // Inject our recording compressor.
        RecordingCompressor compressor = new RecordingCompressor(CompressionMode.GZ);
        setPrivateField(policy, "compressor", compressor);
        // Use a dummy rename util – it should not be called in this path.
        RecordingRenameUtil renameUtil = new RecordingRenameUtil();
        setPrivateField(policy, "renameUtil", renameUtil);

        policy.rollover();

        // Verify compressor was called with the elapsed file name for both source and target.
        assertEquals("logs/app-2021-01-01.log.gz", compressor.original);
        assertEquals("logs/app-2021-01-01.log.gz", compressor.compressed);
        // The inner entry name is the file name *without* any directory components.
        assertEquals("app-2021-01-01.log.gz", compressor.innerEntry);
        // RenameUtil should stay idle.
        assertNull(renameUtil.src);
        assertNull(renameUtil.target);
    }

    /** --------------------------------------------------------------------- **/
    /** Test rollover with GZIP compression and a parent raw file property.
     *  The policy must rename the parent file to a temporary name and then
     *  compress the temporary file.
     */
    @Test
    public void rolloverWithGzipAndParentRenamesAndCompresses() throws Exception {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log.gz"); // GZ mode
        // Attach a parent whose raw file property is non‑null.
        policy.setParent(new DummyFileAppender<>("logs/app.log"));
        DummyTimeBasedPolicy dummyTimePolicy = new DummyTimeBasedPolicy();
        dummyTimePolicy.setElapsedPeriodsFileName("logs/app-2021-01-01.log.gz");
        policy.setTimeBasedFileNamingAndTriggeringPolicy(dummyTimePolicy);

        policy.start();

        // Recording utilities
        RecordingRenameUtil renameUtil = new RecordingRenameUtil();
        setPrivateField(policy, "renameUtil", renameUtil);
        RecordingCompressor compressor = new RecordingCompressor(CompressionMode.GZ);
        setPrivateField(policy, "compressor", compressor);

        policy.rollover();

        // Verify that rename was performed from the parent raw file to a temporary file.
        assertEquals("logs/app.log", renameUtil.src);
        assertTrue("Target of rename should end with .tmp", renameUtil.target.endsWith(".tmp"));

        // Verify that compression was performed on the temporary file.
        assertEquals(renameUtil.target, compressor.original);
        assertEquals("logs/app-2021-01-01.log.gz", compressor.compressed);
        assertEquals("app-2021-01-01.log.gz", compressor.innerEntry);
    }

    /** --------------------------------------------------------------------- **/
    /** Test that setting maxHistory and cleanHistoryOnStart triggers a clean‑up
     *  during start().
     */
    @Test
    public void startWithMaxHistoryAndCleanOnStartInvokesArchiveRemover() throws Exception {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        policy.setMaxHistory(3);
        policy.setCleanHistoryOnStart(true);
        DummyTimeBasedPolicy dummyTimePolicy = new DummyTimeBasedPolicy();
        DummyArchiveRemover archiveRemover = new DummyArchiveRemover();
        // plug the archive remover into the dummy time policy
        dummyTimePolicy.archiveRemover = archiveRemover;
        policy.setTimeBasedFileNamingAndTriggeringPolicy(dummyTimePolicy);
        // No parent needed for this test
        policy.start();

        // ArchiveRemover should have been configured with the maxHistory value.
        assertEquals(3, archiveRemover.getMaxHistory());
        // Since totalSizeCap is UNBOUNDED by default, the size cap should remain unchanged.
        assertEquals(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP, archiveRemover.getTotalSizeCap());
        // Clean‑up should have been invoked.
        assertTrue("cleanAsynchronously should have been called", archiveRemover.isCleanCalled());
        // cleanInstant should be close to the dummyTimePolicy's current time.
        assertEquals(Instant.ofEpochMilli(dummyTimePolicy.getCurrentTime()), archiveRemover.getCleanInstant());
    }

    /** --------------------------------------------------------------------- **/
    /** Simple getter / setter verification for maxHistory, cleanHistoryOnStart,
     *  and totalSizeCap.
     */
    @Test
    public void gettersAndSettersWork() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();

        policy.setMaxHistory(5);
        assertEquals(5, policy.getMaxHistory());

        policy.setCleanHistoryOnStart(true);
        assertTrue(policy.isCleanHistoryOnStart());

        FileSize size = new FileSize(1024L * 1024L); // 1 MB
        policy.setTotalSizeCap(size);
        // The internal field is private; we check via reflection.
        FileSize internal = (FileSize) getPrivateField(policy, "totalSizeCap");
        assertEquals(size, internal);
    }

    /** --------------------------------------------------------------------- **/
    /** Verify the toString implementation contains the expected prefix. */
    @Test
    public void toStringContainsClassNameAndHashCode() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        String s = policy.toString();
        assertThat(s, startsWith("c.q.l.core.rolling.TimeBasedRollingPolicy@"));
        // The hash code part after '@' must be the policy's hash code.
        String hashPart = s.substring(s.lastIndexOf('@') + 1);
        assertEquals(Integer.toHexString(System.identityHashCode(policy)), hashPart);
    }

    /** --------------------------------------------------------------------- **/
    /** Helper to read a private field via reflection. */
    private static Object getPrivateField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Helper to set a private field via reflection. */
    private static void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
