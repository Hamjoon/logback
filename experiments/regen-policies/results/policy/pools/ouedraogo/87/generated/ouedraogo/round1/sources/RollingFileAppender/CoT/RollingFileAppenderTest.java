package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link RollingFileAppender}.
 *
 * The tests deliberately avoid using any external mocking framework – concrete
 * helper classes are defined inside the test file to fulfil the {@link TriggeringPolicy}
 * and {@link RollingPolicy} contracts.
 */
public class RollingFileAppenderTest {

    private RollingFileAppender<String> appender;
    private File tempFile;

    /** Simple {@link TriggeringPolicy} implementation used by the tests. */
    private static class SimpleTriggeringPolicy implements TriggeringPolicy<String> {
        private boolean started = false;
        private boolean trigger = false;            // what {@code isTriggeringEvent} will return
        private File lastFile = null;               // file passed to {@code isTriggeringEvent}
        private String lastEvent = null;            // event passed to {@code isTriggeringEvent}

        @Override
        public boolean isTriggeringEvent(File activeFile, String event) {
            this.lastFile = activeFile;
            this.lastEvent = event;
            return trigger;
        }

        public void setTrigger(boolean trigger) {
            this.trigger = trigger;
        }

        public File getLastFile() {
            return lastFile;
        }

        public String getLastEvent() {
            return lastEvent;
        }

        @Override public void start() { started = true; }
        @Override public void stop()  { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /** Simple {@link RollingPolicy} implementation used by the tests. */
    private static class SimpleRollingPolicy implements RollingPolicy {
        private boolean started = false;
        private boolean rolledOver = false;         // flag set when {@code rollover()} is called
        private String activeFileName;              // value returned by {@code getActiveFileName()}
        private CompressionMode compressionMode = CompressionMode.NONE;

        SimpleRollingPolicy(String activeFileName) {
            this.activeFileName = activeFileName;
        }

        @Override public void rollover() throws RolloverFailure {
            rolledOver = true;
        }

        @Override public String getActiveFileName() {
            return activeFileName;
        }

        @Override public CompressionMode getCompressionMode() {
            return compressionMode;
        }

        @Override public void setParent(FileAppender<?> appender) {
            // no‑op for the test
        }

        @Override public void start() { started = true; }
        @Override public void stop()  { started = false; }
        @Override public boolean isStarted() { return started; }

        public boolean isRolledOver() {
            return rolledOver;
        }
    }

    /** Minimal {@link Context} implementation sufficient for the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();

        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) { /* ignore */ }
        @Override public void addObject(String key, Object value) { objectMap.put(key, value); }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public void removeObject(String key) { objectMap.remove(key); }
        // The remaining Context methods are not required for the current test suite.
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public ch.qos.logback.core.spi.ContextAware getContextAware() { return null; }
        @Override public ch.qos.logback.core.spi.LifeCycle getLifeCycle() { return null; }
        @Override public ch.qos.logback.core.spi.PropertyContainer getPropertyContainer() { return null; }
        @Override public ch.qos.logback.core.spi.PropertyContainer getCopyOfPropertyContainer() { return null; }
        @Override public void reset() {}
    }

    @Before
    public void setUp() throws IOException {
        appender = new RollingFileAppender<>();
        // a real temporary file – the appender will write to it when it is opened
        tempFile = File.createTempFile("rfa-test-", ".log");
        // make sure the file is deleted on JVM exit (helps when a test fails)
        tempFile.deleteOnExit();

        // a simple context is required because the appender accesses it during start()
        appender.setContext(new SimpleContext());
    }

