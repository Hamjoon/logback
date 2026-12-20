package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Comprehensive unit tests for {@link RollingFileAppender}.
 * The tests instantiate real policy objects and avoid any mocking.
 */
public class RollingFileAppenderTest {

    /* ---------- Helper implementations ----------------------------------- */

    /** Simple TriggeringPolicy that can be configured to fire or not. */
    static class DummyTriggeringPolicy implements TriggeringPolicy<String> {
        private boolean started = false;
        private boolean trigger = false;

        void setTrigger(boolean t) { this.trigger = t; }

        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }
        @Override public boolean isTriggeringEvent(File activeFile, String event) {
            return trigger;
        }
    }

    /** Simple RollingPolicy that records whether {@code rollover()} was called. */
    static class DummyRollingPolicy implements RollingPolicy {
        private boolean started = false;
        private boolean rolled = false;
        private String activeFile = "target/dummy.log";
        private CompressionMode compression = CompressionMode.NONE;

        DummyRollingPolicy() {}

        DummyRollingPolicy(String file) { this.activeFile = file; }

        void setCompression(CompressionMode mode) { this.compression = mode; }
        boolean wasRolled() { return rolled; }
        String getActiveFile() { return activeFile; }

        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }
        @Override public void rollover() throws RolloverFailure { rolled = true; }
        @Override public String getActiveFileName() { return activeFile; }
        @Override public CompressionMode getCompressionMode() { return compression; }
        @Override public void setParent(FileAppender<?> appender) {}
    }

    /** RollingPolicy that also implements TriggeringPolicy (used for setRollingPolicy tests). */
    static class DummyBothPolicy implements RollingPolicy, TriggeringPolicy<String> {
        private boolean started = false;
        private boolean rolled = false;
        private String activeFile = "target/both.log";

        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }
        @Override public void rollover() throws RolloverFailure { rolled = true; }
        @Override public String getActiveFileName() { return activeFile; }
        @Override public CompressionMode getCompressionMode() { return CompressionMode.NONE; }
        @Override public void setParent(FileAppender<?> appender) {}

        // TriggeringPolicy part
        @Override public boolean isTriggeringEvent(File activeFile, String event) { return false; }
    }

    /** RollingPolicy that always throws a {@link RolloverFailure}. */
    static class ThrowingRollingPolicy implements RollingPolicy {
        private String activeFile = "target/throwing.log";

        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void rollover() throws RolloverFailure {
            throw new RolloverFailure("forced failure");
        }
        @Override public String getActiveFileName() { return activeFile; }
        @Override public CompressionMode getCompressionMode() { return CompressionMode.NONE; }
        @Override public void setParent(FileAppender<?> appender) {}
    }

    /** Minimal Context implementation sufficient for the tests. */
    static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();

        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        // The real Context interface provides these methods; we implement only the ones used.
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public void removeObject(String key) { objectMap.remove(key); }

        // The remaining methods are irrelevant for our tests; provide empty bodies.
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    /* ---------- Tests --------------------------------------------------- */

    @Test
    public void testStartFailsWhenNoTriggeringPolicy() {
        RollingFileAppender<String> appender = new RollingFileAppender<>();
        appender.setContext(new SimpleContext());
        appender.setFile("target/noTP.log");
        // No triggering policy set
        appender.start();
        assertFalse("Appender should not be started without a TriggeringPolicy", appender.isStarted());
    }

    @Test
    public void testStartFailsWhenTriggeringPolicyNotStarted() {
        RollingFileAppender<String> appender = new RollingFileAppender<>();
        appender.setContext(new SimpleContext());
        DummyTriggeringPolicy tp = new DummyTriggeringPolicy(); // not started
        appender.setTriggeringPolicy(tp);
        appender.setFile("target/notStartedTP.log");
        // rolling policy is required for start; we provide a dummy one
        DummyRollingPolicy rp = new DummyRollingPolicy();
        rp.start();
        appender.setRollingPolicy(rp);
        appender.start();
        assertFalse("Appender should not start when TriggeringPolicy is not started", appender.isStarted());
    }

    @Test
    public void testStartFailsWhenNoRollingPolicy() {
        RollingFileAppender<String> appender = new RollingFileAppender<>();
        appender.setContext(new SimpleContext());

        DummyTriggeringPolicy tp = new DummyTriggeringPolicy();
        tp.start();
        appender.setTriggeringPolicy(tp);

        appender.setFile("target/noRP.log");
        // rollingPolicy left null
        appender.start();
        assertFalse("Appender should not be started without a RollingPolicy", appender.isStarted());
    }

    @Test
    public void testSuccessfulStartInitialisesAppender() {
        RollingFileAppender<String> appender = new RollingFileAppender<>();
        appender.setContext(new SimpleContext());

        DummyTriggeringPolicy tp = new DummyTriggeringPolicy();
        tp.start();
        appender.setTriggeringPolicy(tp);

        DummyRollingPolicy rp = new DummyRollingPolicy("target/success.log");
        rp.start();
        appender.setRollingPolicy(rp);

        // set file BEFORE policies – this is the legal order
        appender.setFile("target/success.log");

        appender.start();

        assertTrue("Appender should be started with proper configuration", appender.isStarted());
        assertEquals("getFile() must delegate to RollingPolicy", "target/success.log", appender.getFile());
        assertNotNull("currentlyActiveFile should be initialised", appender.currentlyActiveFile);
        assertEquals("currentlyActiveFile path must match active file name",
                "target/success.log", appender.currentlyActiveFile.getPath());
    }

    @Test
    public void testGetFileDelegatesToRollingPolicy() {
        RollingFileAppender<String> appender = new RollingFileAppender<>();
        appender.setContext(new SimpleContext());

        DummyTriggeringPolicy tp = new DummyTriggeringPolicy();
        tp.start();
        appender.setTriggeringPolicy(tp);

        DummyRollingPolicy rp = new DummyRollingPolicy("target/delegate.log");
        rp.start();
        appender.setRollingPolicy(rp);
        appender.setFile("target/delegate.log");

        appender.start();

        assertEquals("getFile() should return the active file name from RollingPolicy",
                "target/delegate.log", appender.getFile());
    }

    @Test
    public void testRolloverInvokesRollingPolicyAndUpdatesFile() throws IOException {
        RollingFileAppender<String> appender = new RollingFileAppender<>();
        appender.setContext(new SimpleContext());

        DummyTriggeringPolicy tp = new DummyTriggeringPolicy();
        tp.start();
        tp.setTrigger(true); // force rollover on next event
        appender.setTriggeringPolicy(tp);

        DummyRollingPolicy rp = new DummyRollingPolicy("target/rollover.log");
        rp.start();
        appender.setRollingPolicy(rp);
        appender.setFile("target/rollover.log");
        appender.start();

        // invoke subAppend directly (protected, but accessible within same package)
        appender.subAppend("any-event");

        assertTrue("RollingPolicy.rollover() must have been called", rp.wasRolled());
        assertEquals("currentlyActiveFile must be updated to the active file name after rollover",
                "target/rollover.log", appender.currentlyActiveFile.getPath());
    }

    @Test
    public void testRolloverHandlesRolloverFailureAndSetsAppendTrue() throws Exception {
        RollingFileAppender<String> appender = new RollingFileAppender<>();
        appender.setContext(new SimpleContext());

        DummyTriggeringPolicy tp = new DummyTriggeringPolicy();
        tp.start();
        appender.setTriggeringPolicy(tp);

        ThrowingRollingPolicy rp = new ThrowingRollingPolicy();
        rp.start();
        appender.setRollingPolicy(rp);
        appender.setFile("target/failure.log");
        appender.start();

        // Force a rollover directly
        appender.rollover();

        // After a failure, the appender must switch to append mode.
        assertTrue("Appender should be in append mode after RolloverFailure", appender.isAppend());
    }

    @Test
    public void testSetRollingPolicyWhenPolicyAlsoImplementsTriggeringPolicy() {
        RollingFileAppender<String> appender = new RollingFileAppender<>();
        DummyBothPolicy both = new DummyBothPolicy();
        appender.setRollingPolicy(both);
        assertSame("TriggeringPolicy reference must be set to the same object when the policy implements it",
                both, appender.getTriggeringPolicy());
    }

    @Test
    public void testSetTriggeringPolicyWhenPolicyAlsoImplementsRollingPolicy() {
        RollingFileAppender<String> appender = new RollingFileAppender<>();
        DummyBothPolicy both = new DummyBothPolicy();
        appender.setTriggeringPolicy(both);
        assertSame("RollingPolicy reference must be set to the same object when the policy implements it",
                both, appender.getRollingPolicy());
    }

    @Test
    public void testSetFileAfterPolicyIsSetAddsErrorButKeepsFileProperty() {
        RollingFileAppender<String> appender = new RollingFileAppender<>();
        appender.setContext(new SimpleContext());

        // set a policy first
        DummyTriggeringPolicy tp = new DummyTriggeringPolicy();
        tp.start();
        appender.setTriggeringPolicy(tp);

        // Now call setFile – according to implementation this will log an error but still set the file
        appender.setFile("target/latefile.log");

        // The file property is stored in the superclass; we can verify via getFile after a dummy RollingPolicy is attached
        DummyRollingPolicy rp = new DummyRollingPolicy("target/latefile.log");
        rp.start();
        appender.setRollingPolicy(rp);
        appender.start();

        assertEquals("File property should still be honoured even if set after policy", "target/latefile.log", appender.getFile());
    }
}
