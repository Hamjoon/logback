package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.File;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link TimeBasedRollingPolicy}.
 * The tests use lightweight concrete stubs for all Logback interfaces
 * ( {@link TimeBasedFileNamingAndTriggeringPolicy}, {@link ArchiveRemover},
 * {@link Compressor}, {@link RenameUtil} ) and replace the internal
 * instances of {@code TimeBasedRollingPolicy} via reflection.  No external
 * Logback classes are mocked; only the public API is exercised.
 */
public class TimeBasedRollingPolicyTest {

    private TimeBasedRollingPolicy<Object> policy;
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

    /** Minimal {@link Context} implementation. */
    private static class SimpleContext implements Context {
        @Override public String getName() { return "test"; }
        @Override public StatusManager getStatusManager() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void setName(String name) {}
    }

    /** Stub for {@link ArchiveRemover}. */
    private static class SimpleArchiveRemover implements ArchiveRemover {
        int maxHistory = CoreConstants.UNBOUNDED_HISTORY;
        long totalSizeCap = CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP;
        boolean cleanCalled = false;
        Instant cleanInstant = null;
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void setMaxHistory(int maxHistory) { this.maxHistory = maxHistory; }
        @Override public void setTotalSizeCap(long totalSizeCap) { this.totalSizeCap = totalSizeCap; }
        @Override public void clean(Instant instant) { cleanCalled = true; cleanInstant = instant; }
        @Override public Future<?> cleanAsynchronously(Instant now) {
            cleanCalled = true;
            cleanInstant = now;
            return CompletableFuture.completedFuture(null);
        }
    }

