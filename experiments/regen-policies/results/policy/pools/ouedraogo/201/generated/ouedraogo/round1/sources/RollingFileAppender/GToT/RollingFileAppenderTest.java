/*****************************************************************************************
 * RollingFileAppenderTest
 *
 * This JUnit‑4 test suite exercises the public API of
 * {@link ch.qos.logback.core.rolling.RollingFileAppender}.  The tests are divided
 * into three logical groups that correspond to the three “experts” described in the
 * prompt:
 *
 *   1.  Extraction of the public API and a minimal sanity test for each method.
 *   2.  Identification of edge‑cases and exceptional situations.
 *   3.  Comprehensive tests that cover those edge‑cases.
 *
 * All tests avoid external mocking frameworks – concrete stub implementations of the
 * required Logback interfaces are provided as inner classes.  The stubs are deliberately
 * simple so that the behaviour of {@code RollingFileAppender} can be observed in
 * isolation.
 *
 * The test file is self‑contained and can be compiled and run with the Logback 1.x
 * core library on the class‑path.
 *****************************************************************************************/

package ch.qos.logback.core.rolling;
import ch.qos.logback.core.ContextBase;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

/**
 * Test suite for {@link RollingFileAppender}.
 *
 * The generic type parameter is fixed to {@code String} for simplicity.
 */
public class RollingFileAppenderTest {

    /** Temporary file used as the active log file. */
    private File tempLogFile;

    /** The appender under test – a thin subclass that exposes protected members. */
    private TestRollingFileAppender appender;

    /** Simple in‑memory context that records status messages. */
    private SimpleContext context;

    @Before
    public void setUp() throws IOException {
        // create a temporary file that will be used as the log destination.
        tempLogFile = File.createTempFile("rfa-test", ".log");
        tempLogFile.deleteOnExit();

        // initialise a simple context that stores status messages.
        context = new SimpleContext();

        // initialise the appender – the subclass adds getters for private fields.
        appender = new TestRollingFileAppender();
        appender.setContext(context);
        appender.setName("TEST_RFA");
        // the file property must be set *before* policies (see setFile implementation).
        appender.setFile(tempLogFile.getAbsolutePath());
    }

    @After
    public void tearDown() {
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        if (tempLogFile != null && tempLogFile.exists()) {
            tempLogFile.delete();
        }
    }

    /* -------------------------------------------------------------------------
     *  1.  Basic sanity tests – one per public method
     * -------------------------------------------------------------------------
     */

    /** Test that {@code getRollingPolicy()} returns the policy that was set. */
    @Test
    public void testGetAndSetRollingPolicy() {
        SimpleRollingPolicy rp = new SimpleRollingPolicy(tempLogFile.getAbsolutePath());
        appender.setRollingPolicy(rp);
        assertSame(rp, appender.getRollingPolicy());
    }

    /** Test that {@code getTriggeringPolicy()} returns the policy that was set. */
    @Test
    public void testGetAndSetTriggeringPolicy() {
        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy();
        appender.setTriggeringPolicy(tp);
        assertSame(tp, appender.getTriggeringPolicy());
    }

    /** Test that {@code setFile()} works when called before any policy is set. */
    @Test
    public void testSetFileBeforePolicies() {
        String newPath = tempLogFile.getAbsolutePath() + ".new";
        appender.setFile(newPath);
        // The underlying FileAppender stores the raw file property; we can retrieve
        // it via the protected method rawFileProperty().
        assertEquals(newPath, appender.rawFileProperty());
    }

    /** Test that {@code getFile()} delegates to the rolling policy. */
    @Test
    public void testGetFileDelegatesToRollingPolicy() {
        SimpleRollingPolicy rp = new SimpleRollingPolicy("active.log");
        appender.setRollingPolicy(rp);
        assertEquals("active.log", appender.getFile());
    }

