package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link RollingFileAppender}.
 *
 * <p>The suite exercises the public behaviour of the appender
 * (start/stop lifecycle, file handling, rollover logic and byte‑count
 * updating) using lightweight concrete implementations of the
 * {@link TriggeringPolicy} and {@link RollingPolicy} interfaces.
 *
 * <p>All helper classes are defined as static inner types so that no
 * external mocking framework is required – the tests construct real
 * objects only from the public API that is available in the supplied
 * source code.
 */
public class RollingFileAppenderTest {

    private static final String TMP_DIR = System.getProperty("java.io.tmpdir");
    private RollingFileAppender<String> appender;
    private SimpleTriggeringPolicy<String> triggeringPolicy;
    private SimpleRollingPolicy rollingPolicy;
    private SimpleLengthCounter lengthCounter;
    private Context context;

    @Before
    public void setUp() throws IOException {
        // a clean context (ContextBase is the standard concrete implementation)
        context = new ContextBase();

        // length counter used by both policies
        lengthCounter = new SimpleLengthCounter();

        // simple policies
        triggeringPolicy = new SimpleTriggeringPolicy<>(lengthCounter);
        rollingPolicy = new SimpleRollingPolicy(lengthCounter);

        // the appender under test
        appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setName("RFA-UT");
        appender.setTriggeringPolicy(triggeringPolicy);
        appender.setRollingPolicy(rollingPolicy);

        // set an initial file – this will be overridden by RollingPolicy#getActiveFileName()
        File initialFile = File.createTempFile("rfa-start-", ".log");
        initialFile.deleteOnExit();
        appender.setFile(initialFile.getAbsolutePath());
    }

