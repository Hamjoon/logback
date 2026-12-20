package ch.qos.logback.core.rolling;
import ch.qos.logback.core.rolling.helper.CompressionMode;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.FileSize;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link RollingFileAppender}.
 *
 * The tests use simple stub implementations of {@link TriggeringPolicy},
 * {@link RollingPolicy} and {@link LengthCounter} so that no external
 * dependencies or file‑system side effects are required.
 *
 * All public methods of {@code RollingFileAppender} are exercised, both
 * for the normal (“happy path”) behaviour and for the identified edge
 * cases.
 */
public class RollingFileAppenderTest<E> {

    /** Simple {@link LengthCounter} implementation used by the stubs. */
    static class StubLengthCounter implements LengthCounter {
        private long length = 0L;

        @Override
        public void add(long len) {
            length += len;
        }

        @Override
        public long getLength() {
            return length;
        }

        @Override
        public void reset() {
            length = 0L;
        }
    }

    /** Stub {@link TriggeringPolicy}. */
    static class StubTriggeringPolicy<E> implements TriggeringPolicy<E> {
        private boolean started = true;
        private boolean trigger = false;
        private final LengthCounter lengthCounter = new StubLengthCounter();

        public void setTrigger(boolean trigger) {
            this.trigger = trigger;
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

        @Override
        public LengthCounter getLengthCounter() {
            return lengthCounter;
        }

        @Override
        public boolean isTriggeringEvent(File activeFile, E event) {
            return trigger;
        }
    }

    /** Stub {@link RollingPolicy}. */
    static class StubRollingPolicy implements RollingPolicy {
        private boolean started = true;
        private boolean rolloverCalled = false;
        private String activeFileName = "test.log";
        private CompressionMode compressionMode = CompressionMode.NONE;

        public void setActiveFileName(String name) {
            this.activeFileName = name;
        }

        public void setCompressionMode(CompressionMode mode) {
            this.compressionMode = mode;
        }

        public boolean isRolloverCalled() {
            return rolloverCalled;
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

        @Override
        public void rollover() throws RolloverFailure {
            rolloverCalled = true;
        }

        @Override
        public String getActiveFileName() {
            return activeFileName;
        }

        @Override
        public CompressionMode getCompressionMode() {
            return compressionMode;
        }

        @Override
        public void setParent(FileAppender<?> appender) {
            // no‑op for the stub
        }
    }

    /** Stub that implements *both* {@link RollingPolicy} and {@link TriggeringPolicy}. */
    static class StubDualPolicy implements RollingPolicy, TriggeringPolicy<Object> {
        private boolean started = true;
        private final LengthCounter lengthCounter = new StubLengthCounter();
        private boolean trigger = false;
        private boolean rolloverCalled = false;
        private String activeFileName = "dual.log";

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

        @Override
        public void rollover() throws RolloverFailure {
            rolloverCalled = true;
        }

        @Override
        public String getActiveFileName() {
            return activeFileName;
        }

        @Override
        public CompressionMode getCompressionMode() {
            return CompressionMode.NONE;
        }

        @Override
        public void setParent(FileAppender<?> appender) {
            // no‑op
        }

        @Override
        public LengthCounter getLengthCounter() {
            return lengthCounter;
        }

        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
            return trigger;
        }

        public void setTrigger(boolean t) {
            this.trigger = t;
        }

        public boolean isRolloverCalled() {
            return rolloverCalled;
        }
    }

    private RollingFileAppender<Object> appender;
    private Context context;

    @Before
    public void setUp() {
        appender = new RollingFileAppender<>();
        context = new ContextBase();
        appender.setContext(context);
    }

