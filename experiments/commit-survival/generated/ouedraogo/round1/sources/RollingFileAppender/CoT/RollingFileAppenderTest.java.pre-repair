package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class RollingFileAppenderTest {

    private RollingFileAppender<Object> appender;
    private File tempFile;
    private SimpleRollingPolicy rollingPolicy;
    private SimpleTriggeringPolicy triggeringPolicy;

    // -------------------------------------------------------------------------
    // Helper implementations
    // -------------------------------------------------------------------------

    /**
     * Minimal {@link TriggeringPolicy} implementation that can be configured to
     * return a predefined value from {@link #isTriggeringEvent(File, Object)}.
     */
    private static class SimpleTriggeringPolicy implements TriggeringPolicy<Object> {
        private final AtomicBoolean started = new AtomicBoolean(false);
        private final boolean trigger;
        private final File lastFile = new File("dummy");
        private final Object lastEvent = new Object();

        SimpleTriggeringPolicy(boolean trigger) {
            this.trigger = trigger;
        }

        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
            // remember parameters for possible assertions
            lastFile.delete(); // no‑op, just to silence unused warnings
            return trigger;
        }

        @Override
        public void start() {
            started.set(true);
        }

        @Override
        public void stop() {
            started.set(false);
        }

        @Override
        public boolean isStarted() {
            return started.get();
        }
    }

    /**
     * Minimal {@link RollingPolicy} implementation that records calls to
     * {@link #rollover()} and can be configured to throw a {@link RolloverFailure}.
     */
    private static class SimpleRollingPolicy implements RollingPolicy {
        private final AtomicBoolean started = new AtomicBoolean(false);
        private final String activeFileName;
        private final CompressionMode compressionMode;
        private int rolloverCount = 0;
        private final boolean throwOnRollover;

        SimpleRollingPolicy(String activeFileName, CompressionMode compressionMode, boolean throwOnRollover) {
            this.activeFileName = activeFileName;
            this.compressionMode = compressionMode;
            this.throwOnRollover = throwOnRollover;
        }

        @Override
        public void rollover() throws RolloverFailure {
            rolloverCount++;
            if (throwOnRollover) {
                throw new RolloverFailure("simulated failure");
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
            // no‑op for the test
        }

        @Override
        public void start() {
            started.set(true);
        }

        @Override
        public void stop() {
            started.set(false);
        }

        @Override
        public boolean isStarted() {
            return started.get();
        }

        int getRolloverCount() {
            return rolloverCount;
        }
    }

    // -------------------------------------------------------------------------
    // Test lifecycle
    // -------------------------------------------------------------------------

    @Before
    public void setUp() throws IOException {
        appender = new RollingFileAppender<>();
        appender.setContext(new ContextBase());

        // a temporary file that will act as the "current" log file
        tempFile = File.createTempFile("rfa-test", ".log");
        tempFile.deleteOnExit();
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
    // 1.  Public method list (for documentation purpose)
    // -------------------------------------------------------------------------
    // public void start()
    // public void stop()
    // public void setFile(String file)
    // public String getFile()
    // public void rollover()
    // public RollingPolicy getRollingPolicy()
    // public TriggeringPolicy<E> getTriggeringPolicy()
    // public void setRollingPolicy(RollingPolicy policy)
    // public void setTriggeringPolicy(TriggeringPolicy<E> policy)

    // -------------------------------------------------------------------------
    // Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testStartWithoutTriggeringPolicyShouldNotStart() {
        // No triggering policy is set
        appender.start();
        assertFalse("Appender must not be started when no TriggeringPolicy is set", appender.isStarted());
    }

    @Test
    public void testStartWithUnstartedTriggeringPolicyShouldNotStart() {
        triggeringPolicy = new SimpleTriggeringPolicy(false);
        // deliberately do NOT call triggeringPolicy.start()
        appender.setTriggeringPolicy(triggeringPolicy);
        appender.setFile(tempFile.getAbsolutePath());
        appender.start();
        assertFalse("Appender must not be started when TriggeringPolicy is not started", appender.isStarted());
    }

    @Test
    public void testStartWithProperPoliciesShouldStartAndForceAppendTrue() {
        // 1. set file first – required by the implementation
        appender.setFile(tempFile.getAbsolutePath());

        // 2. configure policies
        rollingPolicy = new SimpleRollingPolicy(tempFile.getAbsolutePath(),
                CompressionMode.NONE, false);
        rollingPolicy.start();

        triggeringPolicy = new SimpleTriggeringPolicy(false);
        triggeringPolicy.start();

        appender.setRollingPolicy(rollingPolicy);
        appender.setTriggeringPolicy(triggeringPolicy);

        // 3. start the appender
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());

        // Append mode must be forced to true
        assertTrue("Append mode must be true after start", appender.isAppend());

        // currentlyActiveFile must be initialised
        assertNotNull("currentlyActiveFile should be set", getCurrentlyActiveFile(appender));
        assertEquals("currentlyActiveFile should point to the file we set",
                tempFile.getAbsolutePath(), getCurrentlyActiveFile(appender).getAbsolutePath());
    }

    @Test
    public void testSetFileAfterPoliciesShouldAddErrorButStillSetFile() {
        // set policies first
        rollingPolicy = new SimpleRollingPolicy(tempFile.getAbsolutePath(),
                CompressionMode.NONE, false);
        appender.setRollingPolicy(rollingPolicy);
        triggeringPolicy = new SimpleTriggeringPolicy(false);
        appender.setTriggeringPolicy(triggeringPolicy);

        // now call setFile – according to the source this adds an error but still
        // forwards the call to FileAppender#setFile
        appender.setFile(tempFile.getAbsolutePath());

        // The file property is stored in the superclass; we can retrieve it via
        // the protected method rawFileProperty() using reflection.
        assertEquals("File property must be stored even after the error",
                tempFile.getAbsolutePath(), appender.rawFileProperty());
    }

    @Test(expected = NullPointerException.class)
    public void testGetFileWhenRollingPolicyIsNullThrowsNPE() {
        // No rolling policy set – getFile() dereferences rollingPolicy directly
        appender.getFile();
    }

    // -------------------------------------------------------------------------
    // Edge‑case & exception handling tests
    // -------------------------------------------------------------------------

    @Test
    public void testRolloverWhenRollingPolicyFailsShouldSetAppendTrue() throws Exception {
        // Configure a rolling policy that throws RolloverFailure
        rollingPolicy = new SimpleRollingPolicy(tempFile.getAbsolutePath(),
                CompressionMode.NONE, true);
        rollingPolicy.start();

        triggeringPolicy = new SimpleTriggeringPolicy(false);
        triggeringPolicy.start();

        appender.setFile(tempFile.getAbsolutePath());
        appender.setRollingPolicy(rollingPolicy);
        appender.setTriggeringPolicy(triggeringPolicy);
        appender.start();

        // Force append to false initially to see the change
        appender.setAppend(false);
        assertFalse(appender.isAppend());

        // Invoke rollover – should catch the failure and set append to true
        appender.rollover();

        assertTrue("Append flag must be forced to true after a rollover failure", appender.isAppend());
        // The rolling policy's rollover count should have been incremented
        assertEquals(1, ((SimpleRollingPolicy) rollingPolicy).getRolloverCount());
    }

    @Test
    public void testSubAppendTriggersRolloverWhenPolicySaysYes() {
        // TriggeringPolicy that returns true -> rollover should be executed
        triggeringPolicy = new SimpleTriggeringPolicy(true);
        triggeringPolicy.start();

        rollingPolicy = new SimpleRollingPolicy(tempFile.getAbsolutePath(),
                CompressionMode.NONE, false);
        rollingPolicy.start();

        appender.setFile(tempFile.getAbsolutePath());
        appender.setRollingPolicy(rollingPolicy);
        appender.setTriggeringPolicy(triggeringPolicy);
        appender.start();

        // Use a simple String as the logging event
        String event = "test event";

        // doAppend ultimately calls subAppend
        appender.doAppend(event);

        // Verify that rollover was performed exactly once
        assertEquals(1, ((SimpleRollingPolicy) rollingPolicy).getRolloverCount());
    }

    @Test
    public void testStopCleansCollisionMap() {
        // Populate the collision map via start()
        rollingPolicy = new SimpleRollingPolicy(tempFile.getAbsolutePath(),
                CompressionMode.NONE, false);
        triggeringPolicy = new SimpleTriggeringPolicy(false);

        appender.setFile(tempFile.getAbsolutePath());
        appender.setRollingPolicy(rollingPolicy);
        appender.setTriggeringPolicy(triggeringPolicy);
        appender.start();

        // Ensure the map contains the entry
        Map<String, FileNamePattern> map = ContextUtil.getFilenamePatternCollisionMap(appender.getContext());
        assertNotNull("Collision map must exist after start", map);
        assertTrue("Collision map must contain the appender name", map.containsKey(appender.getName()));

        // Stop the appender – the entry must be removed
        appender.stop();
        assertFalse("Collision map must no longer contain the appender name after stop",
                map.containsKey(appender.getName()));
    }

    // -------------------------------------------------------------------------
    // Utility method to access the protected field currentlyActiveFile
    // -------------------------------------------------------------------------
    private File getCurrentlyActiveFile(RollingFileAppender<?> app) {
        try {
            java.lang.reflect.Field f = RollingFileAppender.class.getDeclaredField("currentlyActiveFile");
            f.setAccessible(true);
            return (File) f.get(app);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
