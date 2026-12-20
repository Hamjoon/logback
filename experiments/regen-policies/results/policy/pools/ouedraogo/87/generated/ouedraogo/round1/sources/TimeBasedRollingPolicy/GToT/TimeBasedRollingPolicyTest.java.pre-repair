package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.time.Instant;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicyTest {

    /** -----------------------------------------------------------------------
     *  Minimal Context implementation – only the methods required by the
     *  classes under test are provided.
     *  -------------------------------------------------------------------- */
    private static class SimpleContext implements Context {
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public StatusManager getStatusManager() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void reset() {}
    }

    /** -----------------------------------------------------------------------
     *  Stub ArchiveRemover – records the values it receives and whether the
     *  asynchronous clean method has been invoked.
     *  -------------------------------------------------------------------- */
    private static class StubArchiveRemover implements ArchiveRemover {
        int maxHistory = CoreConstants.UNBOUNDED_HISTORY;
        long totalSizeCap = CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP;
        boolean cleanAsyncCalled = false;
        Instant cleanInstant = null;

        @Override public void clean(Instant instant) { /* no‑op */ }

        @Override public void setMaxHistory(int maxHistory) { this.maxHistory = maxHistory; }

        @Override public void setTotalSizeCap(long totalSizeCap) { this.totalSizeCap = totalSizeCap; }

        @Override public Future<?> cleanAsynchronously(Instant now) {
            cleanAsyncCalled = true;
            cleanInstant = now;
            return null; // we never use the Future in the tests
        }

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** -----------------------------------------------------------------------
     *  Stub TimeBasedFileNamingAndTriggeringPolicy – returns fixed values for
     *  the methods required by the policy under test.
     *  -------------------------------------------------------------------- */
    private static class StubTimeBasedFileNamingAndTriggeringPolicy<E>
            implements TimeBasedFileNamingAndTriggeringPolicy<E> {

        private TimeBasedRollingPolicy<E> tbrp;
        private final String elapsedFileName = "log-2023-01-01.log";
        private final String currentFileName = "log-2023-01-02.log";
        private final StubArchiveRemover archiveRemover = new StubArchiveRemover();
        private long currentTime = System.currentTimeMillis();
        private final AtomicBoolean started = new AtomicBoolean(false);
        private final AtomicBoolean stopped = new AtomicBoolean(false);
        private final AtomicBoolean triggeringCalled = new AtomicBoolean(false);
        private Context context;

        @Override public void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<E> tbrp) {
            this.tbrp = tbrp;
        }

        @Override public String getElapsedPeriodsFileName() { return elapsedFileName; }

        @Override public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return currentFileName;
        }

        @Override public ArchiveRemover getArchiveRemover() { return archiveRemover; }

        @Override public long getCurrentTime() { return currentTime; }

        @Override public void setCurrentTime(long now) { this.currentTime = now; }

        @Override public boolean isTriggeringEvent(File activeFile, E event) {
            triggeringCalled.set(true);
            return false;
        }

        @Override public void setContext(Context context) { this.context = context; }

        @Override public Context getContext() { return context; }

        @Override public void start() { started.set(true); }

        @Override public void stop() { stopped.set(true); }

        @Override public boolean isStarted() { return started.get(); }

        // The following methods are required by the ContextAware interface
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    private TimeBasedRollingPolicy<Object> policy;
    private SimpleContext context;

    @Before
    public void setUp() {
        policy = new TimeBasedRollingPolicy<>();
        context = new SimpleContext();
        policy.setContext(context);
    }

    /** -----------------------------------------------------------------------
     *  1. start() – missing file name pattern should throw IllegalStateException.
     *  -------------------------------------------------------------------- */
    @Test(expected = IllegalStateException.class)
    public void startWithoutFileNamePatternShouldThrow() {
        // No call to setFileNamePattern – the policy must fail
        policy.start();
    }

    /** -----------------------------------------------------------------------
     *  2. start() – with a valid pattern, the policy should start and initialise
     *     the internal components (compressor, renameUtil, etc.).
     *  -------------------------------------------------------------------- */
    @Test
    public void startWithValidPatternInitialisesComponents() {
        // pattern without compression suffix → CompressionMode.NONE
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        policy.start();

        assertTrue("Policy should be started", policy.isStarted());
        // internal compressor must be created with NONE mode
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());
        // a default TimeBasedFileNamingAndTriggeringPolicy should be present
        assertNotNull("Naming & triggering policy must be non‑null after start",
                policy.getTimeBasedFileNamingAndTriggeringPolicy());
    }

    /** -----------------------------------------------------------------------
     *  3. getActiveFileName() – when the parent does not specify a file name,
     *     the policy must delegate to the naming policy.
     *  -------------------------------------------------------------------- */
    @Test
    public void getActiveFileNameUsesNamingPolicyWhenParentFileIsNull() {
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        StubTimeBasedFileNamingAndTriggeringPolicy<Object> stubNaming = new StubTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(stubNaming);
        policy.start();

        // No parent is set, therefore getParentsRawFileProperty() returns null
        String active = policy.getActiveFileName();
        assertEquals("Should return the current period file name from the naming policy",
                stubNaming.getCurrentPeriodsFileNameWithoutCompressionSuffix(), active);
    }

    /** -----------------------------------------------------------------------
     *  4. isTriggeringEvent() – must delegate to the underlying naming policy.
     *  -------------------------------------------------------------------- */
    @Test
    public void isTriggeringEventDelegatesToNamingPolicy() {
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        StubTimeBasedFileNamingAndTriggeringPolicy<Object> stubNaming = new StubTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(stubNaming);
        policy.start();

        File dummyFile = new File("dummy.log");
        boolean result = policy.isTriggeringEvent(dummyFile, new Object());

        // Our stub always returns false
        assertFalse("Delegated result should be false", result);
        // Verify that the stub was indeed called
        assertTrue("Naming policy should have been consulted", stubNaming.triggeringCalled.get());
    }

    /** -----------------------------------------------------------------------
     *  5. getMaxHistory() / setMaxHistory() – basic getter / setter test.
     *  -------------------------------------------------------------------- */
    @Test
    public void maxHistoryGetterSetterWork() {
        policy.setMaxHistory(7);
        assertEquals(7, policy.getMaxHistory());
    }

    /** -----------------------------------------------------------------------
     *  6. cleanHistoryOnStart flag – when true and maxHistory is set, the
     *     ArchiveRemover must be asked to clean asynchronously during start().
     *  -------------------------------------------------------------------- */
    @Test
    public void cleanHistoryOnStartTriggersArchiveRemover() {
        StubTimeBasedFileNamingAndTriggeringPolicy<Object> stubNaming = new StubTimeBasedFileNamingAndTriggeringPolicy<>();
        StubArchiveRemover remover = (StubArchiveRemover) stubNaming.getArchiveRemover();

        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        policy.setTimeBasedFileNamingAndTriggeringPolicy(stubNaming);
        policy.setMaxHistory(5);
        policy.setCleanHistoryOnStart(true);
        policy.start();

        assertTrue("ArchiveRemover.cleanAsynchronously should have been called", remover.cleanAsyncCalled);
        // The instant used for cleaning must be the current time reported by the stub naming policy
        assertEquals(Instant.ofEpochMilli(stubNaming.getCurrentTime()), remover.cleanInstant);
    }

    /** -----------------------------------------------------------------------
     *  7. rollover() – with CompressionMode.NONE and no parent raw file property,
     *     the method should complete without throwing and must schedule archive
     *     clean‑up if an ArchiveRemover is present.
     *  -------------------------------------------------------------------- */
    @Test
    public void rolloverWithoutCompressionExecutesCleanUpIfConfigured() throws Exception {
        // Prepare naming policy that supplies an ArchiveRemover
        StubTimeBasedFileNamingAndTriggeringPolicy<Object> stubNaming = new StubTimeBasedFileNamingAndTriggeringPolicy<>();
        StubArchiveRemover remover = (StubArchiveRemover) stubNaming.getArchiveRemover();

        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log"); // NONE compression
        policy.setTimeBasedFileNamingAndTriggeringPolicy(stubNaming);
        policy.setMaxHistory(3); // enables archiveRemover
        policy.start();

        // No exception expected
        policy.rollover();

        // Verify that cleanAsynchronously was invoked
        assertTrue("ArchiveRemover.cleanAsynchronously should have been called after rollover",
                remover.cleanAsyncCalled);
    }

    /** -----------------------------------------------------------------------
     *  8. toString() – must contain the class name and the hash code.
     *  -------------------------------------------------------------------- */
    @Test
    public void toStringContainsClassNameAndHashCode() {
        String str = policy.toString();
        assertTrue("toString should contain class name", str.contains("TimeBasedRollingPolicy"));
        assertTrue("toString should contain hash code", str.endsWith(Integer.toHexString(System.identityHashCode(policy))));
    }

    /** -----------------------------------------------------------------------
     *  9. setTotalSizeCap() – simple setter test (the method only records the value).
     *  -------------------------------------------------------------------- */
    @Test
    public void setTotalSizeCapUpdatesInternalState() {
        FileSize cap = new FileSize(1024L * 1024L); // 1 MB
        policy.setTotalSizeCap(cap);
        // Use reflection to read the private field (allowed for testing)
        try {
            java.lang.reflect.Field field = TimeBasedRollingPolicy.class.getDeclaredField("totalSizeCap");
            field.setAccessible(true);
            FileSize stored = (FileSize) field.get(policy);
            assertEquals("Stored totalSizeCap must match the one set", cap.getSize(), stored.getSize());
        } catch (Exception e) {
            fail("Reflection failed: " + e.getMessage());
        }
    }
}