    /** Test that {@code start()} succeeds when both policies are present and valid. */
    @Test
    public void testStartWithValidPolicies() {
        SimpleRollingPolicy rp = new SimpleRollingPolicy(tempLogFile.getAbsolutePath());
        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy();
        appender.setRollingPolicy(rp);
        appender.setTriggeringPolicy(tp);
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        // currentlyActiveFile should point to the file returned by the rolling policy.
        assertEquals(tempLogFile.getAbsolutePath(), appender.getCurrentlyActiveFile().getAbsolutePath());
    }

    /** Test that {@code stop()} shuts down the policies and removes the collision map entry. */
    @Test
    public void testStopCleansUp() {
        SimpleRollingPolicy rp = new SimpleRollingPolicy(tempLogFile.getAbsolutePath());
        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy();
        appender.setRollingPolicy(rp);
        appender.setTriggeringPolicy(tp);
        appender.start();

        // ensure the entry is present in the collision map
        assertTrue(ContextUtil.getFilenamePatternCollisionMap(context).containsKey("TEST_RFA"));

        appender.stop();

        // Policies should be stopped.
        assertFalse(rp.isStarted());
        assertFalse(tp.isStarted());

        // The entry must have been removed.
        assertFalse(ContextUtil.getFilenamePatternCollisionMap(context).containsKey("TEST_RFA"));
    }

    /** Test that {@code rollover()} closes the current stream, invokes the policy,
     *  and re‑opens the file. */
    @Test
    public void testRolloverInvokesPolicy() {
        SimpleRollingPolicy rp = new SimpleRollingPolicy(tempLogFile.getAbsolutePath());
        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy();
        appender.setRollingPolicy(rp);
        appender.setTriggeringPolicy(tp);
        appender.start();

        // invoke rollover directly
        appender.rollover();

        // the policy's rollover flag should be true
        assertTrue(rp.isRolloverCalled());
    }

    /** Test that {@code updateByteCount()} forwards to the length counter when the
     *  array is non‑null. */
    @Test
    public void testUpdateByteCountNonNull() {
        SimpleLengthCounter counter = new SimpleLengthCounter();
        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy(counter);
        appender.setTriggeringPolicy(tp);

        byte[] data = "hello".getBytes();
        appender.updateByteCount(data);
        assertEquals(data.length, counter.getLength());
    }

    /** Test that {@code updateByteCount()} ignores a null array. */
    @Test
    public void testUpdateByteCountNull() {
        SimpleLengthCounter counter = new SimpleLengthCounter();
        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy(counter);
        appender.setTriggeringPolicy(tp);

        appender.updateByteCount(null);
        assertEquals(0L, counter.getLength());
    }

    /** Test that {@code incrementByteCount()} adds only positive increments. */
    @Test
    public void testIncrementByteCount() {
        SimpleLengthCounter counter = new SimpleLengthCounter();
        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy(counter);
        appender.setTriggeringPolicy(tp);

        appender.incrementByteCount(10L);
        assertEquals(10L, counter.getLength());

        // negative increments are ignored
        appender.incrementByteCount(-5L);
        assertEquals(10L, counter.getLength());
    }

    /* -------------------------------------------------------------------------
     *  2.  Edge‑case / exception scenarios
     * -------------------------------------------------------------------------
     */

    /** Starting without a triggering policy must not start the appender. */
    @Test
    public void testStartWithoutTriggeringPolicy() {
        SimpleRollingPolicy rp = new SimpleRollingPolicy(tempLogFile.getAbsolutePath());
        appender.setRollingPolicy(rp);
        // no triggering policy set
        appender.start();

        assertFalse(appender.isStarted());
        assertTrue(containsStatusMessage("No TriggeringPolicy was set"));
    }

    /** Starting without a rolling policy must not start the appender. */
    @Test
    public void testStartWithoutRollingPolicy() {
        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy();
        appender.setTriggeringPolicy(tp);
        // no rolling policy set
        appender.start();

        assertFalse(appender.isStarted());
        assertTrue(containsStatusMessage("No RollingPolicy was set"));
    }