    @After
    public void tearDown() {
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /** --------------------------------------------------------------------
     *  1.  start() – happy path
     *  --------------------------------------------------------------------
     */
    @Test
    public void testStartSuccess() {
        // prepare rolling policy to return a deterministic file name
        String activeFile = new File(TMP_DIR, "active.log").getAbsolutePath();
        rollingPolicy.setActiveFileName(activeFile);
        rollingPolicy.setCompressionMode(CompressionMode.NONE);

        // start the appender
        appender.start();

        // the appender must be started and the file name must be the one
        // supplied by the rolling policy
        assertTrue("Appender should be started", appender.isStarted());
        assertEquals("File name must be delegated to rolling policy", activeFile, appender.getFile());

        // length counter should have been initialised (file does not exist yet -> 0)
        assertEquals("Length counter should start at 0", 0L, lengthCounter.getLength());
    }

    /** --------------------------------------------------------------------
     *  2.  start() – missing triggering policy
     *  --------------------------------------------------------------------
     */
    @Test
    public void testStartFailsWhenNoTriggeringPolicy() {
        RollingFileAppender<String> a = new RollingFileAppender<>();
        a.setContext(context);
        a.setName("no-tp");
        a.setRollingPolicy(rollingPolicy);
        a.setFile("dummy.log");

        a.start();

        assertFalse("Appender must not start without a triggering policy", a.isStarted());
        // verify that a WARN status was recorded
        assertTrue(containsStatusWithLevel(a.getStatusManager(), Status.WARN));
    }

    /** --------------------------------------------------------------------
     *  3.  setFile() – illegal late setting (policy already present)
     *  --------------------------------------------------------------------
     */
    @Test
    public void testSetFileAfterPolicyAddsError() {
        // policy already set in setUp()
        appender.setFile("should‑fail.log");

        // an error status must have been added
        assertTrue(containsStatusWithLevel(appender.getStatusManager(), Status.ERROR));
    }

    /** --------------------------------------------------------------------
     *  4.  rollover() – normal flow (policy.rollover() and file reopening)
     *  --------------------------------------------------------------------
     */
    @Test
    public void testRolloverInvokesPolicyAndOpensNewFile() throws IOException {
        // first active file
        File first = File.createTempFile("rfa-first-", ".log");
        first.deleteOnExit();
        rollingPolicy.setActiveFileName(first.getAbsolutePath());

        // second file – will be used after rollover
        File second = File.createTempFile("rfa-second-", ".log");
        second.deleteOnExit();
        rollingPolicy.setNextFileName(second.getAbsolutePath());

        appender.start();

        // sanity check before rollover
        assertEquals(first.getAbsolutePath(), appender.getFile());

        // invoke rollover
        appender.rollover();

        // after rollover the active file name must be the second one
        assertEquals(second.getAbsolutePath(), appender.getFile());
        // policy must have recorded that rollover() was called
        assertTrue("RollingPolicy.rollover() must have been called", rollingPolicy.isRolloverCalled());
    }

    /** --------------------------------------------------------------------
     *  5.  subAppend() – triggering event causes rollover
     *  --------------------------------------------------------------------
     */
    @Test
    public void testSubAppendTriggersRolloverWhenPolicySaysYes() {
        // configure files
        File first = new File(TMP_DIR, "subappend-first.log");
        File second = new File(TMP_DIR, "subappend-second.log");
        rollingPolicy.setActiveFileName(first.getAbsolutePath());
        rollingPolicy.setNextFileName(second.getAbsolutePath());

        // make the triggering policy return true for the first event
        triggeringPolicy.setTriggerOnNextEvent(true);

        appender.start();

        // subAppend will be called via doAppend (the public method)
        appender.doAppend("some event");

        // after processing, the active file must have been switched
        assertEquals(second.getAbsolutePath(), appender.getFile());
        assertTrue("Rollover must have been performed", rollingPolicy.isRolloverCalled());
    }

    /** --------------------------------------------------------------------
     *  6.  updateByteCount() – null and non‑null payloads
     *  --------------------------------------------------------------------
     */
    @Test
    public void testUpdateByteCountHandlesNullAndCountsBytes() {
        appender.start(); // start to make lengthCounter non‑null

        // null array – should be ignored
        appender.updateByteCount(null);
        assertEquals(0L, lengthCounter.getLength());

        // non‑null payload
        byte[] payload = "hello".getBytes();
        appender.updateByteCount(payload);
        assertEquals(payload.length, lengthCounter.getLength());
    }

    /** --------------------------------------------------------------------
     *  7.  stop() – policies are stopped and map entry removed
     *  --------------------------------------------------------------------
     */
    @Test
    public void testStopCleansUpPoliciesAndContextMap() {
        // put an entry into the filename‑pattern collision map
        FileNamePattern fnp = new FileNamePattern("test-%d{yyyy-MM-dd}.log", context);
        ContextUtil.getFilenamePatternCollisionMap(context).put(appender.getName(), fnp);

        // start the appender so that policies are started
        rollingPolicy.setActiveFileName("dummy.log");
        appender.start();

        // stop the appender
        appender.stop();

        // both policies must be stopped
        assertFalse(triggeringPolicy.isStarted());
        assertFalse(rollingPolicy.isStarted());

        // the map entry must have been removed
        assertNull("Collision map entry must be removed after stop",
                ContextUtil.getFilenamePatternCollisionMap(context).get(appender.getName()));
    }

    // ------------------------------------------------------------------------
    // Helper methods & classes
    // ------------------------------------------------------------------------

    /** Returns true if the supplied {@link StatusManager} contains a status
     *  with the given level (WARN / ERROR). */
    private boolean containsStatusWithLevel(StatusManager sm, int level) {
        List<Status> statusList = sm.getCopyOfStatusList();
        for (Status s : statusList) {
            if (s.getLevel() == level) {
                return true;
            }
        }
        return false;
    }

    /** Simple {@link LengthCounter} implementation that records the total
     *  number of bytes added. */
    private static class SimpleLengthCounter implements LengthCounter {
        private long total = 0L;

        @Override
        public void add(long len) {
            total += len;
        }

        @Override
        public long getLength() {
            return total;
        }

        @Override
        public void reset() {
            total = 0L;
        }
    }

    /** Minimal {@link TriggeringPolicy} that can be instructed to fire on the
     *  next event. It also delegates the {@link LengthCounter}. */
    private static class SimpleTriggeringPolicy<E> implements TriggeringPolicy<E> {

        private final LengthCounter lengthCounter;
        private boolean started = false;
        private boolean triggerNext = false;

        SimpleTriggeringPolicy(LengthCounter lc) {
            this.lengthCounter = lc;
        }

        void setTriggerOnNextEvent(boolean trigger) {
            this.triggerNext = trigger;
        }

        @Override
        public LengthCounter getLengthCounter() {
            return lengthCounter;
        }

        @Override
        public boolean isTriggeringEvent(File activeFile, E event) {
            boolean result = triggerNext;
            // reset after first use to mimic a one‑shot trigger
            triggerNext = false;
            return result;
        }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }
    }

    /** Minimal {@link RollingPolicy} that records whether {@code rollover()}
     *  was invoked and can switch the active file name. */
    private static class SimpleRollingPolicy implements RollingPolicy {

        private final LengthCounter lengthCounter;
        private boolean started = false;
        private boolean rolloverCalled = false;
        private String activeFileName;
        private String nextFileName; // file name after rollover
        private CompressionMode compressionMode = CompressionMode.NONE;

        SimpleRollingPolicy(LengthCounter lc) {
            this.lengthCounter = lc;
        }

        void setActiveFileName(String name) {
            this.activeFileName = name;
        }

        void setNextFileName(String name) {
            this.nextFileName = name;
        }

        void setCompressionMode(CompressionMode mode) {
            this.compressionMode = mode;
        }

        boolean isRolloverCalled() {
            return rolloverCalled;
        }

        @Override
        public void rollover() throws RolloverFailure {
            rolloverCalled = true;
            // simulate a successful rollover by swapping the file name
            if (nextFileName != null) {
                activeFileName = nextFileName;
            }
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
            // not needed for the tests
        }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }
    }
}
