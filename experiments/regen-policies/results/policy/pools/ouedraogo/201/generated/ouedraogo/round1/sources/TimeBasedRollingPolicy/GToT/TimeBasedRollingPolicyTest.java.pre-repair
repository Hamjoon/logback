package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.time.Instant;
import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link TimeBasedRollingPolicy}.
 *
 * The suite follows the steps required in the task description:
 * 1. Lists all public methods.
 * 2. Provides a basic test for each method.
 * 3. Identifies edge‑cases / exception scenarios.
 * 4. Adds dedicated tests for those edge‑cases.
 * 5. Merges everything into a single test class.
 */
public class TimeBasedRollingPolicyTest {

    /* --------------------------------------------------------------------- */
    /* Helper / stub implementations                                          */
    /* --------------------------------------------------------------------- */

    /** Simple {@link ArchiveRemover} that records calls for verification. */
    static class SimpleArchiveRemover implements ArchiveRemover {

        volatile boolean cleanCalled = false;
        volatile int maxHistory = -1;
        volatile long totalSizeCap = -1L;
        volatile Instant cleanInstant = null;

        @Override
        public void clean(Instant instant) {
            this.cleanCalled = true;
            this.cleanInstant = instant;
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
            this.cleanCalled = true;
            this.cleanInstant = now;
            return CompletableFuture.completedFuture(null);
        }

        /* ----- ContextAware methods (no‑op) -------------------------------- */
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

    /** Minimal {@link TimeBasedFileNamingAndTriggeringPolicy} implementation. */
    static class SimpleTimeBasedPolicy implements TimeBasedFileNamingAndTriggeringPolicy<Object> {

        private TimeBasedRollingPolicy<Object> tbrp;
        private final SimpleArchiveRemover archiveRemover = new SimpleArchiveRemover();
        private long currentTime = System.currentTimeMillis();

        @Override public void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<Object> tbrp) {
            this.tbrp = tbrp;
        }

        @Override public String getElapsedPeriodsFileName() {
            return "log-2021-01-01.log";
        }

        @Override public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return "log-current.log";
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

        @Override public boolean isTriggeringEvent(File activeFile, Object event) {
            return false;
        }

        @Override public LengthCounter getLengthCounter() {
            return new LengthCounter() {
                private long len = 0L;
                @Override public void add(long l) { len += l; }
                @Override public long getLength() { return len; }
                @Override public void reset() { len = 0L; }
            };
        }

        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }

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

    /** Dummy {@link FileAppender} that simply returns a predefined file name. */
    static class DummyFileAppender extends FileAppender<Object> {
        private final String fileName;

        DummyFileAppender(String fileName) {
            this.fileName = fileName;
        }

        @Override public String getFile() {
            return fileName;
        }
    }

    /** Future implementation that throws a {@link TimeoutException} when {@code get} is called. */
    static class TimeoutFuture implements Future<Object> {
        @Override public boolean cancel(boolean mayInterruptIfRunning) { return false; }
        @Override public boolean isCancelled() { return false; }
        @Override public boolean isDone() { return false; }
        @Override public Object get() throws InterruptedException, ExecutionException {
            throw new TimeoutException("simulated timeout");
        }
        @Override public Object get(long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
            throw new TimeoutException("simulated timeout");
        }
    }

    /* --------------------------------------------------------------------- */
    /* Test fixture                                                          */
    /* --------------------------------------------------------------------- */

    private Context context;
    private TimeBasedRollingPolicy<Object> policy;

    @Before
    public void setUp() {
        context = new ContextBase();
        policy = new TimeBasedRollingPolicy<>();
        policy.setContext(context);
    }

    /* --------------------------------------------------------------------- */
    /* 1. Basic tests for each public method                                 */
    /* --------------------------------------------------------------------- */

    /** public void start() – normal start with a valid file name pattern. */
    @Test
    public void testStartInitialisesComponents() {
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log"); // no compression suffix → NONE
        policy.setTimeBasedFileNamingAndTriggeringPolicy(new SimpleTimeBasedPolicy());

        policy.start();

        assertTrue("Policy should be started", policy.isStarted());
        // the internal fileNamePatternWithoutCompSuffix must be non‑null after start()
        assertNotNull("fileNamePatternWithoutCompSuffix should be initialised",
                getPrivateField(policy, "fileNamePatternWithoutCompSuffix"));
    }

    /** public void start() – when no file name pattern is supplied. */
    @Test(expected = IllegalStateException.class)
    public void testStartWithoutFileNamePatternThrows() {
        // do NOT call setFileNamePattern
        policy.start(); // should throw IllegalStateException
    }

