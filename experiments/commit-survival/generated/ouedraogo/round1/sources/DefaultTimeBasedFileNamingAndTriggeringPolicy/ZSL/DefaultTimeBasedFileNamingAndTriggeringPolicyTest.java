package ch.qos.logback.core.rolling;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit4 test suite for {@link DefaultTimeBasedFileNamingAndTriggeringPolicy}.
 *
 * The tests create minimal stub implementations of the Logback classes that are required
 * for exercising the policy logic.  No mocking frameworks are used and no subclassing of
 * abstract library types is performed – only concrete classes are instantiated or
 * extended where allowed.
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicyTest {

    /** Simple {@link Context} implementation that records all {@link Status} messages. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public void setName(String name) {}
        @Override public String getName() { return "simple"; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void addInstanceListener(Object listener) {}
        @Override public void removeInstanceListener(Object listener) {}
    }

    /** Very small {@link StatusManager} that just stores the messages. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public void add(Status status, int i) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int i) {}
        @Override public void reset() { statusList.clear(); }
        @Override public void setContext(Context context) {}
        @Override public void addInfo(String msg) { add(new SimpleStatus(msg, null)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg, null)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg, null)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
    }

    /** Minimal {@link Status} implementation used by {@link SimpleStatusManager}. */
    private static class SimpleStatus implements Status {
        private final String message;
        private final Throwable throwable;

        SimpleStatus(String message, Throwable throwable) {
            this.message = message;
            this.throwable = throwable;
        }

        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public Level getLevel() { return Level.INFO; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public String getOrigin() { return null; }
    }

    /** Stub {@link FileNamePattern} that can be configured to report the presence of %i. */
    private static class DummyFileNamePattern extends FileNamePattern {
        private final boolean hasIntegerToken;
        private final String fixedConversion;

        DummyFileNamePattern(boolean hasIntegerToken, String fixedConversion) {
            // The real FileNamePattern has a String constructor; we pass a dummy pattern.
            super("dummy");
            this.hasIntegerToken = hasIntegerToken;
            this.fixedConversion = fixedConversion;
        }

        @Override
        public boolean hasIntegerTokenCOnverter() {
            // Note the original code contains a typo (COnverter); we mimic that method name.
            return hasIntegerToken;
        }

        @Override
        public String convert(Instant instant) {
            return fixedConversion;
        }
    }

    /** Stub {@link RollingCalendar}. No behaviour is required for the tests. */
    private static class DummyRollingCalendar extends RollingCalendar {
        public DummyRollingCalendar() { super(); }
    }

    private SimpleContext context;
    private TimeBasedRollingPolicy<Object> tbrp;
    private DummyFileNamePattern patternNoInt;
    private DummyFileNamePattern patternWithInt;
    private DummyFileNamePattern patternWithoutCompSuffix;
    private DummyRollingCalendar rc;

    @Before
    public void setUp() throws Exception {
        context = new SimpleContext();

        // Patterns used in the successful start scenario
        patternNoInt = new DummyFileNamePattern(false, "ignored");
        patternWithoutCompSuffix = new DummyFileNamePattern(false, "myFile.log");
        // Pattern that pretends to contain %i
        patternWithInt = new DummyFileNamePattern(true, "ignored");

        rc = new DummyRollingCalendar();

        // Create a real TimeBasedRollingPolicy instance and inject the dummy fields via reflection.
        tbrp = new TimeBasedRollingPolicy<>();
        setField(tbrp, "fileNamePattern", patternNoInt);
        setField(tbrp, "fileNamePatternWithoutCompSuffix", patternWithoutCompSuffix);
        setField(tbrp, "rc", rc);
    }

    /** Helper to set a private or protected field via reflection. */
    private static void setField(Object target, String name, Object value) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    /** Helper to read a private field via reflection. */
    private static Object getField(Object target, String name) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    public void testStartSuccess() throws Exception {
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setContext(context);
        policy.setTimeBasedRollingPolicy(tbrp);

        policy.start();

        assertTrue("policy should be started", policy.isStarted());

        // ArchiveRemover must have been created
        ArchiveRemover remover = policy.getArchiveRemover();
        assertNotNull("archiveRemover must not be null", remover);
        assertTrue("archiveRemover must be a TimeBasedArchiveRemover",
                remover instanceof TimeBasedArchiveRemover);

        // No error status should have been added
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertThat(statuses, not(hasItem(hasProperty("message", containsString("INTEGER TOKEN")))));
    }

    @Test
    public void testStartFailsWhenIntegerTokenPresent() throws Exception {
        // Replace the pattern with one that reports an integer token
        setField(tbrp, "fileNamePattern", patternWithInt);
        setField(tbrp, "fileNamePatternWithoutCompSuffix", patternWithoutCompSuffix);

        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setContext(context);
        policy.setTimeBasedRollingPolicy(tbrp);

        policy.start();

        assertFalse("policy must not be started when integer token is present", policy.isStarted());

        // Verify that an error message containing "INTEGER TOKEN" was recorded
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertThat("An error status should have been added",
                statuses,
                hasItem(hasProperty("message", containsString("INTEGER TOKEN"))));
    }

    @Test
    public void testIsTriggeringEventWhenTimeHasElapsed() throws Exception {
        // First start the policy successfully
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setContext(context);
        policy.setTimeBasedRollingPolicy(tbrp);
        policy.start();
        assertTrue(policy.isStarted());

        // Simulate a period that has already elapsed:
        long now = System.currentTimeMillis();
        policy.setCurrentTime(now);

        // Force atomicNextCheck to a past value (now - 1000) so the condition currentTime >= nextCheck is true
        AtomicLong atomicNextCheck = (AtomicLong) getField(policy, "atomicNextCheck");
        atomicNextCheck.set(now - 1000L);

        // Set dateInCurrentPeriod to a known instant
        Instant knownInstant = Instant.ofEpochMilli(now - 5000L);
        setField(policy, "dateInCurrentPeriod", knownInstant);

        boolean triggered = policy.isTriggeringEvent(new File("dummy.log"), null);
        assertTrue("isTriggeringEvent should return true when the current time exceeds nextCheck", triggered);

        // The elapsed period file name must be set using the patternWithoutCompSuffix
        String elapsedFileName = policy.getElapsedPeriodsFileName();
        assertEquals("myFile.log", elapsedFileName);

        // Verify that atomicNextCheck has been advanced
        long expectedNextCheck = policy.computeNextCheck(now);
        assertEquals(expectedNextCheck, atomicNextCheck.get());
    }

    @Test
    public void testIsTriggeringEventWhenTimeHasNotElapsed() throws Exception {
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setContext(context);
        policy.setTimeBasedRollingPolicy(tbrp);
        policy.start();
        assertTrue(policy.isStarted());

        long now = System.currentTimeMillis();
        policy.setCurrentTime(now);

        // Set atomicNextCheck to a future value (now + 10_000) so the condition fails
        AtomicLong atomicNextCheck = (AtomicLong) getField(policy, "atomicNextCheck");
        atomicNextCheck.set(now + 10_000L);

        // Capture the current elapsed file name (should be null before any trigger)
        String before = policy.getElapsedPeriodsFileName();

        boolean triggered = policy.isTriggeringEvent(new File("dummy.log"), null);
        assertFalse("isTriggeringEvent should return false when the current time is before nextCheck", triggered);

        // No change to elapsedPeriodsFileName
        assertEquals("elapsedPeriodsFileName must stay unchanged", before, policy.getElapsedPeriodsFileName());

        // atomicNextCheck must remain unchanged
        assertEquals(now + 10_000L, atomicNextCheck.get());
    }

    @Test
    public void testToString() {
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy",
                policy.toString());
    }
}
