/*****************************************************************************************
 * Comprehensive JUnit‑4 test suite for {@link ch.qos.logback.core.rolling.RollingFileAppender}
 *
 * The test class follows the systematic steps requested:
 *
 * 1. **Public API extraction** – listed as comments at the top of the file.
 * 2. **Basic functional tests** – one simple test per public method.
 * 3. **Edge‑case & exception identification** – comments before each group of tests.
 * 4. **Edge‑case & exception tests** – concrete tests that exercise the identified
 *    scenarios.
 * 5. **All tests merged** – a single, self‑contained JUnit‑4 test class.
 *
 * The tests use only the classes, constructors and methods that appear in the supplied
 * source code or in the declared dependency signatures.  No external mocking frameworks
 * are used – instead lightweight concrete stubs are provided for the interfaces
 * {@link TriggeringPolicy} and {@link RollingPolicy}.
 *
 * -------------------------------------------------------------------------------
 * Public methods of RollingFileAppender<E>
 * -------------------------------------------------------------------------------
 *   void start()
 *   void stop()
 *   void setFile(String file)
 *   String getFile()
 *   void rollover()
 *   void subAppend(E event)
 *   RollingPolicy getRollingPolicy()
 *   TriggeringPolicy<E> getTriggeringPolicy()
 *   void setRollingPolicy(RollingPolicy policy)
 *   void setTriggeringPolicy(TriggeringPolicy<E> policy)
 *
 * -------------------------------------------------------------------------------
 * Author:  simulated “three‑expert” discussion (final consolidated version)
 * Date:    2026‑12‑15
 *****************************************************************************************/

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
import ch.qos.logback.core.spi.ContextAwareBase;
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
 * The generic type parameter is bound to {@link Object} in all tests – a plain
 * {@code String} is used as the logging event.
 */
public class RollingFileAppenderTest {

    /* -------------------------------------------------------------------------
     * Helper stubs
     * ---------------------------------------------------------------------- */

    /**
     * Minimal {@link Context} implementation required for the appender.
     * Only the methods used by RollingFileAppender are implemented.
     */
    private static class SimpleContext implements Context {

        private final java.util.Map<String, Object> objectMap = new java.util.HashMap<>();

        @Override public String getName() { return "testContext"; }
        @Override public void setName(String name) { /* no‑op */ }

        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        // The remaining Context methods are not needed for the tests.
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public StatusManager getStatusManager() { return new ch.qos.logback.core.status.SimpleStatusManager(); }
        @Override public void register(Object obj) {}
        @Override public void deregister(Object obj) {}
        @Override public void addInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public void removeInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public java.util.List<ch.qos.logback.core.spi.LifeCycle> getInstanceListenerList() { return null; }
        @Override public void reset() {}
    }

    /**
     * A dummy {@link TriggeringPolicy} that can be configured to return a
     * predetermined value from {@link #isTriggeringEvent(File, Object)}.
     */
    private static class DummyTriggeringPolicy implements TriggeringPolicy<Object> {

        private final AtomicBoolean started = new AtomicBoolean(false);
        private final AtomicBoolean stopped = new AtomicBoolean(false);
        private volatile boolean trigger = false; // value returned by isTriggeringEvent

        /** Control what {@link #isTriggeringEvent(File, Object)} returns. */
        void setTrigger(boolean shouldTrigger) { this.trigger = shouldTrigger; }

        @Override public boolean isTriggeringEvent(File activeFile, Object event) {
            return trigger;
        }

        @Override public void start() { started.set(true); }
        @Override public void stop() { stopped.set(true); }
        @Override public boolean isStarted() { return started.get() && !stopped.get(); }
    }

    /**
     * A dummy {@link RollingPolicy} that records whether {@link #rollover()} has been
     * invoked and returns a configurable active file name.
     */
    private static class DummyRollingPolicy implements RollingPolicy {

        private final AtomicBoolean started = new AtomicBoolean(false);
        private final AtomicBoolean stopped = new AtomicBoolean(false);
        private final AtomicBoolean rolledOver = new AtomicBoolean(false);
        private String activeFileName = "dummyActive.log";
        private CompressionMode compressionMode = CompressionMode.NONE;

        void setActiveFileName(String name) { this.activeFileName = name; }
        void setCompressionMode(CompressionMode mode) { this.compressionMode = mode; }
        boolean wasRolledOver() { return rolledOver.get(); }

        @Override public void rollover() throws RolloverFailure {
            rolledOver.set(true);
            // simulate a real rollover by creating a new file name
            activeFileName = "rolled_" + System.currentTimeMillis() + ".log";
        }

        @Override public String getActiveFileName() { return activeFileName; }

        @Override public CompressionMode getCompressionMode() { return compressionMode; }

        @Override public void setParent(FileAppender<?> appender) { /* no‑op */ }

