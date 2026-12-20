package ch.qos.logback.core.rolling;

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
import java.util.*;

import static org.junit.Assert.*;

public class RollingFileAppenderTest {

    private RollingFileAppender<Object> appender;
    private DummyTriggeringPolicy triggeringPolicy;
    private DummyRollingPolicy rollingPolicy;
    private TestContext testContext;
    private TestStatusManager statusManager;
    private File tempFile;

    // -------------------------------------------------------------------------
    // Helper classes
    // -------------------------------------------------------------------------

    /** Minimal Context implementation that stores objects in a map and a
     *  StatusManager that records all status messages. */
    static class TestContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final TestStatusManager statusManager = new TestStatusManager();

        @Override public String getName() { return "testContext"; }
        @Override public void setName(String name) {}
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void addStatus(Status status) { statusManager.add(status); }
        @Override public void addInfo(String msg) { statusManager.add(new SimpleStatus(Status.INFO, msg, null)); }
        @Override public void addInfo(String msg, Throwable ex) { statusManager.add(new SimpleStatus(Status.INFO, msg, ex)); }
        @Override public void addWarn(String msg) { statusManager.add(new SimpleStatus(Status.WARN, msg, null)); }
        @Override public void addWarn(String msg, Throwable ex) { statusManager.add(new SimpleStatus(Status.WARN, msg, ex)); }
        @Override public void addError(String msg) { statusManager.add(new SimpleStatus(Status.ERROR, msg, null)); }
        @Override public void addError(String msg, Throwable ex) { statusManager.add(new SimpleStatus(Status.ERROR, msg, ex)); }
        @Override public StatusManager getStatusManager() { return statusManager; }