    /** Setting the file after a policy has been attached should emit an error. */
    @Test
    public void testSetFileAfterPolicies() {
        SimpleRollingPolicy rp = new SimpleRollingPolicy(tempLogFile.getAbsolutePath());
        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy();
        appender.setRollingPolicy(rp);
        appender.setTriggeringPolicy(tp);

        // now attempt to change the file – this should generate an error.
        appender.setFile("another.log");
        assertTrue(containsStatusMessage("File property must be set before any triggeringPolicy"));
    }

    /** In prudent mode, a non‑NONE compression mode must abort start. */
    @Test
    public void testPrudentModeWithCompression() {
        // configure prudent mode
        appender.setPrudent(true);
        // rolling policy that reports a non‑NONE compression mode
        SimpleRollingPolicy rp = new SimpleRollingPolicy(tempLogFile.getAbsolutePath()) {
            @Override
            public CompressionMode getCompressionMode() {
                return CompressionMode.GZ;
            }
        };
        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy();
        appender.setRollingPolicy(rp);
        appender.setTriggeringPolicy(tp);
        appender.start();

        assertFalse(appender.isStarted());
        assertTrue(containsStatusMessage("Compression is not supported in prudent mode"));
    }

    /** When the triggering policy signals a rollover, the appender must invoke
     *  {@code rollover()}. */
    @Test
    public void testSubAppendTriggersRollover() {
        SimpleRollingPolicy rp = new SimpleRollingPolicy(tempLogFile.getAbsolutePath());
        // triggering policy will return true on first invocation
        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy() {
            private boolean first = true;
            @Override
            public boolean isTriggeringEvent(File activeFile, String event) {
                if (first) {
                    first = false;
                    return true;
                }
                return false;
            }
        };
        appender.setRollingPolicy(rp);
        appender.setTriggeringPolicy(tp);
        appender.start();

        // first event should cause a rollover
        appender.doAppend("first event");
        assertTrue(rp.isRolloverCalled());

        // reset flag and send a second event – no further rollover expected
        rp.resetRolloverFlag();
        appender.doAppend("second event");
        assertFalse(rp.isRolloverCalled());
    }

    /** When {@code RollingPolicy.rollover()} throws {@code RolloverFailure},
     *  the appender must log a warning and preserve append mode. */
    @Test
    public void testRolloverFailureHandledGracefully() {
        SimpleRollingPolicy rp = new SimpleRollingPolicy(tempLogFile.getAbsolutePath()) {
            @Override
            public void rollover() throws RolloverFailure {
                throw new RolloverFailure("simulated failure");
            }
        };
        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy() {
            @Override
            public boolean isTriggeringEvent(File activeFile, String event) {
                return true; // force a rollover
            }
        };
        appender.setRollingPolicy(rp);
        appender.setTriggeringPolicy(tp);
        appender.start();

        // invoke an event that triggers rollover
        appender.doAppend("event");

        // appender must still be started and append flag must be true
        assertTrue(appender.isStarted());
        assertTrue(appender.isAppend());

        // a warning should have been recorded
        assertTrue(containsStatusMessage("RolloverFailure occurred"));
    }

    /* -------------------------------------------------------------------------
     *  Helper methods and stub implementations
     * -------------------------------------------------------------------------
     */

    /** Returns true if the context's {@link StatusManager} contains a message that
     *  includes the supplied substring. */
    private boolean containsStatusMessage(String fragment) {
        StatusManager sm = context.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();
        for (Status s : statusList) {
            if (s.getMessage() != null && s.getMessage().contains(fragment)) {
                return true;
            }
        }
        return false;
    }

    /** Simple subclass exposing protected fields for assertions. */
    private static class TestRollingFileAppender extends RollingFileAppender<String> {
        /** Expose the private {@code currentlyActiveFile} for verification. */
        File getCurrentlyActiveFile() {
            return super.currentlyActiveFile;
        }