    /** protected boolean isUnboundedTotalSizeCap() – default case (unbounded). */
    @Test
    public void testIsUnboundedTotalSizeCapDefault() {
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        policy.setTimeBasedFileNamingAndTriggeringPolicy(new SimpleTimeBasedPolicy());
        policy.start();

        assertTrue("Default totalSizeCap is unbounded", invokeIsUnboundedTotalSizeCap(policy));
    }

    /** public void setTotalSizeCap(FileSize) – changes boundedness. */
    @Test
    public void testSetTotalSizeCapChangesBoundedness() {
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        policy.setTimeBasedFileNamingAndTriggeringPolicy(new SimpleTimeBasedPolicy());
        policy.start();

        policy.setTotalSizeCap(new FileSize(1024L)); // 1 KB

        assertFalse("After setting a finite size cap the policy is bounded",
                invokeIsUnboundedTotalSizeCap(policy));
    }

    /** public String getActiveFileName() – when parent appender supplies a file name. */
    @Test
    public void testGetActiveFileNameUsesParentFile() {
        DummyFileAppender appender = new DummyFileAppender("parent.log");
        policy.setParent(appender);
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        policy.setTimeBasedFileNamingAndTriggeringPolicy(new SimpleTimeBasedPolicy());
        policy.start();

        assertEquals("parent.log", policy.getActiveFileName());
    }

    /** public String getActiveFileName() – when parent does NOT supply a file name. */
    @Test
    public void testGetActiveFileNameFallsBackToPolicy() {
        // no parent set
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        SimpleTimeBasedPolicy simplePolicy = new SimpleTimeBasedPolicy();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(simplePolicy);
        policy.start();

        assertEquals(simplePolicy.getCurrentPeriodsFileNameWithoutCompressionSuffix(),
                policy.getActiveFileName());
    }

    /** public boolean isTriggeringEvent(File, E) – delegated to the sub‑policy. */
    @Test
    public void testIsTriggeringEventDelegates() {
        SimpleTimeBasedPolicy simplePolicy = new SimpleTimeBasedPolicy() {
            @Override public boolean isTriggeringEvent(File activeFile, Object event) {
                return true; // forced true for the test
            }
        };
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        policy.setTimeBasedFileNamingAndTriggeringPolicy(simplePolicy);
        policy.start();

        assertTrue(policy.isTriggeringEvent(new File("dummy"), new Object()));
    }

    /** public int getMaxHistory() / public void setMaxHistory(int). */
    @Test
    public void testMaxHistoryGetterSetter() {
        policy.setMaxHistory(5);
        assertEquals(5, policy.getMaxHistory());
    }

    /** public boolean isCleanHistoryOnStart() / public void setCleanHistoryOnStart(boolean). */
    @Test
    public void testCleanHistoryOnStartGetterSetter() {
        policy.setCleanHistoryOnStart(true);
        assertTrue(policy.isCleanHistoryOnStart());
        policy.setCleanHistoryOnStart(false);
        assertFalse(policy.isCleanHistoryOnStart());
    }

    /** public String toString() – returns a non‑null string containing the class name. */
    @Test
    public void testToStringContainsClassName() {
        assertThat(policy.toString(), containsString("TimeBasedRollingPolicy"));
    }

    /** public LengthCounter getLengthCounter() – delegated to sub‑policy. */
    @Test
    public void testGetLengthCounterDelegates() {
        SimpleTimeBasedPolicy simplePolicy = new SimpleTimeBasedPolicy();
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        policy.setTimeBasedFileNamingAndTriggeringPolicy(simplePolicy);
        policy.start();

        LengthCounter lc = policy.getLengthCounter();
        lc.add(10L);
        assertEquals(10L, lc.getLength());
    }

    /** public void rollover() – basic path with archive remover. */
    @Test
    public void testRolloverTriggersArchiveCleaner() throws Exception {
        SimpleTimeBasedPolicy simplePolicy = new SimpleTimeBasedPolicy();
        SimpleArchiveRemover remover = (SimpleArchiveRemover) simplePolicy.getArchiveRemover();

        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        policy.setMaxHistory(1);               // forces creation of archiveRemover
        policy.setTimeBasedFileNamingAndTriggeringPolicy(simplePolicy);
        policy.start();

        // invoke rollover
        policy.rollover();

        assertTrue("ArchiveRemover.cleanAsynchronously should have been called",
                remover.cleanCalled);
        assertNotNull("Instant passed to cleanAsynchronously must not be null",
                remover.cleanInstant);
    }