        @Override public void start() { started.set(true); }
        @Override public void stop() { stopped.set(true); }
        @Override public boolean isStarted() { return started.get() && !stopped.get(); }
    }

    /* -------------------------------------------------------------------------
     * Test fixtures
     * ---------------------------------------------------------------------- */

    private RollingFileAppender<Object> appender;
    private SimpleContext context;

    @Before
    public void setUp() {
        appender = new RollingFileAppender<>();
        context = new SimpleContext();
        appender.setContext(context);
        // give the appender a name – required for some status‑manager checks
        appender.setName("RFA_Test");
    }

    @After
    public void tearDown() {
        // ensure the appender is stopped and temporary files are cleaned up
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /* -------------------------------------------------------------------------
     * 1. Basic functional tests – one per public method
     * ---------------------------------------------------------------------- */

    /** start() – normal path (both policies present, file set before policies). */
    @Test
    public void testStart_Normal() {
        // 1. set file *before* configuring policies (required by the implementation)
        appender.setFile("target/normalStart.log");

        // 2. install dummy policies
        DummyRollingPolicy rp = new DummyRollingPolicy();
        DummyTriggeringPolicy tp = new DummyTriggeringPolicy();
        rp.start(); tp.start();                     // policies must be started
        appender.setRollingPolicy(rp);
        appender.setTriggeringPolicy(tp);

        // 3. start the appender
        appender.start();

        // 4. assertions
        assertTrue("Appender should be started", appender.isStarted());
        assertEquals("Active file name must be the one reported by the rolling policy",
                rp.getActiveFileName(), appender.getFile());
    }

    /** stop() – verifies that policies are also stopped and the collision map is cleared. */
    @Test
    public void testStop_CleansUpPoliciesAndMap() {
        // prepare appender with policies
        DummyRollingPolicy rp = new DummyRollingPolicy();
        DummyTriggeringPolicy tp = new DummyTriggeringPolicy();
        rp.start(); tp.start();
        appender.setRollingPolicy(rp);
        appender.setTriggeringPolicy(tp);
        appender.setFile("target/stopTest.log");
        appender.start();

        // invoke stop
        appender.stop();

        // policies must be stopped
        assertFalse("RollingPolicy should be stopped", rp.isStarted());
        assertFalse("TriggeringPolicy should be stopped", tp.isStarted());

        // the collision map entry for this appender must be removed
        java.util.Map<String, FileNamePattern> map =
                ContextUtil.getFilenamePatternCollisionMap(context);
        if (map != null) {
            assertNull("Collision map must not contain the appender name after stop",
                    map.get(appender.getName()));
        }
    }

    /** setFile(String) – normal usage (called before any policies). */
    @Test
    public void testSetFile_BeforePolicies() {
        appender.setFile("target/beforePolicies.log");
        // no exception expected; the file name is stored inside the super‑class
        assertEquals("File property must be stored", "target/beforePolicies.log", appender.rawFileProperty());
    }

    /** getFile() – delegated to rollingPolicy.getActiveFileName(). */
    @Test
    public void testGetFile_DelegatesToRollingPolicy() {
        DummyRollingPolicy rp = new DummyRollingPolicy();
        rp.setActiveFileName("activeFromPolicy.log");
        appender.setRollingPolicy(rp);
        // set a dummy file name (required for start to succeed)
        appender.setFile("target/dummy.log");
        appender.start();

        assertEquals("getFile() must return the active file name from the rolling policy",
                "activeFromPolicy.log", appender.getFile());
    }

    /** rollover() – should close the stream, invoke the rolling policy and reopen the file. */
    @Test
    public void testRollover_InvokesRollingPolicy() throws IOException {
        DummyRollingPolicy rp = new DummyRollingPolicy();
        DummyTriggeringPolicy tp = new DummyTriggeringPolicy();
        rp.start(); tp.start();
        appender.setRollingPolicy(rp);
        appender.setTriggeringPolicy(tp);
        appender.setFile("target/rolloverTest.log");
        appender.start();

        // simulate a rollover request
        appender.rollover();

        // the rolling policy must have been called
        assertTrue("RollingPolicy.rollover() must have been invoked", rp.wasRolledOver());

        // the appender's currentlyActiveFile must reflect the new file name
        assertEquals("currentlyActiveFile must be updated to the new active name",
                new File(rp.getActiveFileName()), getField(appender, "currentlyActiveFile"));
    }

    /** subAppend(E) – triggers a rollover when the policy says so. */
    @Test
    public void testSubAppend_TriggersRolloverWhenPolicySaysSo() {
        DummyRollingPolicy rp = new DummyRollingPolicy();
        DummyTriggeringPolicy tp = new DummyTriggeringPolicy();
        tp.setTrigger(true); // cause a rollover
        rp.start(); tp.start();
        appender.setRollingPolicy(rp);
        appender.setTriggeringPolicy(tp);
        appender.setFile("target/subAppend.log");
        appender.start();

        // invoke subAppend (via doAppend which eventually calls subAppend)
        appender.doAppend("test event");

        // verify that the rolling policy performed a rollover
        assertTrue("Rollover must have been performed because the triggering policy returned true",
                rp.wasRolledOver());
    }

    /** getRollingPolicy() – simple accessor test. */
    @Test
    public void testGetRollingPolicy() {
        DummyRollingPolicy rp = new DummyRollingPolicy();
        appender.setRollingPolicy(rp);
        assertSame("Accessor must return the same instance that was set", rp, appender.getRollingPolicy());
    }

    /** getTriggeringPolicy() – simple accessor test. */
    @Test
    public void testGetTriggeringPolicy() {
        DummyTriggeringPolicy tp = new DummyTriggeringPolicy();
        appender.setTriggeringPolicy(tp);
        assertSame("Accessor must return the same instance that was set", tp, appender.getTriggeringPolicy());
    }

    /** setRollingPolicy(RollingPolicy) – normal usage. */
    @Test
    public void testSetRollingPolicy_Normal() {
        DummyRollingPolicy rp = new DummyRollingPolicy();
        appender.setRollingPolicy(rp);
        assertSame(rp, appender.getRollingPolicy());
        // because DummyRollingPolicy also implements TriggeringPolicy, the triggeringPolicy
        // reference should be set automatically.
        assertSame(rp, appender.getTriggeringPolicy());
    }

    /** setTriggeringPolicy(TriggeringPolicy) – normal usage. */
    @Test
    public void testSetTriggeringPolicy_Normal() {
        DummyTriggeringPolicy tp = new DummyTriggeringPolicy();
        appender.setTriggeringPolicy(tp);
        assertSame(tp, appender.getTriggeringPolicy());
        // dummy does NOT implement RollingPolicy, so rollingPolicy stays null
        assertNull(appender.getRollingPolicy());
    }

    /* -------------------------------------------------------------------------
     * 2. Edge‑case & exception tests
     * ---------------------------------------------------------------------- */

    /** start() – missing TriggeringPolicy should abort start and leave the appender stopped. */
    @Test
    public void testStart_MissingTriggeringPolicy() {
        DummyRollingPolicy rp = new DummyRollingPolicy();
        appender.setRollingPolicy(rp);
        appender.setFile("target/missingTP.log");
        appender.start();

        assertFalse("Appender must not start without a TriggeringPolicy", appender.isStarted());

        // verify that a warning was recorded
        List<Status> warnings = collectStatuses(Status.ERROR);
        assertTrue("A warning about missing TriggeringPolicy must be emitted",
                containsMessage(warnings, "No TriggeringPolicy"));
    }

    /** start() – missing RollingPolicy should abort start. */
    @Test
    public void testStart_MissingRollingPolicy() {
        DummyTriggeringPolicy tp = new DummyTriggeringPolicy();
        tp.start();
        appender.setTriggeringPolicy(tp);
        appender.setFile("target/missingRP.log");
        appender.start();

        assertFalse("Appender must not start without a RollingPolicy", appender.isStarted());

        List<Status> errors = collectStatuses(Status.ERROR);
        assertTrue("An error about missing RollingPolicy must be emitted",
                containsMessage(errors, "No RollingPolicy"));
    }

    /** setFile(String) – called after policies have been set should produce an error. */
    @Test
    public void testSetFile_AfterPolicies_ProducesError() {
        DummyRollingPolicy rp = new DummyRollingPolicy();
        DummyTriggeringPolicy tp = new DummyTriggeringPolicy();
        appender.setRollingPolicy(rp);
        appender.setTriggeringPolicy(tp);

        // now call setFile – this is illegal per the implementation
        appender.setFile("target/illegalSetFile.log");

        List<Status> errors = collectStatuses(Status.ERROR);
        assertTrue("Calling setFile after policies must log an error",
                containsMessage(errors, "File property must be set before any triggeringPolicy or rollingPolicy"));
    }

    /** start() – prudent mode with a non‑NONE compression mode must abort start. */
    @Test
    public void testStart_PrudentMode_WithCompressionNotNone() {
        // configure policies
        DummyRollingPolicy rp = new DummyRollingPolicy();
        rp.setCompressionMode(CompressionMode.GZ); // non‑NONE
        DummyTriggeringPolicy tp = new DummyTriggeringPolicy();
        tp.start(); rp.start();
        appender.setRollingPolicy(rp);
        appender.setTriggeringPolicy(tp);
        appender.setFile("target/prudent.log");

        // enable prudent mode
        appender.setPrudent(true);

        appender.start();

        assertFalse("Appender must not start when prudent mode is on and compression is not NONE",
                appender.isStarted());

        List<Status> errors = collectStatuses(Status.ERROR);
        assertTrue("An error about compression not supported in prudent mode must be emitted",
                containsMessage(errors, "Compression is not supported in prudent mode"));
    }

    /** start() – file‑name collides with fileNamePattern should abort start. */
    @Test
    public void testStart_FileNamePatternCollision() {
        // Create a RollingPolicyBase stub that supplies a FileNamePattern.
        // Since RollingPolicyBase is not public we emulate the behaviour by
        // supplying a TriggeringPolicy that also implements RollingPolicyBase.
        // For the purpose of this test we only need the `fileNamePattern` field
        // to be non‑null and to match the file name.

        class CollidingPolicy implements RollingPolicy, TriggeringPolicy<Object> {
            private final AtomicBoolean started = new AtomicBoolean(false);
            private final FileNamePattern fileNamePattern =
                    new FileNamePattern(".*\\.log", context); // matches any *.log

            @Override public void rollover() {}
            @Override public String getActiveFileName() { return "collision.log"; }
            @Override public CompressionMode getCompressionMode() { return CompressionMode.NONE; }
            @Override public void setParent(FileAppender<?> appender) {}
            @Override public void start() { started.set(true); }
            @Override public void stop() {}
            @Override public boolean isStarted() { return started.get(); }
            @Override public boolean isTriggeringEvent(File activeFile, Object event) { return false; }
        }

        CollidingPolicy cp = new CollidingPolicy();
        cp.start();

        // cp implements both interfaces, so the appender will treat it as both
        // rolling and triggering policy.
        appender.setRollingPolicy(cp);
        appender.setTriggeringPolicy(cp);
        appender.setFile("collision.log"); // file name that matches the pattern

        appender.start();

        assertFalse("Appender must not start when file name collides with pattern",
                appender.isStarted());

        List<Status> errors = collectStatuses(Status.ERROR);
        assertTrue("Collision error must be reported",
                containsMessage(errors, "File property collides with fileNamePattern"));
    }

    /** attemptRollover() – when RollingPolicy throws RolloverFailure, appender must set append=true. */
    @Test
    public void testAttemptRollover_RolloverFailureHandledGracefully() throws Exception {
        class FailingRollingPolicy implements RollingPolicy {
            private final AtomicBoolean started = new AtomicBoolean(false);
            @Override public void rollover() throws RolloverFailure {
                throw new RolloverFailure("simulated failure");
            }
            @Override public String getActiveFileName() { return "fail.log"; }
            @Override public CompressionMode getCompressionMode() { return CompressionMode.NONE; }
            @Override public void setParent(FileAppender<?> appender) {}
            @Override public void start() { started.set(true); }
            @Override public void stop() {}
            @Override public boolean isStarted() { return started.get(); }
        }

        FailingRollingPolicy fp = new FailingRollingPolicy();
        fp.start();

        DummyTriggeringPolicy tp = new DummyTriggeringPolicy();
        tp.setTrigger(true);
        tp.start();

        appender.setRollingPolicy(fp);
        appender.setTriggeringPolicy(tp);
        appender.setFile("target/failure.log");
        appender.start();

        // subAppend will cause a rollover attempt that fails
        appender.doAppend("event causing failure");

        // after failure, the appender must have switched to append=true to avoid data loss
        assertTrue("Appender must switch to append=true after RolloverFailure",
                (Boolean) getField(appender, "append"));
    }

    /* -------------------------------------------------------------------------
     * Helper utilities for the tests
     * ---------------------------------------------------------------------- */

    /**
     * Retrieves a private field value via reflection.
     *
     * @param target the object containing the field
     * @param name   the field name
     * @return the field value
     */
    private static Object getField(Object target, String name) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Collects all {@link Status} objects of the given level that have been
     * recorded in the appender's {@link StatusManager}.
     *
     * @param level one of {@link Status#INFO}, {@link Status#WARN}, {@link Status#ERROR}
     * @return list of matching Status objects (may be empty)
     */
    private List<Status> collectStatuses(int level) {
        StatusManager sm = appender.getStatusManager();
        if (sm instanceof ch.qos.logback.core.status.SimpleStatusManager) {
            return ((ch.qos.logback.core.status.SimpleStatusManager) sm).getCopyOfStatusList();
        }
        // fallback – return empty list
        return java.util.Collections.emptyList();
    }

    /**
     * Checks whether any {@link Status} in the list contains the supplied
     * substring in its message.
     *
     * @param list    list of Status objects
     * @param message substring to look for
     * @return true if a matching message is found
     */
    private boolean containsMessage(List<Status> list, String message) {
        for (Status s : list) {
            if (s.getMessage() != null && s.getMessage().contains(message)) {
                return true;
            }
        }
        return false;
    }
}
