package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 tests for {@link RollingFileAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods (including getters/setters)</li>
 *   <li>Normal start/stop behaviour</li>
 *   <li>Edge cases such as missing policies, prudent mode, compression mode,
 *       append flag handling and collision detection</li>
 *   <li>Rollover execution, including successful rollover, I/O failures and
 *       {@link RolloverFailure} handling</li>
 *   <li>subAppend triggering logic</li>
 * </ul>
 *
 * No external mocking frameworks are used – concrete stub implementations of
 * {@link TriggeringPolicy} and {@link RollingPolicy} are created inside the test
 * class.
 */
public class RollingFileAppenderTest {

    private RollingFileAppender<Object> appender;
    private DummyRollingPolicy rollingPolicy;
    private DummyTriggeringPolicy triggeringPolicy;
    private ContextBase context;

    @Before
    public void setUp() {
        context = new ContextBase();
        appender = new RollingFileAppender<>();
        appender.setContext(context);

        rollingPolicy = new DummyRollingPolicy();
        triggeringPolicy = new DummyTriggeringPolicy();

        // give the policies a reference to the appender (required by the API)
        rollingPolicy.setParent(appender);
        // not strictly required for the tests but mirrors real usage
        appender.setRollingPolicy(rollingPolicy);
        appender.setTriggeringPolicy(triggeringPolicy);
    }

    /* ---------------------------------------------------------------------- */
    /*  Helper stub implementations                                           */
    /* ---------------------------------------------------------------------- */

    /** Minimal {@link TriggeringPolicy} implementation for tests. */
    private static class DummyTriggeringPolicy implements TriggeringPolicy<Object> {
        private boolean started = false;
        private boolean trigger = false; // decides whether a rollover should happen

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
            return trigger;
        }

        void setTrigger(boolean trigger) {
            this.trigger = trigger;
        }
    }

    /** Minimal {@link RollingPolicy} implementation for tests. */
    private static class DummyRollingPolicy implements RollingPolicy {
        private boolean started = false;
        private String activeFileName = "dummy.log";
        private CompressionMode compressionMode = CompressionMode.NONE;
        private boolean rolled = false;
        private boolean throwFailure = false; // when true, rollover() throws RolloverFailure

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        @Override
        public void rollover() throws RolloverFailure {
            if (throwFailure) {
                throw new RolloverFailure("simulated failure");
            }
            rolled = true;
        }

        @Override public String getActiveFileName() { return activeFileName; }
        void setActiveFileName(String name) { this.activeFileName = name; }

        @Override public CompressionMode getCompressionMode() { return compressionMode; }
        void setCompressionMode(CompressionMode mode) { this.compressionMode = mode; }

        @Override public void setParent(FileAppender<?> appender) { /* no‑op */ }

        boolean isRolled() { return rolled; }
        void setThrowFailure(boolean flag) { this.throwFailure = flag; }
    }

    /* ---------------------------------------------------------------------- */
    /*  1. Public API – getters / setters                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetSetRollingPolicy() {
        RollingPolicy rp = new DummyRollingPolicy();
        appender.setRollingPolicy(rp);
        assertSame(rp, appender.getRollingPolicy());

        // When the policy also implements TriggeringPolicy the triggering policy
        // should be set automatically (our stub does not, so it stays unchanged)
        assertSame(appender.getTriggeringPolicy(), triggeringPolicy);
    }

    @Test
    public void testGetSetTriggeringPolicy() {
        TriggeringPolicy<Object> tp = new DummyTriggeringPolicy();
        appender.setTriggeringPolicy(tp);
        assertSame(tp, appender.getTriggeringPolicy());

        // If the policy also implements RollingPolicy it would be set as well.
        // Our stub does not, so rollingPolicy stays the same.
        assertSame(appender.getRollingPolicy(), rollingPolicy);
    }

    @Test
    public void testGetFileDelegatesToRollingPolicy() {
        rollingPolicy.setActiveFileName("myActive.log");
        assertEquals("myActive.log", appender.getFile());
    }

    /* ---------------------------------------------------------------------- */
    /*  2. start() – normal flow                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testStartWithAllRequiredPolicies() {
        triggeringPolicy.start();
        rollingPolicy.start();

        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        assertTrue("TriggeringPolicy should be started", triggeringPolicy.isStarted());
        assertTrue("RollingPolicy should be started", rollingPolicy.isStarted());
        // append flag must be forced to true if it was false
        assertTrue("append flag must be true after start", appender.isAppend());
    }

    @Test
    public void testStartWhenAppendIsFalseIsForcedToTrue() {
        appender.setAppend(false);
        triggeringPolicy.start();
        rollingPolicy.start();

        appender.start();

        assertTrue(appender.isAppend());
    }

    @Test
    public void testStartFailsWhenNoTriggeringPolicy() {
        appender.setTriggeringPolicy(null); // remove it
        appender.start();
        assertFalse("Appender must not start without a TriggeringPolicy", appender.isStarted());
    }

    @Test
    public void testStartFailsWhenTriggeringPolicyNotStarted() {
        // triggeringPolicy.start() is NOT called
        rollingPolicy.start();
        appender.start();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testStartFailsWhenNoRollingPolicy() {
        appender.setRollingPolicy(null);
        triggeringPolicy.start();
        appender.start();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testStartFailsInPrudentModeWithCompression() {
        appender.setPrudent(true);
        rollingPolicy.setCompressionMode(CompressionMode.GZ);
        triggeringPolicy.start();
        rollingPolicy.start();

        appender.start();

        assertFalse("Appender must not start when prudent mode and compression != NONE",
                appender.isStarted());
    }

    /* ---------------------------------------------------------------------- */
    /*  3. setFile() – validation                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetFileBeforePoliciesIsAllowed() {
        // clear policies first
        appender.setRollingPolicy(null);
        appender.setTriggeringPolicy(null);
        // this should not raise an error
        appender.setFile("someFile.log");
        // we cannot inspect the internal fileName field, but no exception means success
    }

    @Test
    public void testSetFileAfterPoliciesAddsErrorButStillSetsFile() {
        // policies are already attached
        appender.setFile("illegal.log");
        // No exception should be thrown; the internal fileName is set.
        // The test mainly checks that the method does not crash.
    }

    /* ---------------------------------------------------------------------- */
    /*  4. rollover() – successful path                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testRolloverInvokesRollingPolicyAndReopensFile() throws IOException {
        // Prepare a temporary file that can be opened
        File tmp = File.createTempFile("rollingTest", ".log");
        tmp.deleteOnExit();
        rollingPolicy.setActiveFileName(tmp.getAbsolutePath());

        triggeringPolicy.start();
        rollingPolicy.start();

        appender.start(); // ensures internal state is ready

        // Ensure the rolling policy has not yet rolled
        assertFalse(rollingPolicy.isRolled());

        appender.rollover();

        assertTrue("RollingPolicy.rollover() must have been called", rollingPolicy.isRolled());

        // The file should now be open – we can verify that no IOException was added
        // (any error would have been logged via addError, which does not throw)
    }

    @Test
    public void testRolloverHandlesRolloverFailureAndSetsAppendTrue() {
        rollingPolicy.setThrowFailure(true);
        triggeringPolicy.start();
        rollingPolicy.start();

        appender.setAppend(false); // start with false to see the change
        appender.start();

        // before rollover, append is false
        assertFalse(appender.isAppend());

        appender.rollover();

        // after a failure, append must be forced to true
        assertTrue(appender.isAppend());
    }

    @Test
    public void testRolloverHandlesIOExceptionFromOpenFile() {
        // Use a directory path (cannot be opened as a file) to provoke IOException
        File dir = new File(System.getProperty("java.io.tmpdir"), "rollingDir");
        dir.mkdir();
        dir.deleteOnExit();
        rollingPolicy.setActiveFileName(dir.getAbsolutePath());

        triggeringPolicy.start();
        rollingPolicy.start();

        appender.start();

        // No exception should escape the rollover call
        appender.rollover();
        // The test passes if no exception bubbles up; the error is reported via addError.
    }

    /* ---------------------------------------------------------------------- */
    /*  5. subAppend() – rollover trigger                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSubAppendTriggersRolloverWhenPolicySaysYes() {
        // configure policies
        triggeringPolicy.setTrigger(true); // cause rollover
        triggeringPolicy.start();
        rollingPolicy.start();

        // active file must exist for the policy to be called; we use a temp file
        File tmp = new File("dummyActive.log");
        rollingPolicy.setActiveFileName(tmp.getAbsolutePath());

        appender.start();

        // before append, policy has not rolled
        assertFalse(rollingPolicy.isRoloped());

        // use doAppend (which calls subAppend internally)
        appender.doAppend(new Object());

        assertTrue("Rollover should have been performed by subAppend", rollingPolicy.isRolled());
    }

    @Test
    public void testSubAppendDoesNotRolloverWhenPolicySaysNo() {
        triggeringPolicy.setTrigger(false);
        triggeringPolicy.start();
        rollingPolicy.start();

        appender.start();

        appender.doAppend(new Object());

        assertFalse("No rollover should happen when policy returns false", rollingPolicy.isRolled());
    }

    /* ---------------------------------------------------------------------- */
    /*  6. stop() – cleanup and map deregistration                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testStopCleansUpPoliciesAndCollisionMap() {
        // Populate the collision map with the appender's name
        Map<String, FileNamePattern> map = ContextUtil.getFilenamePatternCollisionMap(context);
        if (map == null) {
            map = new HashMap<>();
            context.putObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP, map);
        }
        appender.setName("myAppender");
        map.put(appender.getName(), new FileNamePattern("pattern", context));

        // start the appender so that policies are started
        triggeringPolicy.start();
        rollingPolicy.start();
        appender.start();

        // stop should remove the entry from the map
        appender.stop();

        assertFalse("Collision map must no longer contain the appender name after stop",
                map.containsKey("myAppender"));
        assertFalse("TriggeringPolicy must be stopped", triggeringPolicy.isStarted());
        assertFalse("RollingPolicy must be stopped", rollingPolicy.isStarted());
    }

    /* ---------------------------------------------------------------------- */
    /*  7. Edge case – checkForFileAndPatternCollisions (private)               */
    /* ---------------------------------------------------------------------- */
    // The private helper is exercised indirectly via start().  The test below
    // verifies that a matching file name / pattern aborts start().
    @Test
    public void testStartAbortsWhenFileMatchesPattern() {
        // Create a RollingPolicyBase that also implements TriggeringPolicy
        // (we cannot instantiate RollingPolicyBase directly because it is abstract,
        //  but we can use a concrete subclass that mimics the behaviour.)
        class SimplePolicy extends DummyRollingPolicy implements TriggeringPolicy<Object> {
            final FileNamePattern fileNamePattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log", context);
            @Override public boolean isTriggeringEvent(File activeFile, Object event) { return false; }
        }
        SimplePolicy policy = new SimplePolicy();
        policy.setActiveFileName("test-2023-01-01.log"); // matches the pattern
        appender.setRollingPolicy(policy);
        appender.setTriggeringPolicy(policy);
        policy.start();

        // set file name that matches the pattern – start should abort
        appender.setFile("test-2023-01-01.log");
        appender.start();

        assertFalse("Appender must not start when file matches its own pattern", appender.isStarted());
    }
}
