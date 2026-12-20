package ch.qos.logback.core.rolling;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link RollingFileAppender}.  The tests exercise the
 * public life‑cycle methods as well as the internal decision logic that
 * decides whether a rollover should be performed.
 *
 * <p>Only concrete classes that are part of the public API are instantiated.
 * No mocking framework is used – simple stub implementations are provided
 * for the {@link TriggeringPolicy} and {@link RollingPolicy} interfaces.</p>
 */
public class RollingFileAppenderTest {

    /**
     * Simple {@link StatusManager} implementation that records messages
     * added via {@code addError}, {@code addWarn} and {@code addInfo}.
     */
    private static class RecordingStatusManager implements StatusManager {
        final List<String> errors = new ArrayList<>();
        final List<String> warns = new ArrayList<>();
        final List<String> infos = new ArrayList<>();

        @Override public void add(Status status) { /* not used */ }

        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " : " + ex); }

        @Override public void addWarn(String msg) { warns.add(msg); }
        @Override public void addWarn(String msg, Throwable ex) { warns.add(msg + " : " + ex); }

        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg + " : " + ex); }

        @Override public List<Status> getCopyOfStatusList() { return null; }
        @Override public void add(Status status) { /* not used */ }
        @Override public void addInfo(Status status) { /* not used */ }
        @Override public void addWarn(Status status) { /* not used */ }
        @Override public void addError(Status status) { /* not used */ }
        @Override public void addAll(List<Status> statusList) { /* not used */ }
        @Override public void reset() { /* not used */ }
        @Override public void addListener(StatusListener listener) { /* not used */ }
        @Override public void removeListener(StatusListener listener) { /* not used */ }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return null; }
    }

    /**
     * Very small {@link Context} implementation that only returns the
     * {@link RecordingStatusManager} and a mutable object map.
     */
    private static class SimpleContext implements Context {
        private final RecordingStatusManager statusManager = new RecordingStatusManager();
        private final Map<String, Object> objectMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public Object getObject(String key) { return objectMap.get(key); }

        // The remaining Context methods are not required for the test suite.
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addStatusListener(StatusListener listener) {}
        @Override public void removeStatusListener(StatusListener listener) {}
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return null; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /**
     * Minimal {@link TriggeringPolicy} that can be configured to be
     * {@code started} or not and to return a predetermined value from
     * {@code isTriggeringEvent}.
     */
    private static class DummyTriggeringPolicy implements TriggeringPolicy<String> {
        private boolean started;
        private boolean trigger;

        DummyTriggeringPolicy(boolean started, boolean trigger) {
            this.started = started;
            this.trigger = trigger;
        }

        @Override public void start() { this.started = true; }
        @Override public void stop() { this.started = false; }
        @Override public boolean isStarted() { return started; }

        @Override
        public boolean isTriggeringEvent(File activeFile, String event) {
            return trigger;
        }
    }

    /**
     * Minimal {@link RollingPolicy} that records whether {@code rollover()}
     * has been invoked and supplies a configurable active file name and
     * compression mode.
     */
    private static class DummyRollingPolicy implements RollingPolicy {
        private boolean started;
        private boolean rolled = false;
        private String activeFileName;
        private CompressionMode compressionMode = CompressionMode.NONE;

        DummyRollingPolicy(String activeFileName, CompressionMode compressionMode) {
            this.activeFileName = activeFileName;
            this.compressionMode = compressionMode;
        }

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        @Override
        public void rollover() throws RolloverFailure {
            rolled = true;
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

        boolean hasRolled() {
            return rolled;
        }
    }

    /**
     * Helper that creates a {@link RollingFileAppender} with a fresh
     * {@link SimpleContext} and returns the associated {@link RecordingStatusManager}
     * for later inspection.
     */
    private RollingFileAppender<String> createAppender(RecordingStatusManager statusManager) {
        RollingFileAppender<String> appender = new RollingFileAppender<>();
        SimpleContext ctx = new SimpleContext();
        // replace the default status manager with the one supplied by the test
        ctx.putObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP, null);
        appender.setContext(ctx);
        // expose the manager for assertions
        ((SimpleContext) appender.getContext()).statusManager.errors.clear();
        ((SimpleContext) appender.getContext()).statusManager.warns.clear();
        ((SimpleContext) appender.getContext()).statusManager.infos.clear();
        return appender;
    }

    /*** 1. start() – no TriggeringPolicy ******************************************/
    @Test
    public void startWithoutTriggeringPolicyShouldNotStart() {
        RollingFileAppender<String> appender = createAppender(new RecordingStatusManager());

        // no triggeringPolicy is set
        appender.setFile("dummy.log");
        appender.start();

        assertFalse("Appender must not be started when TriggeringPolicy is missing", appender.isStarted());
    }

    /*** 2. start() – TriggeringPolicy not started **********************************/
    @Test
    public void startWithNonStartedTriggeringPolicyShouldNotStart() {
        RollingFileAppender<String> appender = createAppender(new RecordingStatusManager());

        DummyTriggeringPolicy tp = new DummyTriggeringPolicy(false, false);
        appender.setTriggeringPolicy(tp);
        appender.setFile("dummy.log");
        appender.start();

        assertFalse("Appender must not be started when TriggeringPolicy is not started", appender.isStarted());
    }

    /*** 3. start() – null RollingPolicy ******************************************/
    @Test
    public void startWithNullRollingPolicyShouldNotStart() {
        RollingFileAppender<String> appender = createAppender(new RecordingStatusManager());

        DummyTriggeringPolicy tp = new DummyTriggeringPolicy(true, false);
        appender.setTriggeringPolicy(tp);
        // No rollingPolicy set
        appender.setFile("dummy.log");
        appender.start();

        assertFalse("Appender must not be started when RollingPolicy is missing", appender.isStarted());
    }

    /*** 4. start() – append flag forced to true **********************************/
    @Test
    public void startShouldForceAppendTrueWhenAppendIsFalse() {
        RollingFileAppender<String> appender = createAppender(new RecordingStatusManager());

        DummyTriggeringPolicy tp = new DummyTriggeringPolicy(true, false);
        DummyRollingPolicy rp = new DummyRollingPolicy("target.log", CompressionMode.NONE);

        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(rp);
        appender.setFile("target.log");
        appender.setAppend(false); // user explicitly disabled append
        appender.start();

        assertTrue("Appender must be started", appender.isStarted());
        assertTrue("Append flag must be forced to true", appender.isAppend());
    }

    /*** 5. start() – prudent mode with unsupported compression ********************/
    @Test
    public void startInPrudentModeWithCompressionShouldAbort() {
        RollingFileAppender<String> appender = createAppender(new RecordingStatusManager());

        DummyTriggeringPolicy tp = new DummyTriggeringPolicy(true, false);
        // compression different from NONE forces abort in prudent mode
        DummyRollingPolicy rp = new DummyRollingPolicy("prudent.log", CompressionMode.GZ);

        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(rp);
        appender.setFile("prudent.log");
        appender.setPrudent(true);
        appender.start();

        assertFalse("Appender must not be started when prudent mode and compression are incompatible",
                appender.isStarted());
    }

    /*** 6. setFile() – illegal late invocation should register an error **********/
    @Test
    public void setFileAfterPoliciesShouldRegisterError() {
        RollingFileAppender<String> appender = createAppender(new RecordingStatusManager());
        SimpleContext ctx = (SimpleContext) appender.getContext();
        RecordingStatusManager status = (RecordingStatusManager) ctx.getStatusManager();

        // configure policies first
        DummyTriggeringPolicy tp = new DummyTriggeringPolicy(true, false);
        DummyRollingPolicy rp = new DummyRollingPolicy("late.log", CompressionMode.NONE);
        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(rp);

        // now call setFile – this is the illegal late call
        appender.setFile("late.log");

        // The appender should have recorded an error about late file setting
        assertFalse("Appender must not be started after illegal setFile", appender.isStarted());
        assertTrue("An error must have been recorded", !status.errors.isEmpty());
        assertThat(status.errors.get(0), Matchers.containsString("File property must be set before"));
    }

    /*** 7. subAppend() – when triggering policy fires a rollover ***************/
    @Test
    public void subAppendTriggersRolloverWhenPolicySaysSo() throws IOException {
        RollingFileAppender<String> appender = createAppender(new RecordingStatusManager());

        // TriggeringPolicy that always returns true
        DummyTriggeringPolicy tp = new DummyTriggeringPolicy(true, true);
        // RollingPolicy that records a rollover invocation
        DummyRollingPolicy rp = new DummyRollingPolicy("rollover.log", CompressionMode.NONE);

        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(rp);
        // The file must be set *before* the policies according to the contract
        appender.setFile("rollover.log");
        appender.start();

        assertTrue("Appender must be started before subAppend", appender.isStarted());

        // invoke subAppend – this should cause a rollover
        appender.subAppend("some event");

        assertTrue("RollingPolicy.rollover() must have been called", rp.hasRolled());

        // after rollover the currentlyActiveFile should point to the file returned by the policy
        try {
            java.lang.reflect.Field field = RollingFileAppender.class.getDeclaredField("currentlyActiveFile");
            field.setAccessible(true);
            File activeFile = (File) field.get(appender);
            assertEquals("Active file should be updated to the policy's active file name",
                    "rollover.log", activeFile.getName());
        } catch (ReflectiveOperationException e) {
            fail("Reflection failed: " + e.getMessage());
        }
    }

    /*** 8. attemptOpenFile() – IOException is captured as an error **************/
    @Test
    public void attemptOpenFileHandlesIOExceptionGracefully() throws Exception {
        // Create a RollingPolicy that returns a file name in a directory that does not exist.
        // The underlying FileAppender will try to open it and throw IOException.
        RollingFileAppender<String> appender = createAppender(new RecordingStatusManager());
        SimpleContext ctx = (SimpleContext) appender.getContext();
        RecordingStatusManager status = (RecordingStatusManager) ctx.getStatusManager();

        DummyTriggeringPolicy tp = new DummyTriggeringPolicy(true, false);
        DummyRollingPolicy rp = new DummyRollingPolicy("/nonexistent-dir/bad.log", CompressionMode.NONE);

        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(rp);
        appender.setFile("/nonexistent-dir/bad.log");
        appender.start();

        // Force a rollover to invoke attemptOpenFile()
        appender.subAppend("event");

        // The error list must contain a message about setFile failure
        assertFalse("Error list should contain at least one entry", status.errors.isEmpty());
        assertThat(status.errors.get(0), Matchers.containsString("setFile"));
    }
}