    /** Stub for {@link TimeBasedFileNamingAndTriggeringPolicy}. */
    private static class SimpleTimeBasedPolicy implements TimeBasedFileNamingAndTriggeringPolicy<Object> {
        private TimeBasedRollingPolicy<Object> tbrp;
        private SimpleArchiveRemover archiveRemover = new SimpleArchiveRemover();
        private long currentTime = System.currentTimeMillis();

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        @Override public void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<Object> tbrp) {
            this.tbrp = tbrp;
        }
        @Override public String getElapsedPeriodsFileName() {
            return "log-2023-01-01.log";
        }
        @Override public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return "log-2023-01-02.log";
        }
        @Override public ArchiveRemover getArchiveRemover() { return archiveRemover; }
        @Override public long getCurrentTime() { return currentTime; }
        @Override public void setCurrentTime(long now) { this.currentTime = now; }

        @Override public boolean isStarted() { return true; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isTriggeringEvent(File activeFile, Object event) { return false; }
    }

    /** Stub for {@link Compressor}. */
    private static class SimpleCompressor extends Compressor {
        String lastFileToCompress;
        String lastCompressedFile;
        String lastInnerEntry;
        SimpleCompressor(CompressionMode mode) { super(mode); }
        @Override public Future<?> asyncCompress(String nameOfFile2Compress,
                                                String nameOfCompressedFile,
                                                String innerEntryName) throws RolloverFailure {
            this.lastFileToCompress = nameOfFile2Compress;
            this.lastCompressedFile = nameOfCompressedFile;
            this.lastInnerEntry = innerEntryName;
            return CompletableFuture.completedFuture(null);
        }
    }

    /** Stub for {@link RenameUtil}. */
    private static class SimpleRenameUtil extends RenameUtil {
        String src;
        String target;
        @Override public void rename(String src, String target) throws RolloverFailure {
            this.src = src;
            this.target = target;
        }
    }

    /** Minimal {@link FileAppender} that only supplies a file name. */
    private static class SimpleFileAppender extends FileAppender<Object> {
        private final String fileName;
        SimpleFileAppender(String fileName) { this.fileName = fileName; }
        @Override protected void append(Object eventObject) {}
        @Override public String getFile() { return fileName; }
        @Override public void start() {}
        @Override public void stop() {}
    }

    /*** Reflection utilities ***/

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

    /*** Test cases ***/

    @Test(expected = IllegalStateException.class)
    public void testStartWithoutFileNamePatternThrows() {
        // No pattern set – start() must throw IllegalStateException
        policy.start();
    }

    @Test
    public void testStartWithPatternAndCleanHistoryOnStart() {
        // configure policy
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        SimpleTimeBasedPolicy tbPolicy = new SimpleTimeBasedPolicy();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(tbPolicy);
        policy.setMaxHistory(3);
        policy.setCleanHistoryOnStart(true);
        // replace internal renameUtil/compressor with simple stubs (not needed for this test)
        setPrivateField(policy, "renameUtil", new SimpleRenameUtil());
        setPrivateField(policy, "compressor", new SimpleCompressor(CompressionMode.NONE));

        // start policy
        policy.start();

        // verify archive remover received the maxHistory and clean was triggered
        SimpleArchiveRemover remover = (SimpleArchiveRemover) tbPolicy.getArchiveRemover();
        assertEquals(3, remover.maxHistory);
        assertTrue("cleanAsynchronously should have been called", remover.cleanCalled);
        assertNotNull(remover.cleanInstant);
        assertTrue(policy.isStarted());
    }

    @Test
    public void testGetActiveFileNameUsesParentWhenSet() {
        // parent appender supplies a file name
        SimpleFileAppender appender = new SimpleFileAppender("parent.log");
        policy.setParent(appender);
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        policy.setTimeBasedFileNamingAndTriggeringPolicy(new SimpleTimeBasedPolicy());
        setPrivateField(policy, "renameUtil", new SimpleRenameUtil());
        setPrivateField(policy, "compressor", new SimpleCompressor(CompressionMode.NONE));
        policy.start();

        assertEquals("parent.log", policy.getActiveFileName());
    }

    @Test
    public void testGetActiveFileNameFallsBackToCurrentPeriod() {
        // no parent – should fall back to current period file name
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        SimpleTimeBasedPolicy tbPolicy = new SimpleTimeBasedPolicy();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(tbPolicy);
        setPrivateField(policy, "renameUtil", new SimpleRenameUtil());
        setPrivateField(policy, "compressor", new SimpleCompressor(CompressionMode.NONE));
        policy.start();

        assertEquals(tbPolicy.getCurrentPeriodsFileNameWithoutCompressionSuffix(),
                     policy.getActiveFileName());
    }

    @Test
    public void testRolloverCompressionNoneWithParentRenamesFile() throws Exception {
        // configure with NONE compression and a parent file
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        SimpleFileAppender appender = new SimpleFileAppender("parent.log");
        policy.setParent(appender);
        SimpleRenameUtil renameUtil = new SimpleRenameUtil();
        setPrivateField(policy, "renameUtil", renameUtil);
        SimpleCompressor compressor = new SimpleCompressor(CompressionMode.NONE);
        setPrivateField(policy, "compressor", compressor);
        SimpleTimeBasedPolicy tbPolicy = new SimpleTimeBasedPolicy();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(tbPolicy);
        policy.start();

        // invoke rollover
        policy.rollover();

        // verify rename was performed with correct arguments
        assertEquals("parent.log", renameUtil.src);
        assertEquals(tbPolicy.getElapsedPeriodsFileName(), renameUtil.target);
        // no compression future should have been created
        assertNull(getPrivateField(policy, "compressionFuture"));
    }

    @Test
    public void testRolloverCompressionNoneWithoutParentDoesNothing() throws Exception {
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        SimpleRenameUtil renameUtil = new SimpleRenameUtil();
        setPrivateField(policy, "renameUtil", renameUtil);
        SimpleCompressor compressor = new SimpleCompressor(CompressionMode.NONE);
        setPrivateField(policy, "compressor", compressor);
        SimpleTimeBasedPolicy tbPolicy = new SimpleTimeBasedPolicy();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(tbPolicy);
        policy.start();

        policy.rollover();

        // rename should not have been called
        assertNull(renameUtil.src);
        assertNull(renameUtil.target);
        // compressionFuture should stay null
        assertNull(getPrivateField(policy, "compressionFuture"));
    }

    @Test
    public void testRolloverWithCompressionCreatesAsyncTask() throws Exception {
        // pattern with .gz forces GZ compression mode
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.gz");
        SimpleRenameUtil renameUtil = new SimpleRenameUtil();
        setPrivateField(policy, "renameUtil", renameUtil);
        SimpleCompressor compressor = new SimpleCompressor(CompressionMode.GZ);
        setPrivateField(policy, "compressor", compressor);
        SimpleTimeBasedPolicy tbPolicy = new SimpleTimeBasedPolicy();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(tbPolicy);
        policy.start();

        policy.rollover();

        // No rename (parentsRawFileProperty is null)
        assertNull(renameUtil.src);
        // asyncCompress should have been invoked
        assertEquals(tbPolicy.getElapsedPeriodsFileName(),
                     compressor.lastFileToCompress);
        assertEquals(tbPolicy.getElapsedPeriodsFileName(),
                     compressor.lastCompressedFile);
        // inner entry name is the stem after last slash
        String expectedStem = FileFilterUtil.afterLastSlash(tbPolicy.getElapsedPeriodsFileName());
        assertEquals(expectedStem, compressor.lastInnerEntry);
    }

    @Test
    public void testRolloverWithParentAndCompressionInvokesRenameAndCompress() throws Exception {
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.gz");
        SimpleFileAppender appender = new SimpleFileAppender("parent.log");
        policy.setParent(appender);
        SimpleRenameUtil renameUtil = new SimpleRenameUtil();
        setPrivateField(policy, "renameUtil", renameUtil);
        SimpleCompressor compressor = new SimpleCompressor(CompressionMode.GZ);
        setPrivateField(policy, "compressor", compressor);
        SimpleTimeBasedPolicy tbPolicy = new SimpleTimeBasedPolicy();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(tbPolicy);
        policy.start();

        policy.rollover();

        // renameRawAndAsyncCompress should have been used:
        // 1) rename from parent file to a temporary file
        assertEquals("parent.log", renameUtil.src);
        assertTrue("Target should be a temporary file ending with .tmp",
                renameUtil.target.endsWith(".tmp"));
        // 2) asyncCompress should have been called with the temporary file as source
        assertEquals(renameUtil.target, compressor.lastFileToCompress);
        assertEquals(tbPolicy.getElapsedPeriodsFileName(), compressor.lastCompressedFile);
        String expectedStem = FileFilterUtil.afterLastSlash(tbPolicy.getElapsedPeriodsFileName());
        assertEquals(expectedStem, compressor.lastInnerEntry);
    }

    @Test
    public void testIsTriggeringEventDelegatesToUnderlyingPolicy() {
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        // custom TimeBasedFileNamingAndTriggeringPolicy that returns true
        TimeBasedFileNamingAndTriggeringPolicy<Object> delegatingPolicy = new TimeBasedFileNamingAndTriggeringPolicy<Object>() {
            @Override public void setContext(Context context) {}
            @Override public Context getContext() { return null; }
            @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<Object> tbrp) {}
            @Override public String getElapsedPeriodsFileName() { return null; }
            @Override public String getCurrentPeriodsFileNameWithoutCompressionSuffix() { return null; }
            @Override public ArchiveRemover getArchiveRemover() { return null; }
            @Override public long getCurrentTime() { return 0; }
            @Override public void setCurrentTime(long now) {}
            @Override public boolean isStarted() { return true; }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isTriggeringEvent(File activeFile, Object event) { return true; }
        };
        policy.setTimeBasedFileNamingAndTriggeringPolicy(delegatingPolicy);
        setPrivateField(policy, "renameUtil", new SimpleRenameUtil());
        setPrivateField(policy, "compressor", new SimpleCompressor(CompressionMode.NONE));
        policy.start();

        File dummyFile = new File("dummy.log");
        Object dummyEvent = new Object();
        assertTrue(policy.isTriggeringEvent(dummyFile, dummyEvent));
    }

    @Test
    public void testToStringContainsHashCode() {
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        setPrivateField(policy, "renameUtil", new SimpleRenameUtil());
        setPrivateField(policy, "compressor", new SimpleCompressor(CompressionMode.NONE));
        policy.setTimeBasedFileNamingAndTriggeringPolicy(new SimpleTimeBasedPolicy());
        policy.start();

        String s = policy.toString();
        assertTrue(s.startsWith("c.q.l.core.rolling.TimeBasedRollingPolicy@"));
        // the part after '@' should be the hash code in decimal
        String hashPart = s.substring(s.indexOf('@') + 1);
        assertEquals(Integer.toHexString(policy.hashCode()), Integer.toHexString(Integer.parseInt(hashPart)));
    }

    @Test
    public void testSetTotalSizeCapUpdatesInternalState() throws Exception {
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        setPrivateField(policy, "renameUtil", new SimpleRenameUtil());
        setPrivateField(policy, "compressor", new SimpleCompressor(CompressionMode.NONE));
        policy.setTimeBasedFileNamingAndTriggeringPolicy(new SimpleTimeBasedPolicy());
        policy.start();

        FileSize newCap = new FileSize(1024L * FileSize.KB_COEFFICIENT); // 1 MB
        policy.setTotalSizeCap(newCap);

        // Verify via reflection that the field was updated
        FileSize stored = (FileSize) getPrivateField(policy, "totalSizeCap");
        assertEquals(newCap.getSize(), stored.getSize());
    }

    @Test
    public void testStopWaitsForAsynchronousJobs() throws Exception {
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        setPrivateField(policy, "renameUtil", new SimpleRenameUtil());
        // Create a compressor that returns a future that we can control
        SimpleCompressor compressor = new SimpleCompressor(CompressionMode.NONE) {
            @Override public Future<?> asyncCompress(String a, String b, String c) {
                // Return a future that blocks for a short time
                return CompletableFuture.runAsync(() -> {
                    try { Thread.sleep(50); } catch (InterruptedException ignored) {}
                });
            }
        };
        setPrivateField(policy, "compressor", compressor);
        SimpleTimeBasedPolicy tbPolicy = new SimpleTimeBasedPolicy();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(tbPolicy);
        policy.start();

        // Trigger a rollover that will set compressionFuture
        policy.rollover();

        // Ensure compressionFuture is set
        Future<?> cf = (Future<?>) getPrivateField(policy, "compressionFuture");
        assertNotNull(cf);
        // Stop should wait for the future to complete without throwing
        policy.stop();
        assertTrue(cf.isDone());
    }
}