        /** Expose {@code streamWriteLock} for possible future tests (not used now). */
        java.util.concurrent.locks.Lock getWriteLock() {
            return super.streamWriteLock;
        }
    }

    /** Minimal {@link Context} implementation that stores status messages. */
    private static class SimpleContext extends ContextBase {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }
    }

    /** Very small {@link StatusManager} that keeps messages in a list. */
    private static class SimpleStatusManager implements StatusManager {
        private final java.util.ArrayList<Status> list = new java.util.ArrayList<>();

        @Override
        public void add(Status status) {
            list.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return java.util.Collections.unmodifiableList(list);
        }

        // The remaining methods are not needed for the tests.
        @Override public void addInfo(String msg) { add(new SimpleStatus(CoreConstants.INFO, msg, null)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(CoreConstants.INFO, msg, ex)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(CoreConstants.WARN, msg, null)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(CoreConstants.WARN, msg, ex)); }
        @Override public void addError(String msg) { add(new SimpleStatus(CoreConstants.ERROR, msg, null)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(CoreConstants.ERROR, msg, ex)); }
        @Override public void add(Status status) { list.add(status); }
        @Override public int getLevel() { return CoreConstants.DEBUG_INT; }
        @Override public void setLevel(int level) {}
        @Override public void addInfo(Object obj) {}
        @Override public void addWarn(Object obj) {}
        @Override public void addError(Object obj) {}
        @Override public void addInfo(String msg, Object... args) {}
        @Override public void addWarn(String msg, Object... args) {}
        @Override public void addError(String msg, Object... args) {}
        @Override public void addInfo(String msg, Throwable ex, Object... args) {}
        @Override public void addWarn(String msg, Throwable ex, Object... args) {}
        @Override public void addError(String msg, Throwable ex, Object... args) {}
    }

    /** Simple {@link Status} implementation used by {@link SimpleStatusManager}. */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final Throwable throwable;

        SimpleStatus(int level, String message, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
        }

        @Override public int getLevel() { return level; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public String toString() { return "[" + level + "] " + message; }
    }

    /** Stub implementation of {@link LengthCounter}. */
    private static class SimpleLengthCounter implements LengthCounter {
        private long length = 0L;
        @Override public void add(long len) { length += len; }
        @Override public long getLength() { return length; }
        @Override public void reset() { length = 0L; }
    }

    /** Stub implementation of {@link TriggeringPolicy}. */
    private static class SimpleTriggeringPolicy implements TriggeringPolicy<String> {
        private final SimpleLengthCounter counter;
        private boolean started = false;

        SimpleTriggeringPolicy() {
            this(new SimpleLengthCounter());
        }

        SimpleTriggeringPolicy(SimpleLengthCounter counter) {
            this.counter = counter;
        }

        @Override public boolean isTriggeringEvent(File activeFile, String event) {
            // default implementation never triggers a rollover.
            return false;
        }

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        @Override public LengthCounter getLengthCounter() {
            return counter;
        }
    }

    /** Stub implementation of {@link RollingPolicy}. */
    private static class SimpleRollingPolicy implements RollingPolicy {
        private final String activeFileName;
        private boolean started = false;
        private boolean rolloverCalled = false;
        private CompressionMode compressionMode = CompressionMode.NONE;

        SimpleRollingPolicy(String activeFileName) {
            this.activeFileName = activeFileName;
        }

        @Override public void rollover() throws RolloverFailure {
            rolloverCalled = true;
        }

        @Override public String getActiveFileName() {
            return activeFileName;
        }

        @Override public CompressionMode getCompressionMode() {
            return compressionMode;
        }

        @Override public void setParent(FileAppender<?> appender) {
            // no action needed for the test
        }

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        /** Helper for tests – resets the flag that records whether rollover() was called. */
        void resetRolloverFlag() {
            rolloverCalled = false;
        }

        /** Helper for tests – indicates whether rollover() was invoked. */
        boolean isRolloverCalled() {
            return rolloverCalled;
        }
    }
}
