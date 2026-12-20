package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.rolling.TriggeringPolicy;
import ch.qos.logback.core.rolling.LengthCounter;
import org.junit.Test;
import java.io.File;
import java.time.Instant;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit tests for {@link TimeBasedRollingPolicy}.
 *
 * The tests use only the public API and small concrete helper classes defined
 * inside this test file. No external mocking frameworks are used, complying
 * with the requirement to construct real objects.
 */
public class TimeBasedRollingPolicyTest {

    // -------------------------------------------------------------------------
    // Helper / stub implementations
    // -------------------------------------------------------------------------

    /** A very small {@link Future} implementation that is already completed. */
    private static class CompletedFuture implements Future<Object> {
        @Override public boolean cancel(boolean mayInterruptIfRunning) { return false; }
        @Override public boolean isCancelled() { return false; }
        @Override public boolean isDone() { return true; }
        @Override public Object get() { return null; }
        @Override public Object get(long timeout, TimeUnit unit) { return null; }
    }

    /** Simple {@link LengthCounter} implementation used by the dummy triggering policy. */
    private static class SimpleLengthCounter implements LengthCounter {
        private long length = 0;
        @Override public void add(long len) { length += len; }
        @Override public long getLength() { return length; }
        @Override public void reset() { length = 0; }
    }

    /** Minimal {@link ArchiveRemover} stub that records whether {@code cleanAsynchronously} was invoked. */
    private static class DummyArchiveRemover implements ArchiveRemover {
        private final AtomicBoolean cleanCalled = new AtomicBoolean(false);
        private int maxHistory = CoreConstants.UNBOUNDED_HISTORY;
        private long totalSizeCap = CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP;

        @Override public void clean(Instant instant) { /* no‑op */ }
        @Override public void setMaxHistory(int maxHistory) { this.maxHistory = maxHistory; }
        @Override public void setTotalSizeCap(long totalSizeCap) { this.totalSizeCap = totalSizeCap; }
        @Override public Future<?> cleanAsynchronously(Instant now) {
            cleanCalled.set(true);
            return new CompletedFuture();
        }

        public boolean wasCleanCalled() { return cleanCalled.get(); }
    }

    /** Dummy implementation of {@link TimeBasedFileNamingAndTriggeringPolicy}. */
    private static class DummyTimeBasedPolicy implements TimeBasedFileNamingAndTriggeringPolicy<Object> {
        private TimeBasedRollingPolicy<Object> tbrp;
        private String elapsedFileName = "old.log";
        private String currentFileNameWithoutComp = "active.log";
        private long currentTime = System.currentTimeMillis();
        private final DummyArchiveRemover archiveRemover = new DummyArchiveRemover();
        private final SimpleLengthCounter lengthCounter = new SimpleLengthCounter();
        private boolean started = false;

