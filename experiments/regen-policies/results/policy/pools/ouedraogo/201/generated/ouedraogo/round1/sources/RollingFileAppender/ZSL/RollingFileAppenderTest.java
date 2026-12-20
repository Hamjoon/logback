package ch.qos.logback.core.rolling;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Unit tests for {@link RollingFileAppender}.
 *
 * The tests use small concrete implementations of {@link TriggeringPolicy},
 * {@link RollingPolicy} and {@link LengthCounter} that are defined as inner
 * classes of the test.  No external mocking framework is used – all objects
 * are real instances created via their public constructors.
 */
public class RollingFileAppenderTest {

    private static final String TEST_FILE_1 = "target/test1.log";
    private static final String TEST_FILE_2 = "target/test2.log";

    private SimpleContext context;

    @Before
    public void setUp() {
        context = new SimpleContext();
    }

    /**
     * Helper to expose the protected {@code updateByteCount} method.
     */
    private static class TestableRollingFileAppender extends RollingFileAppender<String> {
        void callUpdateByteCount(byte[] bytes) {
            super.updateByteCount(bytes);
        }

        void callIncrementByteCount(long inc) {
            super.incrementByteCount(inc);
        }
    }

    /**
     * Minimal {@link LengthCounter} that records the total added length.
     */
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

    /**
     * Minimal {@link TriggeringPolicy}.  The {@code trigger} flag can be set
     * by the test to force a rollover.
     */
    private static class SimpleTriggeringPolicy implements TriggeringPolicy<String> {
        private boolean started = false;
        private boolean trigger = false;
        private final SimpleLengthCounter lengthCounter = new SimpleLengthCounter();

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

        @Override
        public boolean isTriggeringEvent(File activeFile, String event) {
            return trigger;
        }

        public void setTrigger(boolean t) {
            this.trigger = t;
        }

        @Override
        public LengthCounter getLengthCounter() {
            return lengthCounter;
        }
    }

    /**
     * Minimal {@link RollingPolicy}.  The {@code rolloverCalled} flag records
     * whether {@code rollover()} has been invoked.  The active file name can be
     * changed inside {@code rollover()} to simulate a real rollover.
     */
    private static class SimpleRollingPolicy implements RollingPolicy {
        private boolean started = false;
        private boolean rolloverCalled = false;
        private String activeFileName;
        private CompressionMode compressionMode = CompressionMode.NONE;
        private FileAppender<?> parent;

        SimpleRollingPolicy(String initialFile) {
            this.activeFileName = initialFile;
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

        @Override
        public void rollover() throws RolloverFailure {
            rolloverCalled = true;
            // simulate a file name change after rollover
            this.activeFileName = TEST_FILE_2;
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
            this.parent = appender;
        }

        public boolean isRolloverCalled() {
            return rolloverCalled;
        }
    }

