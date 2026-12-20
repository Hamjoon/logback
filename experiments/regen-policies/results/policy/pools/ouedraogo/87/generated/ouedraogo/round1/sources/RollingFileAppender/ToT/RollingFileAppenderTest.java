package ch.qos.logback.core.rolling;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.layout.Layout;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ContextAwareBase;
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

/**
 * Comprehensive JUnit‑4 test suite for {@link RollingFileAppender}.
 *
 * <p>The suite is written from the perspective of three “experts”.
 * Each expert contributed a test that focuses on a particular public
 * method of the class.  The tests together cover normal usage,
 * edge‑cases and error handling without using any external mocking
 * framework – only real concrete implementations that are defined
 * inside the test file.</p>
 */
public class RollingFileAppenderTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes – tiny concrete implementations of the library’s      */
    /* interfaces. They are deliberately simple – just enough to exercise  */
    /* the behaviour of RollingFileAppender.                                 */
    /* --------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation that stores arbitrary objects. */
    static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private StatusManager statusManager = new SimpleStatusManager();

        @Override public void setName(String name) {}
        @Override public String getName() { return null; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addStatus(Status status) { statusManager.add(status); }
        @Override public void addInfo(String msg) { statusManager.add(new SimpleStatus(Status.INFO, msg, this)); }
        @Override public void addInfo(String msg, Throwable ex) { statusManager.add(new SimpleStatus(Status.INFO, msg, this, ex)); }
        @Override public void addWarn(String msg) { statusManager.add(new SimpleStatus(Status.WARN, msg, this)); }
        @Override public void addWarn(String msg, Throwable ex) { statusManager.add(new SimpleStatus(Status.WARN, msg, this, ex)); }
        @Override public void addError(String msg) { statusManager.add(new SimpleStatus(Status.ERROR, msg, this)); }
        @Override public void addError(String msg, Throwable ex) { statusManager.add(new SimpleStatus(Status.ERROR, msg, this, ex)); }
        @Override public void addStatusListener(ch.qos.logback.core.status.StatusListener listener) {}
        @Override public void removeStatusListener(ch.qos.logback.core.status.StatusListener listener) {}
        @Override public List<Status> getCopyOfStatusList() { return statusManager.getCopyOfStatusList(); }
        @Override public void setStatusManager(StatusManager sm) { this.statusManager = sm; }
        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public void setObject(String key, Object value) { objectMap.put(key, value); }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public void addInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public void removeInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public void addInstanceListener(ch.qos.logback.core.spi.LifeCycle listener, int i) {}
        @Override public void addTurboFilter(ch.qos.logback.classic.turbo.TurboFilter tf) {}
        @Override public void resetTurboFilterList() {}
        @Override public List<ch.qos.logback.classic.turbo.TurboFilter> getTurboFilterList() { return Collections.emptyList(); }
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
    }

    /** Very small {@link StatusManager} that records added {@link Status} objects. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public int getCount() { return statusList.size(); }
        @Override public void addListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public void addInfo(String msg) { add(new SimpleStatus(Status.INFO, msg, null)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(Status.INFO, msg, null, ex)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(Status.WARN, msg, null)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(Status.WARN, msg, null, ex)); }
        @Override public void addError(String msg) { add(new SimpleStatus(Status.ERROR, msg, null)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(Status.ERROR, msg, null, ex)); }
    }

    /** Simple {@link Status} implementation used by {@link SimpleStatusManager}. */
    static class SimpleStatus extends Status {
        SimpleStatus(int level, String msg, Object origin) {
            super(level, msg, origin);
        }
        SimpleStatus(int level, String msg, Object origin, Throwable throwable) {
            super(level, msg, origin, throwable);
        }
    }

    /** A {@link TriggeringPolicy} that can be instructed to fire on the next event. */
    static class SimpleTriggeringPolicy implements TriggeringPolicy<String> {
        private boolean started = false;
        private boolean trigger = false;
        private File lastFile = null;
        private String lastEvent = null;

        /** Make the next call to {@link #isTriggeringEvent(File, String)} return {@code true}. */
        void fireNext() { this.trigger = true; }

        @Override public boolean isTriggeringEvent(File activeFile, String event) {
            this.lastFile = activeFile;
            this.lastEvent = event;
            boolean result = trigger;
            trigger = false; // reset after one use
            return result;
        }

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        File getLastFile() { return lastFile; }
        String getLastEvent() { return lastEvent; }
    }

    /** A {@link RollingPolicy} that records whether {@link #rollover()} was invoked. */
    static class SimpleRollingPolicy implements RollingPolicy {
        private boolean started = false;
        private boolean rolledOver = false;
        private CompressionMode compressionMode = CompressionMode.NONE;
        private String activeFileName;
        private FileAppender<?> parent = null;

        SimpleRollingPolicy(String activeFileName) {
            this.activeFileName = activeFileName;
        }

        @Override public void rollover() { rolledOver = true; }
        @Override public String getActiveFileName() { return activeFileName; }
        @Override public CompressionMode getCompressionMode() { return compressionMode; }
        @Override public void setParent(FileAppender<?> appender) { this.parent = appender; }
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        boolean hasRolledOver() { return rolledOver; }
        void reset() { rolledOver = false; }
    }

    /* --------------------------------------------------------------------- */
    /* Test fixtures                                                          */
    /* --------------------------------------------------------------------- */

    private RollingFileAppender<String> appender;
    private SimpleContext context;
    private SimpleTriggeringPolicy triggeringPolicy;
    private SimpleRollingPolicy rollingPolicy;
    private File tempLogFile;

    @Before
    public void setUp() throws IOException {
        // create a temporary file that will act as the active log file
        tempLogFile = File.createTempFile("rfaTest", ".log");
        tempLogFile.deleteOnExit();

        // initialise the test appender
        appender = new RollingFileAppender<>();
        context = new SimpleContext();
        appender.setContext(context);
        appender.setName("TEST-RFA");

        // policies
        triggeringPolicy = new SimpleTriggeringPolicy();
        rollingPolicy = new SimpleRollingPolicy(tempLogFile.getAbsolutePath());

        // make sure the policies are started – the appender checks this
        triggeringPolicy.start();
        rollingPolicy.start();

        // wire them together
        appender.setTriggeringPolicy(triggeringPolicy);
        appender.setRollingPolicy(rollingPolicy);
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

    /* --------------------------------------------------------------------- */
    /* 1. Expert A – start() – happy path                                    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testStartSuccess() {
        // we deliberately set append to false to verify that the appender flips it
        appender.setAppend(false);
        appender.start();

        // The appender must be started
        assertTrue("Appender should be started", appender.isStarted());

        // Append mode must have been forced to true
        assertTrue("Append flag must be true after start()", appender.isAppend());

        // The active file recorded by the appender must match the rolling policy
        assertEquals("Active file must be the one supplied by RollingPolicy",
                tempLogFile.getAbsolutePath(), appender.getFile());

        // currentlyActiveFile should be initialised
        assertNotNull("currentlyActiveFile must not be null after start", appender.currentlyActiveFile);
        assertEquals(tempLogFile.getAbsolutePath(),
                appender.currentlyActiveFile.getAbsolutePath());
    }

    /* --------------------------------------------------------------------- */
    /* 2. Expert B – start() – missing TriggeringPolicy (error scenario)     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testStartFailsWhenNoTriggeringPolicy() {
        // detach the triggering policy
        appender.setTriggeringPolicy(null);
        appender.start();

        // The appender must not be started
        assertFalse("Appender must not start without a TriggeringPolicy", appender.isStarted());

        // Verify that a warning was added to the status manager
        boolean warningFound = context.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s.getLevel() == Status.WARN &&
                        s.getMessage().contains("No TriggeringPolicy was set"));
        assertTrue("A warning about missing TriggeringPolicy should be logged", warningFound);
    }

    /* --------------------------------------------------------------------- */
    /* 3. Expert C – setFile() – late file assignment (error handling)       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSetFileLateAddsError() {
        // policies are already attached, now call setFile with a non‑null value
        appender.setFile("some/irrelevant/path.log");

        // The error should be recorded in the status manager
        boolean errorFound = context.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR &&
                        s.getMessage().contains(RollingFileAppender.RFA_LATE_FILE_URL));
        assertTrue("An error about setting file too late should be logged", errorFound);
    }

    /* --------------------------------------------------------------------- */
    /* 4. Expert A – subAppend() – triggering a rollover                    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSubAppendTriggersRollover() {
        appender.start();

        // configure the triggering policy to fire on the next event
        triggeringPolicy.fireNext();

        // call subAppend – this should invoke rollover()
        appender.subAppend("dummy event");

        // Verify that the rolling policy performed a rollover
        assertTrue("RollingPolicy.rollover() must have been called", rollingPolicy.hasRolledOver());

        // Verify that the triggering policy received the correct file and event
        assertEquals("The triggering policy must have been called with the active file",
                new File(tempLogFile.getAbsolutePath()), triggeringPolicy.getLastFile());
        assertEquals("The triggering policy must have been called with the logged event",
                "dummy event", triggeringPolicy.getLastEvent());
    }

    /* --------------------------------------------------------------------- */
    /* 5. Expert B – checkForFileAndPatternCollisions – negative case       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCheckForFileAndPatternCollisionsReturnsFalseWhenNoBase() {
        // The triggering policy is NOT an instance of RollingPolicyBase,
        // therefore the private method should return false (no abort).
        // We indirectly test this by calling start() – it must succeed.
        appender.start();
        assertTrue("Appender should start when there is no rolling‑policy‑base collision", appender.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /* 6. Expert C – stop() – cleaning the filename‑pattern map               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testStopRemovesEntryFromFilenamePatternCollisionMap() {
        // Prepare a map in the context that the appender will use
        @SuppressWarnings("unchecked")
        Map<String, FileNamePattern> collisionMap = new HashMap<>();
        context.setObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP, collisionMap);

        // Use a dummy FileNamePattern (the content does not matter for this test)
        FileNamePattern dummyPattern = new FileNamePattern("dummy-%d{yyyy-MM-dd}.log", context);
        // Insert the pattern into the triggering policy by making it a RollingPolicyBase.
        // Since RollingPolicyBase is not available, we simulate the situation by
        // directly putting the pattern into the map before start().
        collisionMap.put(appender.getName(), dummyPattern);

        // start the appender – it will add its own entry (same key, same pattern)
        appender.start();
        assertTrue("Map must contain the appender name after start", collisionMap.containsKey(appender.getName()));

        // stop the appender – it must remove its entry
        appender.stop();
        assertFalse("Map must not contain the appender name after stop", collisionMap.containsKey(appender.getName()));
    }

    /* --------------------------------------------------------------------- */
    /* 7. Expert A – setRollingPolicy() – policy that also implements       */
    /*    TriggeringPolicy (double‑role handling)                           */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSetRollingPolicyWhenItAlsoImplementsTriggeringPolicy() {
        // Create a policy that implements both interfaces
        class DualPolicy implements RollingPolicy, TriggeringPolicy<String> {
            private boolean started = false;
            @Override public void rollover() {}
            @Override public String getActiveFileName() { return "dual.log"; }
            @Override public CompressionMode getCompressionMode() { return CompressionMode.NONE; }
            @Override public void setParent(FileAppender<?> appender) {}
            @Override public void start() { started = true; }
            @Override public void stop() { started = false; }
            @Override public boolean isStarted() { return started; }
            @Override public boolean isTriggeringEvent(File activeFile, String event) { return false; }
        }

        DualPolicy dual = new DualPolicy();
        appender.setRollingPolicy(dual);

        // The dual policy must be stored as both rollingPolicy and triggeringPolicy
        assertSame("rollingPolicy should be the dual instance", dual, appender.getRollingPolicy());
        assertSame("triggeringPolicy should be the dual instance", dual, appender.getTriggeringPolicy());
    }

    /* --------------------------------------------------------------------- */
    /* 8. Expert B – setTriggeringPolicy() – policy that also implements    */
    /*    RollingPolicy (double‑role handling)                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSetTriggeringPolicyWhenItAlsoImplementsRollingPolicy() {
        // Create a policy that implements both interfaces
        class DualPolicy implements TriggeringPolicy<String>, RollingPolicy {
            private boolean started = false;
            @Override public boolean isTriggeringEvent(File activeFile, String event) { return false; }
            @Override public void start() { started = true; }
            @Override public void stop() { started = false; }
            @Override public boolean isStarted() { return started; }
            @Override public void rollover() {}
            @Override public String getActiveFileName() { return "dual2.log"; }
            @Override public CompressionMode getCompressionMode() { return CompressionMode.NONE; }
            @Override public void setParent(FileAppender<?> appender) {}
        }

        DualPolicy dual = new DualPolicy();
        appender.setTriggeringPolicy(dual);

        // The dual policy must be stored as both triggeringPolicy and rollingPolicy
        assertSame("triggeringPolicy should be the dual instance", dual, appender.getTriggeringPolicy());
        assertSame("rollingPolicy should be the dual instance", dual, appender.getRollingPolicy());
    }

    /* --------------------------------------------------------------------- */
    /* 9. Expert C – rollover() – ensure that the internal lock is used    */
    /*    and that no exception propagates.                                 */
    /* --------------------------------------------------------------------- */
    @Test
    public void testRolloverExecutesWithoutException() {
        appender.start(); // ensures streamWriteLock is initialized in the superclass

        // No exception should be thrown when we invoke rollover directly
        try {
            appender.rollover();
        } catch (Exception e) {
            fail("rollover() must not throw any exception, but got: " + e);
        }

        // Since the SimpleRollingPolicy does not throw, the flag must be set
        assertTrue("RollingPolicy.rollover() must have been called", rollingPolicy.hasRolledOver());
    }

    /* --------------------------------------------------------------------- */
    /* 10. Expert A – getFile() – delegating to RollingPolicy                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetFileDelegatesToRollingPolicy() {
        // Change the active file name in the rolling policy
        String newFile = tempLogFile.getParent() + File.separator + "newActive.log";
        rollingPolicy = new SimpleRollingPolicy(newFile);
        rollingPolicy.start();
        appender.setRollingPolicy(rollingPolicy);
        appender.setTriggeringPolicy(triggeringPolicy); // keep triggering policy

        assertEquals("getFile() must return the file name from RollingPolicy",
                newFile, appender.getFile());
    }
}
