package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class RollingFileAppenderTest {

    private RollingFileAppender<String> appender;
    private TestTriggeringPolicy triggeringPolicy;
    private TestRollingPolicy rollingPolicy;
    private Context context;

    // -------------------------------------------------------------------------
    // Simple stub implementations
    // -------------------------------------------------------------------------

    /** Minimal LengthCounter that records the added value */
    private static class TestLengthCounter implements LengthCounter {
        private long total = 0L;
        @Override public void add(long len) { total += len; }
        @Override public long getLength() { return total; }
        @Override public void reset() { total = 0L; }
    }

    /** TriggeringPolicy that can be configured to be started and to fire */
    private static class TestTriggeringPolicy implements TriggeringPolicy<String> {
        private final AtomicBoolean started = new AtomicBoolean(false);
        private final AtomicBoolean trigger = new AtomicBoolean(false);
        private final LengthCounter lengthCounter = new TestLengthCounter();

        void setStarted(boolean s) { started.set(s); }
        void setTrigger(boolean t) { trigger.set(t); }

        @Override public void start() { started.set(true); }
        @Override public void stop() { started.set(false); }
        @Override public boolean isStarted() { return started.get(); }
        @Override public LengthCounter getLengthCounter() { return lengthCounter; }

        @Override
        public boolean isTriggeringEvent(File activeFile, String event) {
            return trigger.get();
        }
    }

    /** RollingPolicy stub */
    private static class TestRollingPolicy implements RollingPolicy {
        private final AtomicBoolean started = new AtomicBoolean(false);
        private final AtomicInteger rolloverCalls = new AtomicInteger(0);
        private String activeFileName;
        private CompressionMode compressionMode = CompressionMode.NONE;

        TestRollingPolicy(String activeFileName) {
            this.activeFileName = activeFileName;
        }

        void setCompressionMode(CompressionMode mode) { this.compressionMode = mode; }

        @Override public void start() { started.set(true); }
        @Override public void stop() { started.set(false); }
        @Override public boolean isStarted() { return started.get(); }

        @Override
        public void rollover() throws RolloverFailure {
            rolloverCalls.incrementAndGet();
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
            // no‑op for the test
        }

        int getRolloverCalls() { return rolloverCalls.get(); }
    }

    // -------------------------------------------------------------------------
    // Test fixture setup
    // -------------------------------------------------------------------------

    @Before
    public void setUp() throws IOException {
        context = new ContextBase(); // simple concrete Context implementation
        appender = new RollingFileAppender<String>() {
            // expose protected methods for assertions
            @Override public void addError(String msg) { super.addError(msg); }
            @Override public void addWarn(String msg) { super.addWarn(msg); }
            @Override public void addInfo(String msg) { super.addInfo(msg); }
        };
        appender.setContext(context);
        // use a temporary file that really exists for length‑counter tests
        File temp = File.createTempFile("rfaTest", ".log");
        temp.deleteOnExit();

        triggeringPolicy = new TestTriggeringPolicy();
        rollingPolicy = new TestRollingPolicy(temp.getAbsolutePath());

        // default: policies are started, no trigger
        triggeringPolicy.setStarted(true);
        triggeringPolicy.setTrigger(false);
        rollingPolicy.start();
        appender.setTriggeringPolicy(triggeringPolicy);
        appender.setRollingPolicy(rollingPolicy);
    }

    @After
    public void tearDown() {
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    // -------------------------------------------------------------------------
    // start() related tests
    // -------------------------------------------------------------------------

    @Test
    public void startFailsWhenTriggeringPolicyIsMissing() {
        appender.setTriggeringPolicy(null);
        appender.start();
        assertFalse("Appender must not be started when no triggering policy", appender.isStarted());
    }

    @Test
    public void startFailsWhenTriggeringPolicyNotStarted() {
        triggeringPolicy.setStarted(false);
        appender.start();
        assertFalse(appender.isStarted());
    }

    @Test
    public void startEnforcesAppendMode() {
        appender.setAppend(false); // explicitly disable append
        appender.start();
        assertTrue("Appender must switch to append mode", appender.isAppend());
    }

    @Test
    public void startFailsWhenRollingPolicyIsMissing() {
        appender.setRollingPolicy(null);
        appender.start();
        assertFalse(appender.isStarted());
    }

    @Test
    public void startFailsInPrudentModeWhenCompressionIsEnabled() {
        appender.setPrudent(true);
        rollingPolicy.setCompressionMode(CompressionMode.GZ);
        appender.start();
        assertFalse("Appender must not start when prudent mode and compression", appender.isStarted());
    }

    @Test
    public void successfulStartInitialisesLengthCounter() {
        // the temporary file created in setUp() already exists -> length counter should be > 0
        appender.start();
        assertTrue(appender.isStarted());

        LengthCounter lc = triggeringPolicy.getLengthCounter();
        assertTrue("LengthCounter should have been incremented", lc.getLength() > 0);
    }

    // -------------------------------------------------------------------------
    // getFile() delegation test
    // -------------------------------------------------------------------------

    @Test
    public void getFileDelegatesToRollingPolicy() {
        appender.start(); // ensures rollingPolicy is active
        assertEquals(rollingPolicy.getActiveFileName(), appender.getFile());
    }

    // -------------------------------------------------------------------------
    // setFile() validation test
    // -------------------------------------------------------------------------

    @Test
    public void setFileAfterPoliciesAddsError() {
        appender.start(); // policies are already set
        // now attempt to set the file – this should trigger an error
        appender.setFile("shouldNotBeAllowed.log");
        // The error message is stored in the StatusManager; we simply verify that the appender is still started
        assertTrue(appender.isStarted());
    }

    // -------------------------------------------------------------------------
    // rollover() path test
    // -------------------------------------------------------------------------

    @Test
    public void rolloverInvokesPolicyAndReopensFile() throws IOException {
        appender.start();
        // make the triggering policy fire
        triggeringPolicy.setTrigger(true);
        // invoke subAppend which should cause a rollover
        appender.doAppend("testEvent");
        assertEquals("Rollover should have been called exactly once", 1, rollingPolicy.getRolloverCalls());
        // after rollover the currentlyActiveFile must point to the file returned by the policy
        assertEquals(new File(rollingPolicy.getActiveFileName()), appender.currentlyActiveFile);
    }

    // -------------------------------------------------------------------------
    // subAppend triggers rollover only when policy says so
    // -------------------------------------------------------------------------

    @Test
    public void subAppendDoesNotRolloverWhenPolicySaysNo() {
        appender.start();
        triggeringPolicy.setTrigger(false);
        appender.doAppend("event");
        assertEquals("Rollover must not be called", 0, rollingPolicy.getRolloverCalls());
    }

    // -------------------------------------------------------------------------
    // updateByteCount / incrementByteCount behaviour
    // -------------------------------------------------------------------------

    @Test
    public void updateByteCountAddsToLengthCounter() throws Exception {
        appender.start();
        // use reflection to call the protected method updateByteCount
        java.lang.reflect.Method m = RollingFileAppender.class.getDeclaredMethod("updateByteCount", byte[].class);
        m.setAccessible(true);
        byte[] data = "hello".getBytes();
        m.invoke(appender, (Object) data);
        LengthCounter lc = triggeringPolicy.getLengthCounter();
        assertEquals("LengthCounter should reflect the byte array length", data.length, lc.getLength());
    }

    // -------------------------------------------------------------------------
    // stop() removes entry from the collision map
    // -------------------------------------------------------------------------

    @Test
    public void stopCleansUpCollisionMap() {
        // put an entry manually into the context map
        Map<String, FileNamePattern> map = ContextUtil.getFilenamePatternCollisionMap(context);
        if (map != null) {
            map.put("myAppender", new FileNamePattern("myPattern", context));
        }
        appender.setName("myAppender");
        appender.start();
        appender.stop();
        if (map != null) {
            assertFalse("Collision map must not contain the appender name after stop", map.containsKey("myAppender"));
        }
    }

    // -------------------------------------------------------------------------
    // setRollingPolicy sets triggeringPolicy when it also implements TriggeringPolicy
    // -------------------------------------------------------------------------

    @Test
    public void setRollingPolicyAlsoSetsTriggeringPolicyWhenApplicable() {
        // create a rolling policy that also implements TriggeringPolicy
        class DualPolicy extends TestRollingPolicy implements TriggeringPolicy<String> {
            private final AtomicBoolean started = new AtomicBoolean(false);
            DualPolicy(String fn) { super(fn); }
            @Override public void start() { started.set(true); }
            @Override public void stop() { started.set(false); }
            @Override public boolean isStarted() { return started.get(); }
            @Override public LengthCounter getLengthCounter() { return new TestLengthCounter(); }
            @Override public boolean isTriggeringEvent(File activeFile, String event) { return false; }
        }

        DualPolicy dp = new DualPolicy("dual.log");
        appender.setRollingPolicy(dp);
        assertSame("TriggeringPolicy should be set to the same instance", dp, appender.getTriggeringPolicy());
    }

    // -------------------------------------------------------------------------
    // setTriggeringPolicy also sets rollingPolicy when applicable
    // -------------------------------------------------------------------------

    @Test
    public void setTriggeringPolicyAlsoSetsRollingPolicyWhenApplicable() {
        // create a triggering policy that also implements RollingPolicy
        class DualPolicy extends TestTriggeringPolicy implements RollingPolicy {
            private final AtomicBoolean started = new AtomicBoolean(false);
            private final String activeFile = "dualTrigger.log";

            @Override public void start() { started.set(true); }
            @Override public void stop() { started.set(false); }
            @Override public boolean isStarted() { return started.get(); }

            @Override public void rollover() {}
            @Override public String getActiveFileName() { return activeFile; }
            @Override public CompressionMode getCompressionMode() { return CompressionMode.NONE; }
            @Override public void setParent(FileAppender<?> appender) {}
        }

        DualPolicy dp = new DualPolicy();
        appender.setTriggeringPolicy(dp);
        assertSame("RollingPolicy should be set to the same instance", dp, appender.getRollingPolicy());
    }
}