    /**
     * Very small {@link Context} implementation that only supports the
     * object map used by {@link RollingFileAppender}.
     */
    private static class SimpleContext extends ContextAwareBase implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        // The remaining Context methods are not required for these tests.
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void setName(String name) {}
        @Override public String getName() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return this; }
        @Override public StatusManager getStatusManager() { return null; }
        @Override public void reset() {}
    }

    // -------------------------------------------------------------------------
    // Test cases
    // -------------------------------------------------------------------------

    @Test
    public void testStart_NoTriggeringPolicy_ShouldNotStart() {
        RollingFileAppender<String> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setName("noTp");
        appender.setFile(TEST_FILE_1);
        // No triggering policy set
        appender.start();
        assertFalse("Appender must not be started when no TriggeringPolicy is set", appender.isStarted());
    }

    @Test
    public void testStart_TriggeringPolicyNotStarted_ShouldNotStart() {
        RollingFileAppender<String> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setName("tpNotStarted");
        appender.setFile(TEST_FILE_1);

        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy();
        // deliberately NOT calling tp.start()
        appender.setTriggeringPolicy(tp);

        SimpleRollingPolicy rp = new SimpleRollingPolicy(TEST_FILE_1);
        rp.start();
        appender.setRollingPolicy(rp);

        appender.start();
        assertFalse("Appender must not be started when TriggeringPolicy is not started", appender.isStarted());
    }

    @Test
    public void testStart_WithProperPolicies_ShouldStartAndSetActiveFile() throws Exception {
        RollingFileAppender<String> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setName("properStart");
        appender.setFile(TEST_FILE_1);

        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy();
        tp.start();
        appender.setTriggeringPolicy(tp);

        SimpleRollingPolicy rp = new SimpleRollingPolicy(TEST_FILE_1);
        rp.start();
        appender.setRollingPolicy(rp);

        appender.start();

        assertTrue("Appender should be started", appender.isStarted());

        // Verify that the private field currentlyActiveFile points to the expected file
        Field f = RollingFileAppender.class.getDeclaredField("currentlyActiveFile");
        f.setAccessible(true);
        File activeFile = (File) f.get(appender);
        assertEquals("currentlyActiveFile should match the file from RollingPolicy",
                new File(TEST_FILE_1).getAbsolutePath(),
                activeFile.getAbsolutePath());
    }

    @Test
    public void testSetFile_WithPolicyAlreadySet_ShouldLeaveActiveFileUnchanged() {
        RollingFileAppender<String> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setName("setFileAfterPolicy");

        SimpleRollingPolicy rp = new SimpleRollingPolicy(TEST_FILE_1);
        appender.setRollingPolicy(rp);
        // At this point the RollingPolicy is set, so setFile should log an error
        // but still delegate to super.setFile(). We verify that getFile() (which
        // delegates to rollingPolicy) is unchanged.
        appender.setFile("newFile.log");
        assertEquals("Active file name must stay the one supplied by RollingPolicy",
                TEST_FILE_1,
                appender.getFile());
    }

    @Test
    public void testRollover_InvokesRollingPolicyAndUpdatesActiveFile() throws Exception {
        RollingFileAppender<String> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setName("rolloverTest");
        appender.setFile(TEST_FILE_1);

        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy();
        tp.start();
        appender.setTriggeringPolicy(tp);

        SimpleRollingPolicy rp = new SimpleRollingPolicy(TEST_FILE_1);
        rp.start();
        appender.setRollingPolicy(rp);

        appender.start();

        // Force a rollover via the public method
        appender.rollover();

        assertTrue("RollingPolicy.rollover() must have been called", rp.isRolloverCalled());
        assertEquals("After rollover, getFile() must reflect the new active file name",
                TEST_FILE_2,
                appender.getFile());

        // Verify that the private field currentlyActiveFile was updated
        Field f = RollingFileAppender.class.getDeclaredField("currentlyActiveFile");
        f.setAccessible(true);
        File activeFile = (File) f.get(appender);
        assertEquals("currentlyActiveFile must be updated to the new file",
                new File(TEST_FILE_2).getAbsolutePath(),
                activeFile.getAbsolutePath());
    }

    @Test
    public void testSubAppend_TriggersRolloverWhenPolicySaysTrue() throws Exception {
        RollingFileAppender<String> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setName("subAppendTrigger");
        appender.setFile(TEST_FILE_1);

        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy();
        tp.start();
        tp.setTrigger(true); // cause rollover
        appender.setTriggeringPolicy(tp);

        SimpleRollingPolicy rp = new SimpleRollingPolicy(TEST_FILE_1);
        rp.start();
        appender.setRollingPolicy(rp);

        appender.start();

        // The event can be any string – the policy ignores its content.
        appender.doAppend("dummy event");

        assertTrue("Rollover must have been performed because TriggeringPolicy returned true",
                rp.isRolloverCalled());
        assertEquals("Active file must have been switched after rollover",
                TEST_FILE_2,
                appender.getFile());
    }

    @Test
    public void testSetRollingPolicy_WhenAlreadySetAndImplementsTriggeringPolicy_ShouldReplaceAndWarn() {
        RollingFileAppender<String> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setName("setRollingPolicyTwice");

        // First policy (does NOT implement TriggeringPolicy)
        SimpleRollingPolicy rp1 = new SimpleRollingPolicy(TEST_FILE_1);
        appender.setRollingPolicy(rp1);

        // Second policy that also implements TriggeringPolicy (we reuse SimpleRollingPolicy
        // because it does NOT implement TriggeringPolicy; we therefore create a small subclass)
        class RollingPolicyWithTrigger extends SimpleRollingPolicy implements TriggeringPolicy<String> {
            RollingPolicyWithTrigger(String file) { super(file); }
            @Override public void start() { super.start(); }
            @Override public void stop() { super.stop(); }
            @Override public boolean isStarted() { return super.isStarted(); }
            @Override public boolean isTriggeringEvent(File activeFile, String event) { return false; }
            @Override public LengthCounter getLengthCounter() { return new SimpleLengthCounter(); }
        }

        RollingPolicyWithTrigger rp2 = new RollingPolicyWithTrigger(TEST_FILE_2);
        // The call should replace the previous policy (warnings are emitted internally)
        appender.setRollingPolicy(rp2);

        assertSame("RollingPolicy should be replaced with the new instance", rp2, appender.getRollingPolicy());
    }

    @Test
    public void testSetTriggeringPolicy_WhenAlreadySetAndImplementsRollingPolicy_ShouldReplaceAndWarn() {
        RollingFileAppender<String> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setName("setTriggeringPolicyTwice");

        // First policy (does NOT implement RollingPolicy)
        SimpleTriggeringPolicy tp1 = new SimpleTriggeringPolicy();
        appender.setTriggeringPolicy(tp1);

        // Second policy that also implements RollingPolicy
        class TriggeringPolicyWithRoll extends SimpleTriggeringPolicy implements RollingPolicy {
            private String activeFile = TEST_FILE_1;
            @Override public void start() { }
            @Override public void stop() { }
            @Override public boolean isStarted() { return true; }
            @Override public void rollover() {}
            @Override public String getActiveFileName() { return activeFile; }
            @Override public CompressionMode getCompressionMode() { return CompressionMode.NONE; }
            @Override public void setParent(FileAppender<?> appender) {}
        }

        TriggeringPolicyWithRoll tp2 = new TriggeringPolicyWithRoll();
        appender.setTriggeringPolicy(tp2);

        assertSame("TriggeringPolicy should be replaced with the new instance", tp2, appender.getTriggeringPolicy());
        assertSame("RollingPolicy should be set to the same instance because it implements RollingPolicy",
                tp2, appender.getRollingPolicy());
    }

    @Test
    public void testUpdateByteCount_DelegatesToLengthCounter() {
        TestableRollingFileAppender appender = new TestableRollingFileAppender();
        appender.setContext(context);
        appender.setName("updateByteCountTest");

        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy();
        tp.start();
        appender.setTriggeringPolicy(tp);

        SimpleRollingPolicy rp = new SimpleRollingPolicy(TEST_FILE_1);
        rp.start();
        appender.setRollingPolicy(rp);

        appender.start();

        // The LengthCounter is inside the triggering policy
        SimpleLengthCounter lc = (SimpleLengthCounter) tp.getLengthCounter();
        lc.reset();

        byte[] data = new byte[25];
        appender.callUpdateByteCount(data);

        assertEquals("LengthCounter must have been incremented by the byte array length",
                25L, lc.getLength());
    }

    @Test
    public void testIncrementByteCount_WithNegativeValue_DoesNotChangeLengthCounter() {
        TestableRollingFileAppender appender = new TestableRollingFileAppender();
        appender.setContext(context);
        appender.setName("incrementNegativeTest");

        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy();
        tp.start();
        appender.setTriggeringPolicy(tp);

        SimpleRollingPolicy rp = new SimpleRollingPolicy(TEST_FILE_1);
        rp.start();
        appender.setRollingPolicy(rp);

        appender.start();

        SimpleLengthCounter lc = (SimpleLengthCounter) tp.getLengthCounter();
        lc.reset();
        lc.add(100L); // start with 100

        appender.callIncrementByteCount(-50L);

        assertEquals("Negative increment must be ignored", 100L, lc.getLength());
    }

    @Test
    public void testStop_CleansUpCollisionMapIfPresent() {
        // Prepare a context with a collision map that already contains an entry
        SimpleContext ctx = new SimpleContext();
        @SuppressWarnings("unchecked")
        Map<String, FileNamePattern> collisionMap = (Map<String, FileNamePattern>) ctx.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP);
        if (collisionMap == null) {
            collisionMap = new HashMap<>();
            ctx.putObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP, collisionMap);
        }
        FileNamePattern pattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log", ctx);
        collisionMap.put("toBeRemoved", pattern);

        RollingFileAppender<String> appender = new RollingFileAppender<>();
        appender.setContext(ctx);
        appender.setName("toBeRemoved");
        appender.setFile(TEST_FILE_1);

        SimpleTriggeringPolicy tp = new SimpleTriggeringPolicy();
        tp.start();
        appender.setTriggeringPolicy(tp);

        SimpleRollingPolicy rp = new SimpleRollingPolicy(TEST_FILE_1);
        rp.start();
        appender.setRollingPolicy(rp);

        appender.start();
        // Ensure the entry is present before stop
        assertTrue("Collision map must contain the appender name before stop",
                collisionMap.containsKey("toBeRemoved"));

        appender.stop();

        assertFalse("Collision map must no longer contain the appender name after stop",
                collisionMap.containsKey("toBeRemoved"));
    }
}