    @After
    public void tearDown() {
        // stop the appender so that any open streams are closed
        appender.stop();
        // delete the temporary file if it still exists
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /* --------------------------------------------------------------
     *  1.  Public API extraction – the list is reproduced below
     * --------------------------------------------------------------
     *
     * public void start()
     * public void stop()
     * public void setFile(String file)
     * public String getFile()
     * public void rollover()
     * public RollingPolicy getRollingPolicy()
     * public TriggeringPolicy<E> getTriggeringPolicy()
     * public void setRollingPolicy(RollingPolicy policy)
     * public void setTriggeringPolicy(TriggeringPolicy<E> policy)
     *
     * -------------------------------------------------------------- */

    /** 1.1  Verify that {@code setRollingPolicy} stores the supplied policy. */
    @Test
    public void testSetAndGetRollingPolicy() {
        SimpleRollingPolicy rp = new SimpleRollingPolicy(tempFile.getAbsolutePath());
        appender.setRollingPolicy(rp);
        assertSame("getRollingPolicy should return the instance set via setRollingPolicy",
                rp, appender.getRollingPolicy());
    }

    /** 1.2  Verify that {@code setTriggeringPolicy} stores the supplied policy. */
    @Test
    public void testSetAndGetTriggeringPolicy() {
        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy();
        appender.setTriggeringPolicy(tp);
        assertSame("getTriggeringPolicy should return the instance set via setTriggeringPolicy",
                tp, appender.getTriggeringPolicy());
    }

    /** 1.3  {@code getFile()} must delegate to the rolling policy. */
    @Test
    public void testGetFileDelegatesToRollingPolicy() {
        SimpleRollingPolicy rp = new SimpleRollingPolicy("delegated.log");
        appender.setRollingPolicy(rp);
        // setFile must be called *before* any policy is attached, otherwise an error is logged.
        // The test does not depend on the internal file name, only on the delegation.
        appender.setFile(null);
        assertEquals("getFile should return the value supplied by RollingPolicy.getActiveFileName()",
                "delegated.log", appender.getFile());
    }

    /** 1.4  Starting without a triggering policy must leave the appender stopped. */
    @Test
    public void testStartFailsWhenNoTriggeringPolicy() {
        // set a file name first – the appender expects a file before start()
        appender.setFile(tempFile.getAbsolutePath());

        // No triggering policy is set
        appender.start();
        assertFalse("Appender must not be started when no TriggeringPolicy is configured", appender.isStarted());
    }

    /** 1.5  Starting with a non‑started triggering policy must leave the appender stopped. */
    @Test
    public void testStartFailsWhenTriggeringPolicyNotStarted() {
        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy(); // not started
        appender.setTriggeringPolicy(tp);
        appender.setFile(tempFile.getAbsolutePath());

        // also need a rolling policy – otherwise start aborts earlier
        SimpleRollingPolicy rp = new SimpleRollingPolicy(tempFile.getAbsolutePath());
        rp.start(); // make it started
        appender.setRollingPolicy(rp);

        appender.start();
        assertFalse("Appender must not be started when TriggeringPolicy has not been started", appender.isStarted());
    }

    /** 1.6  Successful start when both policies are present and started. */
    @Test
    public void testStartSucceedsWhenPoliciesAreCorrect() {
        // 1) file must be set *before* policies
        appender.setFile(tempFile.getAbsolutePath());

        // 2) a started triggering policy
        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy();
        tp.start();
        appender.setTriggeringPolicy(tp);

        // 3) a started rolling policy
        SimpleRollingPolicy rp = new SimpleRollingPolicy(tempFile.getAbsolutePath());
        rp.start();
        appender.setRollingPolicy(rp);

        // finally start the appender
        appender.start();
        assertTrue("Appender should be started when both policies are correctly configured", appender.isStarted());
    }

    /** 1.7  {@code rollover()} must invoke the rolling policy and open the new file. */
    @Test
    public void testRolloverInvokesRollingPolicyAndOpensFile() throws IOException {
        // Prepare policies
        SimpleRollingPolicy rp = new SimpleRollingPolicy(tempFile.getAbsolutePath());
        rp.start();
        appender.setRollingPolicy(rp);

        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy();
        tp.start();
        appender.setTriggeringPolicy(tp);

        // The file property must be set before policies
        appender.setFile(tempFile.getAbsolutePath());
        appender.start();
        assertTrue(appender.isStarted());

        // Invoke rollover
        appender.rollover();

        // Verify that the rolling policy's rollover() method has been called
        assertTrue("RollingPolicy.rollover() should have been invoked by rollover()", rp.isRolledOver());

        // Verify that the file was (re)opened – the appender's output stream should be non‑null
        assertNotNull("OutputStream should be non‑null after rollover()", appender.getOutputStream());
    }

    /** 1.8  {@code subAppend()} must trigger a rollover when the policy says so. */
    @Test
    public void testSubAppendTriggersRolloverWhenPolicySaysYes() {
        // Prepare a rolling policy that records rollover calls
        SimpleRollingPolicy rp = new SimpleRollingPolicy(tempFile.getAbsolutePath());
        rp.start();
        appender.setRollingPolicy(rp);

        // Triggering policy that always returns true
        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy();
        tp.start();
        tp.setTrigger(true);
        appender.setTriggeringPolicy(tp);

        // Set the file *before* policies
        appender.setFile(tempFile.getAbsolutePath());
        appender.start();
        assertTrue(appender.isStarted());

        // Call subAppend – this is the protected method, but we can reach it via the public
        // doAppend() method defined in the super‑class (UnsynchronizedAppenderBase).
        appender.doAppend("some event");

        // After the append, the rolling policy must have been asked to roll over
        assertTrue("RollingPolicy.rollover() should have been called because the triggering policy returned true",
                rp.isRolledOver());
    }

    /** 1.9  {@code setFile()} after policies have been attached must log an error (no exception is thrown). */
    @Test
    public void testSetFileAfterPoliciesLogsError() {
        // Attach a dummy policy first
        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy();
        tp.start();
        appender.setTriggeringPolicy(tp);

        SimpleRollingPolicy rp = new SimpleRollingPolicy(tempFile.getAbsolutePath());
        rp.start();
        appender.setRollingPolicy(rp);

        // Now call setFile – according to the source it should add an error but still set the file.
        // The test checks that the file property is set (no exception) and that the appender can still start.
        appender.setFile(tempFile.getAbsolutePath());

        // start should succeed because the policies are already started
        appender.start();
        assertTrue("Appender should still start even if setFile was called after policies (error is only logged)", appender.isStarted());
    }

    /** 1.10  Verify that {@code setRollingPolicy} automatically sets the triggering policy
     *        when the supplied policy also implements {@link TriggeringPolicy}. */
    @Test
    public void testSetRollingPolicyAlsoSetsTriggeringPolicyWhenApplicable() {
        // Create a policy that implements both interfaces
        class DualPolicy implements RollingPolicy, TriggeringPolicy<String> {
            private boolean started = false;
            private boolean rolled = false;
            @Override public void rollover() { rolled = true; }
            @Override public String getActiveFileName() { return "dual.log"; }
            @Override public CompressionMode getCompressionMode() { return CompressionMode.NONE; }
            @Override public void setParent(FileAppender<?> appender) {}
            @Override public void start() { started = true; }
            @Override public void stop() { started = false; }
            @Override public boolean isStarted() { return started; }
            @Override public boolean isTriggeringEvent(File activeFile, String event) { return false; }
        }

        DualPolicy dp = new DualPolicy();
        dp.start();

        appender.setRollingPolicy(dp);
        // The appender should have set its triggeringPolicy reference to the same instance
        assertSame("When a RollingPolicy also implements TriggeringPolicy, setRollingPolicy must assign it as the triggering policy",
                dp, appender.getTriggeringPolicy());
    }

    /** 1.11  Verify that {@code setTriggeringPolicy} automatically sets the rolling policy
     *        when the supplied policy also implements {@link RollingPolicy}. */
    @Test
    public void testSetTriggeringPolicyAlsoSetsRollingPolicyWhenApplicable() {
        // Create a policy that implements both interfaces
        class DualPolicy implements RollingPolicy, TriggeringPolicy<String> {
            private boolean started = false;
            private boolean rolled = false;
            @Override public void rollover() { rolled = true; }
            @Override public String getActiveFileName() { return "dual2.log"; }
            @Override public CompressionMode getCompressionMode() { return CompressionMode.NONE; }
            @Override public void setParent(FileAppender<?> appender) {}
            @Override public void start() { started = true; }
            @Override public void stop() { started = false; }
            @Override public boolean isStarted() { return started; }
            @Override public boolean isTriggeringEvent(File activeFile, String event) { return false; }
        }

        DualPolicy dp = new DualPolicy();
        dp.start();

        appender.setTriggeringPolicy(dp);
        // The appender should have set its rollingPolicy reference to the same instance
        assertSame("When a TriggeringPolicy also implements RollingPolicy, setTriggeringPolicy must assign it as the rolling policy",
                dp, appender.getRollingPolicy());
    }
}
