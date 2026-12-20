package ch.qos.logback.core.rolling;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.FileSize;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.util.*;

import static org.junit.Assert.*;

public class RollingFileAppenderTest {

    /* -------------------------------------------------------------
     * Minimal implementations of library interfaces used by the tests
     * ------------------------------------------------------------- */

    /** Very small {@link Context} implementation – only the parts used
     *  by {@link RollingFileAppender}. */
    static class SimpleContext implements ch.qos.logback.core.Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { /* no‑op */ }

        @Override public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }
        @Override public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override public StatusManager getStatusManager() {
            return statusManager;
        }
        @Override public void setStatusManager(StatusManager sm) { /* no‑op */ }

        // ----- unused methods -------------------------------------------------
        @Override public void addInstanceListener(Object listener) {}
        @Override public void removeInstanceListener(Object listener) {}
        @Override public void addListener(Object listener) {}
        @Override public void removeListener(Object listener) {}
        @Override public void addTurboFilter(Object filter) {}
        @Override public void removeTurboFilter(Object filter) {}
        @Override public List<Object> getTurboFilterList() { return Collections.emptyList(); }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    /** Very small {@link StatusManager} that only records the added {@link Status}. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }

        // ----- the remaining methods are not needed for the tests ----------
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int level) {}
        @Override public List<Status> getCopyOfStatusList(int level) { return Collections.emptyList(); }
        @Override public void addStatusListener(Object listener) {}
        @Override public void removeStatusListener(Object listener) {}
        @Override public void addInfo(Status status) {}
        @Override public void addWarn(Status status) {}
        @Override public void addError(Status status) {}
    }

    /** Simple {@link TriggeringPolicy} that can be toggled to return true/false. */
    static class SimpleTriggeringPolicy<E> implements TriggeringPolicy<E>, LifeCycle {
        private boolean started = false;
        private boolean trigger = false;

        void setTrigger(boolean trigger) { this.trigger = trigger; }

        @Override public boolean isTriggeringEvent(File activeFile, E event) {
            return trigger;
        }

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /** Simple {@link RollingPolicy} that records calls and can be forced
     *  to throw a {@link RolloverFailure}. */
    static class SimpleRollingPolicy implements RollingPolicy, LifeCycle {
        private boolean started = false;
        private boolean rolloverCalled = false;
        private boolean throwFailure = false;
        private final String activeFileName;

        SimpleRollingPolicy(String activeFileName) {
            this.activeFileName = activeFileName;
        }

        void setThrowFailure(boolean throwFailure) {
            this.throwFailure = throwFailure;
        }

        boolean isRolloverCalled() { return rolloverCalled; }

        @Override public void rollover() throws RolloverFailure {
            rolloverCalled = true;
            if (throwFailure) {
                throw new RolloverFailure("forced failure");
            }
        }

        @Override public String getActiveFileName() {
            return activeFileName;
        }

        @Override public CompressionMode getCompressionMode() {
            return CompressionMode.NONE;
        }

        @Override public void setParent(FileAppender<?> appender) {
            // no‑op for the test
        }

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /** Minimal {@link Encoder} that writes the string representation of the event
     *  to the supplied {@link OutputStream}. */
    static class StringEncoder implements Encoder<String> {
        private OutputStream outputStream;

        @Override public void init(OutputStream os) { this.outputStream = os; }
        @Override public void close() throws IOException { if (outputStream != null) outputStream.close(); }
        @Override public void doEncode(String event) throws IOException {
            if (outputStream == null) throw new IllegalStateException("outputStream not set");
            outputStream.write(event.getBytes());
        }
        @Override public byte[] headerBytes() { return new byte[0]; }
        @Override public byte[] footerBytes() { return new byte[0]; }
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void setPattern(String pattern) {}
        @Override public String getPattern() { return null; }
    }

    /* -------------------------------------------------------------
     * Helper subclass that exposes the protected subAppend method
     * ------------------------------------------------------------- */
    static class TestableRollingFileAppender extends RollingFileAppender<String> {
        void callSubAppend(String evt) {
            super.subAppend(evt);
        }
    }

    private SimpleContext context;
    private File tempDir;

    @Before
    public void setUp() throws IOException {
        context = new SimpleContext();
        tempDir = File.createTempFile("rfaTest", "dir");
        tempDir.delete();
        assertTrue(tempDir.mkdir());
    }

    @After
    public void tearDown() {
        deleteRecursively(tempDir);
    }

    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /* -------------------------------------------------------------
     * 1. start() – missing TriggeringPolicy
     * ------------------------------------------------------------- */
    @Test
    public void start_withoutTriggeringPolicy_warnsAndDoesNotStart() {
        RollingFileAppender<String> appender = new RollingFileAppender<>();
        appender.setContext(context);
        // set a dummy rolling policy so that we pass the rolling‑policy check
        appender.setRollingPolicy(new SimpleRollingPolicy(new File(tempDir, "active.log").getAbsolutePath()));
        appender.start();

        assertFalse(appender.isStarted());
        // the warning about missing TP is stored in the StatusManager
        boolean found = context.getStatusManager().getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s.getMessage().contains("No TriggeringPolicy"));
        assertTrue("Expected a warning about missing TriggeringPolicy", found);
    }

    /* -------------------------------------------------------------
     * 2. start() – TriggeringPolicy not started
     * ------------------------------------------------------------- */
    @Test
    public void start_withUnstartedTriggeringPolicy_warnsAndDoesNotStart() {
        SimpleTriggeringPolicy<String> tp = new SimpleTriggeringPolicy<>();
        // note: we deliberately do NOT call tp.start()
        SimpleRollingPolicy rp = new SimpleRollingPolicy(new File(tempDir, "active.log").getAbsolutePath());

        RollingFileAppender<String> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(rp);
        appender.start();

        assertFalse(appender.isStarted());
        boolean found = context.getStatusManager().getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s.getMessage().contains("TriggeringPolicy has not started"));
        assertTrue("Expected a warning about unstarted TriggeringPolicy", found);
    }

    /* -------------------------------------------------------------
     * 3. start() – append flag forced to true when false
     * ------------------------------------------------------------- */
    @Test
    public void start_forcesAppendTrueWhenAppendIsFalse() {
        SimpleTriggeringPolicy<String> tp = new SimpleTriggeringPolicy<>();
        tp.start();
        SimpleRollingPolicy rp = new SimpleRollingPolicy(new File(tempDir, "active.log").getAbsolutePath());

        RollingFileAppender<String> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(rp);
        // explicitly set append to false – the start() method must correct it
        appender.setAppend(false);
        appender.start();

        assertTrue(appender.isStarted());
        assertTrue("append flag must be forced to true", appender.isAppend());
    }

    /* -------------------------------------------------------------
     * 4. setFile() – called after a policy is already set
     * ------------------------------------------------------------- */
    @Test
    public void setFile_lateCallAddsError() {
        SimpleTriggeringPolicy<String> tp = new SimpleTriggeringPolicy<>();
        tp.start();

        RollingFileAppender<String> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setTriggeringPolicy(tp);
        // now call setFile – this should generate an error
        appender.setFile("someFile.log");

        boolean found = context.getStatusManager().getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s.getMessage().contains("File property must be set before any triggeringPolicy"));
        assertTrue("Expected error about late setFile call", found);
    }

    /* -------------------------------------------------------------
     * 5. getFile() – delegates to RollingPolicy
     * ------------------------------------------------------------- */
    @Test
    public void getFile_delegatesToRollingPolicy() {
        SimpleTriggeringPolicy<String> tp = new SimpleTriggeringPolicy<>();
        tp.start();
        String activePath = new File(tempDir, "active.log").getAbsolutePath();
        SimpleRollingPolicy rp = new SimpleRollingPolicy(activePath);

        RollingFileAppender<String> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(rp);
        appender.start();

        assertEquals(activePath, appender.getFile());
    }

    /* -------------------------------------------------------------
     * 6. rollover() – successful rollover and file reopen
     * ------------------------------------------------------------- */
    @Test
    public void rollover_successfulInvokesPolicyAndOpensFile() throws IOException {
        SimpleTriggeringPolicy<String> tp = new SimpleTriggeringPolicy<>();
        tp.start();
        File active = new File(tempDir, "active.log");
        // make sure the file exists so that openFile succeeds
        assertTrue(active.createNewFile());

        SimpleRollingPolicy rp = new SimpleRollingPolicy(active.getAbsolutePath());

        RollingFileAppender<String> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(rp);
        // provide a dummy encoder so that FileAppender can open the file
        appender.setEncoder(new StringEncoder());
        appender.start();

        // invoke rollover
        appender.rollover();

        assertTrue("RollingPolicy.rollover() must have been called", rp.isRolloverCalled());
        // after rollover the currentlyActiveFile should point to the same active file
        assertEquals(active.getAbsolutePath(),
                appender.currentlyActiveFile.getAbsolutePath());
    }

    /* -------------------------------------------------------------
     * 7. attemptRollover() – handling of RolloverFailure
     * ------------------------------------------------------------- */
    @Test
    public void attemptRollover_onFailure_setsAppendTrueAndAddsWarn() {
        SimpleTriggeringPolicy<String> tp = new SimpleTriggeringPolicy<>();
        tp.start();

        SimpleRollingPolicy rp = new SimpleRollingPolicy(new File(tempDir, "active.log").getAbsolutePath());
        rp.setThrowFailure(true);

        RollingFileAppender<String> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(rp);
        // force append to false to see that it becomes true after failure
        appender.setAppend(false);
        appender.setEncoder(new StringEncoder());
        appender.start();

        // directly call the protected attemptRollover via reflection
        try {
            java.lang.reflect.Method m = RollingFileAppender.class.getDeclaredMethod("attemptRollover");
            m.setAccessible(true);
            m.invoke(appender);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        assertTrue("append flag must be forced to true after failure", appender.isAppend());

        boolean found = context.getStatusManager().getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s.getMessage().contains("RolloverFailure occurred"));
        assertTrue("Expected a warning about RolloverFailure", found);
    }

    /* -------------------------------------------------------------
     * 8. subAppend() – triggers rollover when policy says so
     * ------------------------------------------------------------- */
    @Test
    public void subAppend_triggersRolloverWhenPolicyReturnsTrue() {
        SimpleTriggeringPolicy<String> tp = new SimpleTriggeringPolicy<>();
        tp.start();
        tp.setTrigger(true); // policy will request a rollover

        SimpleRollingPolicy rp = new SimpleRollingPolicy(new File(tempDir, "active.log").getAbsolutePath());

        TestableRollingFileAppender appender = new TestableRollingFileAppender();
        appender.setContext(context);
        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(rp);
        appender.setEncoder(new StringEncoder());
        appender.start();

        // call the protected subAppend via the public wrapper
        appender.callSubAppend("some event");

        assertTrue("Rollover must have been performed", rp.isRolloverCalled());
    }

    /* -------------------------------------------------------------
     * 9. stop() – stops policies and cleans up collision map
     * ------------------------------------------------------------- */
    @Test
    public void stop_cleansUpCollisionMapAndStopsPolicies() {
        // put a dummy entry into the collision map
        FileNamePattern pattern = new FileNamePattern("dummy-%d{yyyy-MM-dd}.log", context);
        @SuppressWarnings("unchecked")
        Map<String, FileNamePattern> map = (Map<String, FileNamePattern>)
                context.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP);
        if (map == null) {
            map = new HashMap<>();
            context.putObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP, map);
        }
        map.put("myAppender", pattern);

        SimpleTriggeringPolicy<String> tp = new SimpleTriggeringPolicy<>();
        tp.start();
        SimpleRollingPolicy rp = new SimpleRollingPolicy(new File(tempDir, "active.log").getAbsolutePath());

        RollingFileAppender<String> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setName("myAppender");
        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(rp);
        appender.start();

        // verify entry present before stop()
        assertTrue(map.containsKey("myAppender"));

        appender.stop();

        // after stop the map entry must be removed
        assertFalse(map.containsKey("myAppender"));
        // policies must have been stopped
        assertFalse(tp.isStarted());
        assertFalse(rp.isStarted());
    }

    /* -------------------------------------------------------------
     * 10. setRollingPolicy also sets triggeringPolicy when appropriate
     * ------------------------------------------------------------- */
    @Test
    public void setRollingPolicy_assignsTriggeringPolicyIfPolicyImplementsIt() {
        // create a rolling policy that also implements TriggeringPolicy
        class DualPolicy implements RollingPolicy, TriggeringPolicy<String> {
            private boolean started = false;
            @Override public void rollover() {}
            @Override public String getActiveFileName() { return "file.log"; }
            @Override public CompressionMode getCompressionMode() { return CompressionMode.NONE; }
            @Override public void setParent(FileAppender<?> appender) {}
            @Override public void start() { started = true; }
            @Override public void stop() { started = false; }
            @Override public boolean isStarted() { return started; }
            @Override public boolean isTriggeringEvent(File activeFile, String event) { return false; }
        }

        DualPolicy dual = new DualPolicy();

        RollingFileAppender<String> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setRollingPolicy(dual);

        assertSame("triggeringPolicy should be set to the same instance", dual, appender.getTriggeringPolicy());
        assertSame("rollingPolicy should be set to the same instance", dual, appender.getRollingPolicy());
    }
}