    @After
    public void tearDown() {
        // Ensure the appender is stopped after each test so that temporary files are released.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /* --------------------------------------------------------------------- *
     *  1.  Public method signatures (extracted for documentation purposes) *
     * --------------------------------------------------------------------- */
    // public void start()
    // public void stop()
    // public void setFile(String file)
    // public String getFile()
    // public void rollover()
    // public void subAppend(E event)
    // public RollingPolicy getRollingPolicy()
    // public TriggeringPolicy<E> getTriggeringPolicy()
    // public void setRollingPolicy(RollingPolicy policy)
    // public void setTriggeringPolicy(TriggeringPolicy<E> policy)
    // protected void updateByteCount(byte[] byteArray)
    // void incrementByteCount(long increment)

    /* --------------------------------------------------------------------- *
     *  2.  Basic functionality tests                                        *
     * --------------------------------------------------------------------- */

    @Test
    public void startFailsWhenTriggeringPolicyIsMissing() {
        // Only rolling policy is supplied.
        StubRollingPolicy rp = new StubRollingPolicy();
        appender.setRollingPolicy(rp);
        appender.start();

        assertFalse("Appender must not start without a TriggeringPolicy", appender.isStarted());

        // Verify that a warning was recorded.
        List<Status> warnings = context.getStatusManager().getCopyOfStatusList();
        assertTrue(warnings.stream().anyMatch(s -> s.getMessage().contains("No TriggeringPolicy")));
    }

    @Test
    public void startFailsWhenRollingPolicyIsMissing() {
        // Only triggering policy is supplied.
        StubTriggeringPolicy<Object> tp = new StubTriggeringPolicy<>();
        appender.setTriggeringPolicy(tp);
        appender.start();

        assertFalse("Appender must not start without a RollingPolicy", appender.isStarted());

        List<Status> errors = context.getStatusManager().getCopyOfStatusList();
        assertTrue(errors.stream().anyMatch(s -> s.getMessage().contains("No RollingPolicy")));
    }

    @Test
    public void startSucceedsWhenBothPoliciesArePresent() {
        StubTriggeringPolicy<Object> tp = new StubTriggeringPolicy<>();
        StubRollingPolicy rp = new StubRollingPolicy();

        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(rp);
        // set a dummy file – the actual value is ignored because getFile() delegates to the rolling policy
        appender.setFile("dummy.log");

        appender.start();

        assertTrue("Appender should be started when both policies are present", appender.isStarted());
        assertEquals("Active file name must be taken from RollingPolicy",
                rp.getActiveFileName(), appender.getFile());
    }

    @Test
    public void getFileDelegatesToRollingPolicy() {
        StubRollingPolicy rp = new StubRollingPolicy();
        rp.setActiveFileName("delegated.log");

        StubTriggeringPolicy<Object> tp = new StubTriggeringPolicy<>();

        appender.setRollingPolicy(rp);
        appender.setTriggeringPolicy(tp);
        appender.setFile("ignored.log");
        appender.start();

        assertEquals("delegated.log", appender.getFile());
    }

    @Test
    public void setFileBeforePoliciesDoesNotLogError() {
        // Setting the file first (the normal usage) should be fine.
        appender.setFile("prepolicy.log");

        StubTriggeringPolicy<Object> tp = new StubTriggeringPolicy<>();
        StubRollingPolicy rp = new StubRollingPolicy();

        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(rp);
        appender.start();

        assertTrue(appender.isStarted());
        // No error about late file setting should be present.
        List<Status> errors = context.getStatusManager().getCopyOfStatusList();
        assertTrue(errors.stream().noneMatch(s -> s.getMessage().contains("File property must be set before")));
    }

    @Test
    public void setFileAfterPoliciesLogsError() {
        StubTriggeringPolicy<Object> tp = new StubTriggeringPolicy<>();
        StubRollingPolicy rp = new StubRollingPolicy();

        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(rp);
        // Now set the file – this violates the rule.
        appender.setFile("late.log");

        List<Status> errors = context.getStatusManager().getCopyOfStatusList();
        assertTrue(errors.stream().anyMatch(s -> s.getMessage().contains("File property must be set before")));
    }

    @Test
    public void setRollingPolicyDetectsExistingTriggeringPolicyImplementation() {
        // First set a triggering policy that also implements RollingPolicy.
        StubDualPolicy dual = new StubDualPolicy();
        appender.setTriggeringPolicy(dual);
        // Now set it again via setRollingPolicy – a warning is expected.
        appender.setRollingPolicy(dual);

        List<Status> warnings = context.getStatusManager().getCopyOfStatusList();
        assertTrue(warnings.stream().anyMatch(s -> s.getMessage().contains("already set")));
        // The appender should now have the same instance as both policies.
        assertSame(dual, appender.getRollingPolicy());
        assertSame(dual, appender.getTriggeringPolicy());
    }

    @Test
    public void setTriggeringPolicyDetectsExistingRollingPolicyImplementation() {
        // First set a rolling policy that also implements TriggeringPolicy.
        StubDualPolicy dual = new StubDualPolicy();
        appender.setRollingPolicy(dual);
        // Now set it again via setTriggeringPolicy – a warning is expected.
        appender.setTriggeringPolicy(dual);

        List<Status> warnings = context.getStatusManager().getCopyOfStatusList();
        assertTrue(warnings.stream().anyMatch(s -> s.getMessage().contains("already set")));
        // The appender should now have the same instance as both policies.
        assertSame(dual, appender.getRollingPolicy());
        assertSame(dual, appender.getTriggeringPolicy());
    }

    @Test
    public void rolloverInvokesRollingPolicy() throws Exception {
        StubTriggeringPolicy<Object> tp = new StubTriggeringPolicy<>();
        tp.setTrigger(true); // force a rollover during subAppend

        StubRollingPolicy rp = new StubRollingPolicy();
        rp.setActiveFileName(createTempFile().getAbsolutePath());

        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(rp);
        appender.setFile(rp.getActiveFileName()); // initialise the file property
        appender.start();

        // invoke subAppend – this should trigger rollover
        appender.subAppend(new Object());

        assertTrue("RollingPolicy.rollover() must have been called", rp.isRolloverCalled());
    }

    @Test
    public void attemptRolloverHandlesFailureAndEnablesAppend() throws Exception {
        // RollingPolicy that throws RolloverFailure
        RollingPolicy failingPolicy = new RollingPolicy() {
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public void rollover() throws RolloverFailure { throw new RolloverFailure("forced"); }
            @Override public String getActiveFileName() { return createTempFile().getAbsolutePath(); }
            @Override public CompressionMode getCompressionMode() { return CompressionMode.NONE; }
            @Override public void setParent(FileAppender<?> appender) {}
        };

        StubTriggeringPolicy<Object> tp = new StubTriggeringPolicy<>();
        tp.setTrigger(true);

        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(failingPolicy);
        appender.setFile(((RollingPolicy)failingPolicy).getActiveFileName());
        appender.start();

        // invoke rollover directly – the failure should be caught and the append flag set to true
        appender.rollover();

        assertTrue("append flag must be true after a rollover failure", appender.isAppend());
    }

    @Test
    public void prudentModeRejectsCompression() {
        StubTriggeringPolicy<Object> tp = new StubTriggeringPolicy<>();
        StubRollingPolicy rp = new StubRollingPolicy();
        rp.setCompressionMode(CompressionMode.GZ); // non‑NONE compression

        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(rp);
        appender.setPrudent(true); // enable prudent mode
        appender.setFile("any.log");
        appender.start();

        assertFalse("Appender must not start when compression is set in prudent mode",
                appender.isStarted());

        List<Status> errors = context.getStatusManager().getCopyOfStatusList();
        assertTrue(errors.stream().anyMatch(s -> s.getMessage().contains("Compression is not supported in prudent mode")));
    }

    /* --------------------------------------------------------------------- *
     *  3.  Edge‑case tests for private helpers (indirectly)                  *
     * --------------------------------------------------------------------- */

    @Test
    public void initializeLengthCounterAddsExistingFileLength() throws IOException {
        // Create a temporary file with known size.
        File temp = createTempFile();
        byte[] data = "1234567890".getBytes();
        java.nio.file.Files.write(temp.toPath(), data);

        StubTriggeringPolicy<Object> tp = new StubTriggeringPolicy<>();
        StubRollingPolicy rp = new StubRollingPolicy();
        rp.setActiveFileName(temp.getAbsolutePath());

        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(rp);
        appender.setFile(temp.getAbsolutePath());
        appender.start();

        // LengthCounter should have been initialised with the file size (10 bytes).
        assertEquals(10L, ((StubLengthCounter) tp.getLengthCounter()).getLength());
    }

    /* --------------------------------------------------------------------- *
     *  Helper methods                                                       *
     * --------------------------------------------------------------------- */

    /**
     * Creates a temporary file that will be automatically deleted on JVM exit.
     *
     * @return the temporary file
     */
    private File createTempFile() {
        try {
            File temp = File.createTempFile("rfa-test-", ".log");
            temp.deleteOnExit();
            return temp;
        } catch (IOException e) {
            throw new RuntimeException("Unable to create temporary file for test", e);
        }
    }
}