    /** public void stop() – normal stop when no async jobs are pending. */
    @Test
    public void testStopWhenStarted() {
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        policy.setTimeBasedFileNamingAndTriggeringPolicy(new SimpleTimeBasedPolicy());
        policy.start();

        // should not throw any exception
        policy.stop();
        assertFalse("After stop, policy should report not started", policy.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /* 2. Edge‑case / exception scenario tests                               */
    /* --------------------------------------------------------------------- */

    /** start() – verify that a warning is logged when maxHistory is UNBOUNDED but totalSizeCap is bounded. */
    @Test
    public void testStartWarnsWhenTotalSizeCapIgnored() {
        // capture warnings via a custom StatusManager
        TestStatusManager statusManager = new TestStatusManager();
        context.setStatusManager(statusManager);

        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        policy.setTotalSizeCap(new FileSize(1024L)); // bounded size cap
        policy.setTimeBasedFileNamingAndTriggeringPolicy(new SimpleTimeBasedPolicy());
        policy.start();

        // Expect a warning containing the CoreConstants.SEE_FNP_NOT_SET message
        assertTrue("A warning about ignoring totalSizeCap should be logged",
                statusManager.containsWarningContaining("ignoring 'totalSizeCap'"));
    }

    /** stop() – verify that a TimeoutException from an async job is handled gracefully. */
    @Test
    public void testStopHandlesTimeoutExceptionFromFuture() throws Exception {
        // Create a subclass exposing the protected fields so we can inject our own Future
        class TestablePolicy extends TimeBasedRollingPolicy<Object> {
            void setCompressionFuture(Future<?> f) { this.compressionFuture = f; }
        }
        TestablePolicy tp = new TestablePolicy();
        tp.setContext(context);
        tp.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        tp.setTimeBasedFileNamingAndTriggeringPolicy(new SimpleTimeBasedPolicy());
        tp.start();

        // inject a Future that throws TimeoutException on get()
        tp.setCompressionFuture(new TimeoutFuture());

        // stop should swallow the exception and not re‑throw
        tp.stop();
        // No assertion needed – test passes if no exception propagates
    }

    /** rollover() – when compressionMode is NONE and a parent file is defined, rename should be attempted. */
    @Test
    public void testRolloverRenamesWhenCompressionNoneAndParentSet() throws Exception {
        // Use a DummyAppender to provide a parent file name
        DummyFileAppender appender = new DummyFileAppender("parent.log");
        policy.setParent(appender);
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log"); // no compression suffix → NONE
        SimpleTimeBasedPolicy simplePolicy = new SimpleTimeBasedPolicy();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(simplePolicy);
        policy.start();

        // The real RenameUtil would try to rename actual files on the file system.
        // To avoid side effects we replace the internal RenameUtil with a stub that records the call.
        RenameUtil stubRenameUtil = new RenameUtil() {
            volatile String src, dst;

            @Override public void rename(String src, String target) {
                this.src = src;
                this.dst = target;
            }
        };
        setPrivateField(policy, "renameUtil", stubRenameUtil);

        // invoke rollover
        policy.rollover();

        // verify that rename was called with the expected arguments
        assertEquals("parent.log", ((RenameUtil) stubRenameUtil).src);
        assertEquals(simplePolicy.getElapsedPeriodsFileName(),
                ((RenameUtil) stubRenameUtil).dst);
    }

    /* --------------------------------------------------------------------- */
    /* Utility methods for reflective access                                   */
    /* --------------------------------------------------------------------- */

    /** Retrieve the private field {@code fileNamePatternWithoutCompSuffix} for assertions. */
    private static Object getPrivateField(Object target, String fieldName) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Set a private field via reflection (used to inject stubs). */
    private static void setPrivateField(Object target, String fieldName, Object value) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Invoke the protected {@code isUnboundedTotalSizeCap()} method via reflection. */
    private static boolean invokeIsUnboundedTotalSizeCap(TimeBasedRollingPolicy<?> policy) {
        try {
            java.lang.reflect.Method m = TimeBasedRollingPolicy.class
                    .getDeclaredMethod("isUnboundedTotalSizeCap");
            m.setAccessible(true);
            return (Boolean) m.invoke(policy);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Simple StatusManager implementation that records warning messages. */
    static class TestStatusManager implements StatusManager {

        private final java.util.List<String> warnings = new java.util.ArrayList<>();

        @Override public void add(ch.qos.logback.core.status.Status status) {
            if (status.getLevel() == ch.qos.logback.core.status.Status.WARN) {
                warnings.add(status.getMessage());
            }
        }

        boolean containsWarningContaining(String fragment) {
            return warnings.stream().anyMatch(w -> w.contains(fragment));
        }

        /* ----- Unused StatusManager methods (no‑op) ----------------------- */
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(ch.qos.logback.core.status.Status status, int i) {}
        @Override public int getCount() { return 0; }
        @Override public java.util.List<ch.qos.logback.core.status.Status> getCopyOfStatusList() { return null; }
        @Override public java.util.List<ch.qos.logback.core.status.Status> getStatusList() { return null; }
        @Override public void reset() {}
    }
}