        // The remaining Context methods are not needed for these tests.
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void reset() {}
        @Override public void register(Object obj) {}
        @Override public void deregister(Object obj) {}
        @Override public void addListener(Object listener) {}
        @Override public void removeListener(Object listener) {}
        @Override public List<Object> getCopyOfListenerList() { return Collections.emptyList(); }
        @Override public void addBean(Object bean) {}
        @Override public void removeBean(Object bean) {}
        @Override public List<Object> getCopyOfBeanList() { return Collections.emptyList(); }
        @Override public void addObject(String key, Object value) { putObject(key, value); }
        @Override public void putObjectIfAbsent(String key, Object value) {
            objectMap.putIfAbsent(key, value);
        }
    }

    /** Very small Status implementation used by TestContext. */
    static class SimpleStatus implements Status {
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
        @Override public void add(Status status) {}
        @Override public void addAll(List<Status> statusList) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void setOrigin(Object origin) {}
        @Override public Object getOrigin() { return null; }
    }

    /** Simple StatusManager that records all added Status objects. */
    static class TestStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public int getCount() { return statusList.size(); }
        @Override public void addInfo(String msg) { add(new SimpleStatus(Status.INFO, msg, null)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(Status.INFO, msg, ex)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(Status.WARN, msg, null)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(Status.WARN, msg, ex)); }
        @Override public void addError(String msg) { add(new SimpleStatus(Status.ERROR, msg, null)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(Status.ERROR, msg, ex)); }
        @Override public void add(Status status, int level) { add(status); }
        @Override public void add(Status status, int level, Throwable t) { add(status); }
        @Override public void addInfo(String msg, Throwable t) { add(new SimpleStatus(Status.INFO, msg, t)); }
        @Override public void addWarn(String msg, Throwable t) { add(new SimpleStatus(Status.WARN, msg, t)); }
        @Override public void addError(String msg, Throwable t) { add(new SimpleStatus(Status.ERROR, msg, t)); }
        @Override public void addInfo(String msg, Throwable t, int level) { add(new SimpleStatus(Status.INFO, msg, t)); }
        @Override public void addWarn(String msg, Throwable t, int level) { add(new SimpleStatus(Status.WARN, msg, t)); }
        @Override public void addError(String msg, Throwable t, int level) { add(new SimpleStatus(Status.ERROR, msg, t)); }
    }

    /** Dummy TriggeringPolicy that can be configured to return true/false. */
    static class DummyTriggeringPolicy implements TriggeringPolicy<Object> {
        private boolean started = false;
        private boolean trigger = false;
        private int triggerCalls = 0;

        void setTrigger(boolean trigger) { this.trigger = trigger; }
        int getTriggerCalls() { return triggerCalls; }

        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }

        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
            triggerCalls++;
            return trigger;
        }
    }

    /** Dummy RollingPolicy that records rollover invocations. */
    static class DummyRollingPolicy implements RollingPolicy {
        private boolean started = false;
        private String activeFileName;
        private CompressionMode compressionMode = CompressionMode.NONE;
        private int rolloverCount = 0;

        DummyRollingPolicy(String activeFileName) {
            this.activeFileName = activeFileName;
        }

        void setCompressionMode(CompressionMode mode) { this.compressionMode = mode; }
        int getRolloverCount() { return rolloverCount; }

        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }

        @Override public void rollover() throws RolloverFailure { rolloverCount++; }

        @Override public String getActiveFileName() { return activeFileName; }

        @Override public CompressionMode getCompressionMode() { return compressionMode; }

        @Override public void setParent(FileAppender<?> appender) {}
    }

    /** Minimal Encoder that produces an empty byte array. */
    static class EmptyEncoder<E> implements Encoder<E> {
        @Override public byte[] encode(E event) { return new byte[0]; }
        @Override public byte[] headerBytes() { return new byte[0]; }
        @Override public byte[] footerBytes() { return new byte[0]; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    // -------------------------------------------------------------------------
    // Test lifecycle
    // -------------------------------------------------------------------------

    @Before
    public void setUp() throws IOException {
        testContext = new TestContext();
        statusManager = testContext.getStatusManager();

        // Create a temporary file that will act as the log file.
        tempFile = File.createTempFile("RollingFileAppenderTest", ".log");
        tempFile.deleteOnExit();

        appender = new RollingFileAppender<>();
        appender.setContext(testContext);
        appender.setName("TEST_APPENDER");
        appender.setFile(tempFile.getAbsolutePath());
        appender.setEncoder(new EmptyEncoder<>());

        triggeringPolicy = new DummyTriggeringPolicy();
        rollingPolicy = new DummyRollingPolicy(tempFile.getAbsolutePath());
    }

    @After
    public void tearDown() {
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    // -------------------------------------------------------------------------
    // Tests for start() logic
    // -------------------------------------------------------------------------

    @Test
    public void testStartFailsWhenNoTriggeringPolicy() {
        // No triggering policy set
        appender.start();
        assertFalse("Appender should not be started when triggering policy is missing", appender.isStarted());

        // Verify a warning was added
        boolean warned = statusManager.getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("No TriggeringPolicy"));
        assertTrue("A warning about missing TriggeringPolicy should be logged", warned);
    }

    @Test
    public void testStartFailsWhenNoRollingPolicy() {
        // Set a started triggering policy
        triggeringPolicy.start();
        appender.setTriggeringPolicy(triggeringPolicy);
        appender.start();

        assertFalse("Appender should not be started when rolling policy is missing", appender.isStarted());

        boolean errored = statusManager.getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("No RollingPolicy"));
        assertTrue("An error about missing RollingPolicy should be logged", errored);
    }

    @Test
    public void testSuccessfulStartInitialisesActiveFile() {
        triggeringPolicy.start();
        rollingPolicy.start();

        appender.setTriggeringPolicy(triggeringPolicy);
        appender.setRollingPolicy(rollingPolicy);

        appender.start();

        assertTrue("Appender should be started when both policies are supplied", appender.isStarted());
        assertNotNull("currentlyActiveFile should be initialised", appender.currentlyActiveFile);
        assertEquals("Active file name should match the file set on the rolling policy",
                rollingPolicy.getActiveFileName(), appender.currentlyActiveFile.getAbsolutePath());
    }

    // -------------------------------------------------------------------------
    // Tests for setRollingPolicy / setTriggeringPolicy interactions
    // -------------------------------------------------------------------------

    @Test
    public void testSetRollingPolicyAlsoSetsTriggeringPolicyWhenApplicable() {
        // DummyPolicy implements both interfaces
        class DualPolicy implements RollingPolicy, TriggeringPolicy<Object> {
            private boolean started = false;
            @Override public void start() { started = true; }
            @Override public void stop() {}
            @Override public boolean isStarted() { return started; }
            @Override public void rollover() {}
            @Override public String getActiveFileName() { return "dual.log"; }
            @Override public CompressionMode getCompressionMode() { return CompressionMode.NONE; }
            @Override public void setParent(FileAppender<?> appender) {}
            @Override public boolean isTriggeringEvent(File activeFile, Object event) { return false; }
        }

        DualPolicy dual = new DualPolicy();
        dual.start();

        appender.setRollingPolicy(dual);
        assertSame("RollingPolicy should be set", dual, appender.getRollingPolicy());
        assertSame("TriggeringPolicy should also be set to the same instance", dual, appender.getTriggeringPolicy());
    }

    @Test
    public void testSetTriggeringPolicyAlsoSetsRollingPolicyWhenApplicable() {
        class DualPolicy implements RollingPolicy, TriggeringPolicy<Object> {
            private boolean started = false;
            @Override public void start() { started = true; }
            @Override public void stop() {}
            @Override public boolean isStarted() { return started; }
            @Override public void rollover() {}
            @Override public String getActiveFileName() { return "dual.log"; }
            @Override public CompressionMode getCompressionMode() { return CompressionMode.NONE; }
            @Override public void setParent(FileAppender<?> appender) {}
            @Override public boolean isTriggeringEvent(File activeFile, Object event) { return false; }
        }

        DualPolicy dual = new DualPolicy();
        dual.start();

        appender.setTriggeringPolicy(dual);
        assertSame("TriggeringPolicy should be set", dual, appender.getTriggeringPolicy());
        assertSame("RollingPolicy should also be set to the same instance", dual, appender.getRollingPolicy());
    }

    // -------------------------------------------------------------------------
    // Tests for subAppend and rollover behaviour
    // -------------------------------------------------------------------------

    @Test
    public void testSubAppendTriggersRolloverWhenPolicySaysSo() {
        // Configure policies
        triggeringPolicy.start();
        triggeringPolicy.setTrigger(true); // cause rollover
        rollingPolicy.start();

        appender.setTriggeringPolicy(triggeringPolicy);
        appender.setRollingPolicy(rollingPolicy);
        appender.start();

        // Ensure no rollover yet
        assertEquals("No rollover should have happened yet", 0, rollingPolicy.getRolloverCount());

        // Invoke subAppend with a dummy event
        appender.subAppend(new Object());

        // Verify that the rolling policy's rollover method was called
        assertEquals("Rollover should have been invoked once", 1, rollingPolicy.getRolloverCount());

        // Verify that the triggering policy was consulted exactly once
        assertEquals("Triggering policy should have been consulted once", 1, triggeringPolicy.getTriggerCalls());
    }

    @Test
    public void testSubAppendDoesNotRolloverWhenPolicySaysNo() {
        triggeringPolicy.start();
        triggeringPolicy.setTrigger(false); // no rollover
        rollingPolicy.start();

        appender.setTriggeringPolicy(triggeringPolicy);
        appender.setRollingPolicy(rollingPolicy);
        appender.start();

        appender.subAppend(new Object());

        assertEquals("Rollover should not have been invoked", 0, rollingPolicy.getRolloverCount());
        assertEquals("Triggering policy should have been consulted once", 1, triggeringPolicy.getTriggerCalls());
    }

    // -------------------------------------------------------------------------
    // Tests for setFile behaviour
    // -------------------------------------------------------------------------

    @Test
    public void testSetFileAfterPoliciesAddsError() {
        // Set policies first
        triggeringPolicy.start();
        rollingPolicy.start();
        appender.setTriggeringPolicy(triggeringPolicy);
        appender.setRollingPolicy(rollingPolicy);

        // Now attempt to set a non‑null file (should be illegal according to setFile)
        appender.setFile("shouldNotBeAccepted.log");

        boolean errorLogged = statusManager.getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("File property must be set before any triggeringPolicy"));
        assertTrue("An error should be logged when setting file after policies", errorLogged);
    }

    // -------------------------------------------------------------------------
    // Tests for getFile delegation to rolling policy
    // -------------------------------------------------------------------------

    @Test
    public void testGetFileDelegatesToRollingPolicy() {
        rollingPolicy.start();
        appender.setRollingPolicy(rollingPolicy);
        // getFile should return the active file name from the rolling policy
        assertEquals("getFile should delegate to RollingPolicy", rollingPolicy.getActiveFileName(), appender.getFile());
    }
}