        @Override public void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<Object> tbrp) {
            this.tbrp = tbrp;
        }
        @Override public String getElapsedPeriodsFileName() { return elapsedFileName; }
        @Override public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return currentFileNameWithoutComp;
        }
        @Override public ArchiveRemover getArchiveRemover() { return archiveRemover; }
        @Override public long getCurrentTime() { return currentTime; }
        @Override public void setCurrentTime(long now) { this.currentTime = now; }

        // ---- TriggeringPolicy methods ----
        @Override public boolean isTriggeringEvent(File activeFile, Object event) {
            // Simple deterministic behaviour for the test
            return true;
        }
        @Override public LengthCounter getLengthCounter() { return lengthCounter; }

        // ---- LifeCycle methods ----
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    // -------------------------------------------------------------------------
    // Public methods of TimeBasedRollingPolicy (extracted)
    // -------------------------------------------------------------------------
    // 1. void start()
    // 2. void stop()
    // 3. void setTimeBasedFileNamingAndTriggeringPolicy(TimeBasedFileNamingAndTriggeringPolicy<E>)
    // 4. TimeBasedFileNamingAndTriggeringPolicy<E> getTimeBasedFileNamingAndTriggeringPolicy()
    // 5. void rollover() throws RolloverFailure
    // 6. String getActiveFileName()
    // 7. boolean isTriggeringEvent(File activeFile, E event)
    // 8. LengthCounter getLengthCounter()
    // 9. int getMaxHistory()
    // 10. void setMaxHistory(int)
    // 11. boolean isCleanHistoryOnStart()
    // 12. void setCleanHistoryOnStart(boolean)
    // 13. String toString()
    // 14. void setTotalSizeCap(FileSize)

    // -------------------------------------------------------------------------
    // Basic functionality tests
    // -------------------------------------------------------------------------

    @Test(expected = IllegalStateException.class)
    public void start_withoutFileNamePattern_throwsIllegalStateException() {
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        // No file name pattern is set – start() must fail.
        policy.start();
    }

    @Test
    public void start_initialisesComponentsCorrectly() throws Exception {
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        // a simple pattern without compression suffix
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        DummyTimeBasedPolicy dummyPolicy = new DummyTimeBasedPolicy();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(dummyPolicy);

        policy.start();

        assertTrue("Policy should be started", policy.isStarted());

        // Verify that a Compressor instance has been created (private field)
        Field compressorField = TimeBasedRollingPolicy.class.getDeclaredField("compressor");
        compressorField.setAccessible(true);
        Compressor compressor = (Compressor) compressorField.get(policy);
        assertNotNull("Compressor should be initialised", compressor);
        assertEquals("Compression mode should be NONE for the given pattern",
                CompressionMode.NONE, policy.getCompressionMode());

        // Verify that the pattern without compression suffix is stored
        Field patternField = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePatternWithoutCompSuffix");
        patternField.setAccessible(true);
        FileNamePattern patternWithoutComp = (FileNamePattern) patternField.get(policy);
        assertNotNull("fileNamePatternWithoutCompSuffix must be set", patternWithoutComp);
    }

    @Test
    public void getActiveFileName_delegatesWhenParentPropertyIsNull() {
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        DummyTimeBasedPolicy dummyPolicy = new DummyTimeBasedPolicy();
        dummyPolicy.currentFileNameWithoutComp = "generated-active.log";
        policy.setTimeBasedFileNamingAndTriggeringPolicy(dummyPolicy);
        policy.start();

        // No parent raw file property is set => should delegate to the dummy policy
        String active = policy.getActiveFileName();
        assertEquals("generated-active.log", active);
    }

    @Test
    public void isTriggeringEvent_delegatesToUnderlyingPolicy() {
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        DummyTimeBasedPolicy dummyPolicy = new DummyTimeBasedPolicy() {
            @Override public boolean isTriggeringEvent(File activeFile, Object event) {
                // return true only for a specific dummy event
                return "trigger".equals(event);
            }
        };
        policy.setTimeBasedFileNamingAndTriggeringPolicy(dummyPolicy);
        policy.start();

        File dummyFile = new File("dummy.log");
        assertTrue(policy.isTriggeringEvent(dummyFile, "trigger"));
        assertFalse(policy.isTriggeringEvent(dummyFile, "no-trigger"));
    }

    @Test
    public void setAndGetMaxHistory_works() {
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setMaxHistory(7);
        assertEquals(7, policy.getMaxHistory());
    }

    @Test
    public void setAndGetCleanHistoryOnStart_works() {
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setCleanHistoryOnStart(true);
        assertTrue(policy.isCleanHistoryOnStart());
        policy.setCleanHistoryOnStart(false);
        assertFalse(policy.isCleanHistoryOnStart());
    }

    @Test
    public void toString_containsClassNameAndHashCode() {
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        String s = policy.toString();
        assertTrue(s.startsWith("c.q.l.core.rolling.TimeBasedRollingPolicy@"));
        // hash code part should be numeric
        String hashPart = s.substring(s.indexOf('@') + 1);
        assertTrue("Hash part should be a number", hashPart.matches("\\d+"));
    }

    @Test
    public void setTotalSizeCap_updatesInternalState() throws Exception {
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        FileSize size = new FileSize(1024L);
        policy.setTotalSizeCap(size);

        // Use reflection to read the private field
        Field totalSizeCapField = TimeBasedRollingPolicy.class.getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);
        FileSize internalSize = (FileSize) totalSizeCapField.get(policy);
        assertEquals(1024L, internalSize.getSize());
    }

    // -------------------------------------------------------------------------
    // Edge‑case / exception handling tests
    // -------------------------------------------------------------------------

    @Test
    public void rollover_withCompressionNoneAndNoParent_doesNotScheduleCompression() throws Exception {
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log"); // NONE compression
        DummyTimeBasedPolicy dummyPolicy = new DummyTimeBasedPolicy();
        dummyPolicy.elapsedFileName = "old.log";
        policy.setTimeBasedFileNamingAndTriggeringPolicy(dummyPolicy);
        policy.start();

        // No archive remover is configured because maxHistory is UNBOUNDED
        policy.rollover();

        // compressionFuture should still be null
        Field cfField = TimeBasedRollingPolicy.class.getDeclaredField("compressionFuture");
        cfField.setAccessible(true);
        Future<?> cf = (Future<?>) cfField.get(policy);
        assertNull("compressionFuture must remain null for NONE compression", cf);
    }

    @Test
    public void start_withMaxHistoryCreatesArchiveRemover_andCleansOnStartWhenFlagSet() throws Exception {
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        policy.setMaxHistory(3);
        policy.setCleanHistoryOnStart(true);
        DummyTimeBasedPolicy dummyPolicy = new DummyTimeBasedPolicy();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(dummyPolicy);
        policy.start();

        // ArchiveRemover should have been created and cleanAsynchronously called during start
        Field removerField = TimeBasedRollingPolicy.class.getDeclaredField("archiveRemover");
        removerField.setAccessible(true);
        ArchiveRemover remover = (ArchiveRemover) removerField.get(policy);
        assertNotNull("ArchiveRemover should be instantiated when maxHistory is set", remover);
        assertTrue("ArchiveRemover should be our DummyArchiveRemover",
                remover instanceof DummyArchiveRemover);
        DummyArchiveRemover dummyRemover = (DummyArchiveRemover) remover;
        assertTrue("cleanAsynchronously should have been invoked on start", dummyRemover.wasCleanCalled());
    }

    @Test
    public void stop_waitsForAsynchronousJobs_andHandlesTimeoutGracefully() throws Exception {
        // We fabricate a Future that throws a TimeoutException when get() is called.
        Future<?> timeoutFuture = new Future<Object>() {
            @Override public boolean cancel(boolean mayInterruptIfRunning) { return false; }
            @Override public boolean isCancelled() { return false; }
            @Override public boolean isDone() { return false; }
            @Override public Object get() throws InterruptedException, ExecutionException {
                return null;
            }
            @Override public Object get(long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
                throw new TimeoutException("simulated timeout");
            }
        };

        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        DummyTimeBasedPolicy dummyPolicy = new DummyTimeBasedPolicy();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(dummyPolicy);
        policy.start();

        // Inject the timeoutFuture into the private fields using reflection
        Field compFutureField = TimeBasedRollingPolicy.class.getDeclaredField("compressionFuture");
        compFutureField.setAccessible(true);
        compFutureField.set(policy, timeoutFuture);
        Field cleanFutureField = TimeBasedRollingPolicy.class.getDeclaredField("cleanUpFuture");
        cleanFutureField.setAccessible(true);
        cleanFutureField.set(policy, timeoutFuture);

        // No exception should escape stop()
        policy.stop();
        // After stop the policy should be marked as not started
        assertFalse(policy.isStarted());
    }

    // -------------------------------------------------------------------------
    // Helper methods for reflection (used in several tests)
    // -------------------------------------------------------------------------

    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
