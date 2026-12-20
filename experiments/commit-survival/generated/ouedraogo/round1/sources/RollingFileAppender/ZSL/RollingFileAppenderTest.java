package ch.qos.logback.core.rolling;
import ch.qos.logback.core.Layout;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.layout.Layout;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.LogbackException;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RollingFileAppenderTest {

    /** -----------------------------------------------------------------------
     *  Minimal in‑memory Context implementation.  Only the methods required by
     *  the appender are implemented.
     *  --------------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final List<Status> statusList = new ArrayList<>();
        private String name = "testContext";

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }

        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public void addStatus(Status status) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }

        // --------------------------------------------------------------------
        // The remaining Context methods are not used by the tests; they are
        // supplied with empty implementations to satisfy the interface.
        // --------------------------------------------------------------------
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return this; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public StatusManager getStatusManager() { return null; }
        @Override public void addFilter(Filter filter) {}
        @Override public void clearAllFilters() {}
        @Override public List<Filter> getCopyOfAttachedFiltersList() { return Collections.emptyList(); }
        @Override public FilterReply getFilterChainDecision(Object event) { return FilterReply.NEUTRAL; }
    }

    /** -----------------------------------------------------------------------
     *  Very small RollingPolicy implementation that also lets us verify that
     *  the appender calls the expected methods.
     *  --------------------------------------------------------------------- */
    private static class SimpleRollingPolicy implements RollingPolicy {

        private final List<String> rolloverCalls = new ArrayList<>();
        private String activeFileName;
        private final CompressionMode compressionMode;
        private boolean started = false;
        private FileAppender<?> parent;

        SimpleRollingPolicy(String initialFileName, CompressionMode compressionMode) {
            this.activeFileName = initialFileName;
            this.compressionMode = compressionMode;
        }

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        @Override
        public void rollover() throws RolloverFailure {
            rolloverCalls.add(activeFileName);
            // simulate a new file name after rollover
            activeFileName = activeFileName + ".1";
        }

        @Override public String getActiveFileName() { return activeFileName; }
        @Override public CompressionMode getCompressionMode() { return compressionMode; }
        @Override public void setParent(FileAppender<?> appender) { this.parent = appender; }

        List<String> getRolloverCalls() { return rolloverCalls; }
    }

    /** -----------------------------------------------------------------------
     *  Simple TriggeringPolicy that can be configured to trigger (or not) and
     *  to report its started state.
     *  --------------------------------------------------------------------- */
    private static class SimpleTriggeringPolicy implements TriggeringPolicy<String> {

        private final boolean trigger;
        private boolean started = false;
        private final List<File> receivedFiles = new ArrayList<>();

        SimpleTriggeringPolicy(boolean trigger) { this.trigger = trigger; }

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        @Override
        public boolean isTriggeringEvent(File activeFile, String event) {
            receivedFiles.add(activeFile);
            return trigger;
        }

        List<File> getReceivedFiles() { return receivedFiles; }
    }

    /** -----------------------------------------------------------------------
     *  Subclass of RollingFileAppender that captures calls to addError,
     *  addWarn and addInfo so that the test can assert on the generated messages.
     *  --------------------------------------------------------------------- */
    private static class TestableRollingFileAppender extends RollingFileAppender<String> {

        private final List<String> errors = new ArrayList<>();
        private final List<String> warns = new ArrayList<>();
        private final List<String> infos = new ArrayList<>();

        TestableRollingFileAppender() {
            // ensure a fresh context for every instance
            setContext(new SimpleContext());
        }

        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable t) { errors.add(msg + " (" + t + ")"); }

        @Override public void addWarn(String msg) { warns.add(msg); }
        @Override public void addWarn(String msg, Throwable t) { warns.add(msg + " (" + t + ")"); }

        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable t) { infos.add(msg + " (" + t + ")"); }

        List<String> getErrors() { return errors; }
        List<String> getWarns() { return warns; }
        List<String> getInfos() { return infos; }
    }

    private TestableRollingFileAppender appender;
    private File tempFile;

    @Before
    public void setUp() throws IOException {
        tempFile = File.createTempFile("RFA_test", ".log");
        tempFile.deleteOnExit();

        appender = new TestableRollingFileAppender();
        // give the appender a deterministic name – used for the collision map
        appender.setName("myAppender");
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

    /** ---------------------------------------------------------------
     *  1. start() must refuse to start when no TriggeringPolicy is set.
     *  ------------------------------------------------------------ */
    @Test
    public void startFailsWhenNoTriggeringPolicy() {
        SimpleRollingPolicy rp = new SimpleRollingPolicy(tempFile.getAbsolutePath(), CompressionMode.NONE);
        rp.start();
        appender.setRollingPolicy(rp);          // only rolling policy, no triggering policy

        appender.start();

        assertFalse("Appender should not be started", appender.isStarted());
        assertThat(appender.getWarns(), hasItem(containsString("No TriggeringPolicy")));
    }

    /** ---------------------------------------------------------------
     *  2. start() must refuse to start when the TriggeringPolicy has not
     *     been started.
     *  ------------------------------------------------------------ */
    @Test
    public void startFailsWhenTriggeringPolicyNotStarted() {
        SimpleRollingPolicy rp = new SimpleRollingPolicy(tempFile.getAbsolutePath(), CompressionMode.NONE);
        rp.start();

        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy(false);
        // deliberately do NOT call tp.start()
        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(rp);

        appender.start();

        assertFalse(appender.isStarted());
        assertThat(appender.getWarns(), hasItem(containsString("TriggeringPolicy has not started")));
    }

    /** ---------------------------------------------------------------
     *  3. start() must refuse to start when no RollingPolicy is set.
     *  ------------------------------------------------------------ */
    @Test
    public void startFailsWhenNoRollingPolicy() {
        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy(false);
        tp.start();

        appender.setTriggeringPolicy(tp);   // rolling policy missing
        appender.start();

        assertFalse(appender.isStarted());
        assertThat(appender.getErrors(), hasItem(containsString("No RollingPolicy")));
    }

    /** ---------------------------------------------------------------
     *  4. Successful start – verifies that append mode is forced to true,
     *     that the active file is recorded and that an info message is
     *     emitted.
     *  ------------------------------------------------------------ */
    @Test
    public void startSucceedsAndForcesAppend() {
        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy(false);
        tp.start();

        SimpleRollingPolicy rp = new SimpleRollingPolicy(tempFile.getAbsolutePath(), CompressionMode.NONE);
        rp.start();

        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(rp);
        // explicitly request non‑append mode to trigger the warning
        appender.setAppend(false);

        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        assertTrue("Append mode must be forced to true", appender.isAppend());
        assertEquals("Active file must match RollingPolicy's file",
                tempFile.getAbsolutePath(), appender.getFile());

        // an info message containing the active file name should have been logged
        assertThat(appender.getInfos(),
                hasItem(containsString("Active log file name: " + tempFile.getAbsolutePath())));
    }

    /** ---------------------------------------------------------------
     *  5. Setting the file after a policy has been attached must generate an
     *     error (late file setting).
     *  ------------------------------------------------------------ */
    @Test
    public void setFileLateProducesError() {
        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy(false);
        tp.start();

        SimpleRollingPolicy rp = new SimpleRollingPolicy(tempFile.getAbsolutePath(), CompressionMode.NONE);
        rp.start();

        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(rp);
        appender.start();

        // now try to set the file – this should be rejected
        appender.setFile("someOtherFile.log");

        assertThat(appender.getErrors(),
                hasItem(containsString("File property must be set before any triggeringPolicy or rollingPolicy properties")));
    }

    /** ---------------------------------------------------------------
     *  6. getFile() must delegate to the RollingPolicy.
     *  ------------------------------------------------------------ */
    @Test
    public void getFileDelegatesToRollingPolicy() {
        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy(false);
        tp.start();

        SimpleRollingPolicy rp = new SimpleRollingPolicy(tempFile.getAbsolutePath(), CompressionMode.NONE);
        rp.start();

        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(rp);
        appender.start();

        assertEquals("getFile() must return the active file name from RollingPolicy",
                tempFile.getAbsolutePath(), appender.getFile());
    }

    /** ---------------------------------------------------------------
     *  7. rollover() must invoke the RollingPolicy and then re‑open the file.
     *  ------------------------------------------------------------ */
    @Test
    public void rolloverInvokesPolicyAndReopensFile() throws Exception {
        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy(false);
        tp.start();

        SimpleRollingPolicy rp = new SimpleRollingPolicy(tempFile.getAbsolutePath(), CompressionMode.NONE);
        rp.start();

        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(rp);
        appender.start();

        // pre‑condition: no rollovers yet
        assertTrue(rp.getRolloverCalls().isEmpty());

        // invoke rollover
        appender.rollover();

        // verify that the policy was called exactly once
        assertEquals(1, rp.getRolloverCalls().size());
        // after rollover, the active file name must have been updated (".1" suffix)
        assertTrue(appender.getFile().endsWith(".1"));
    }

    /** ---------------------------------------------------------------
     *  8. subAppend() must trigger a rollover when the triggering policy
     *     signals it.
     *  ------------------------------------------------------------ */
    @Test
    public void subAppendTriggersRolloverWhenPolicySaysSo() {
        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy(true); // will trigger
        tp.start();

        SimpleRollingPolicy rp = new SimpleRollingPolicy(tempFile.getAbsolutePath(), CompressionMode.NONE);
        rp.start();

        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(rp);
        appender.start();

        // invoke the public API that eventually calls subAppend
        appender.doAppend("some event");

        // the triggering policy should have received the active file reference
        assertEquals(1, tp.getReceivedFiles().size());

        // the rolling policy should have performed exactly one rollover
        assertEquals(1, rp.getRolloverCalls().size());
    }

    /** ---------------------------------------------------------------
     *  9. stop() must clean the filename‑pattern collision map.
     *  ------------------------------------------------------------ */
    @Test
    public void stopRemovesEntryFromCollisionMap() {
        // Prepare the collision map with an entry for this appender name
        SimpleContext ctx = (SimpleContext) appender.getContext();
        Map<String, FileNamePattern> map = ContextUtil.getFilenamePatternCollisionMap(ctx);
        if (map == null) {
            // create a map if the ContextUtil implementation returns null
            map = new HashMap<>();
            ctx.putObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP, map);
        }
        map.put(appender.getName(), new FileNamePattern("test-%d{yyyy-MM-dd}.log", ctx));

        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy(false);
        tp.start();
        SimpleRollingPolicy rp = new SimpleRollingPolicy(tempFile.getAbsolutePath(), CompressionMode.NONE);
        rp.start();

        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(rp);
        appender.start();

        // Ensure the map contains the entry before stopping
        assertTrue(map.containsKey(appender.getName()));

        appender.stop();

        // After stop the entry must be removed
        assertFalse("Collision map must not contain the appender name after stop", map.containsKey(appender.getName()));
    }

    /** ---------------------------------------------------------------
     *  10. When prudent mode is enabled, a non‑null file property is cleared
     *      and compression mode other than NONE aborts start().
     *  ------------------------------------------------------------ */
    @Test
    public void prudentModeHandlesFileAndCompression() {
        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy(false);
        tp.start();

        // compression mode other than NONE should abort start
        SimpleRollingPolicy rp = new SimpleRollingPolicy(tempFile.getAbsolutePath(), CompressionMode.GZ);
        rp.start();

        appender.setTriggeringPolicy(tp);
        appender.setRollingPolicy(rp);
        appender.setPrudent(true);
        appender.setFile("shouldBeClearedBecausePrudent"); // set a file before start

        appender.start();

        // start must have failed – appender not started and an error recorded
        assertFalse(appender.isStarted());
        assertThat(appender.getErrors(),
                hasItem(containsString("Compression is not supported in prudent mode")));
        // The file property must have been cleared (rawFileProperty returns null)
        assertNull("File property must be cleared in prudent mode", appender.rawFileProperty());
    }
}
