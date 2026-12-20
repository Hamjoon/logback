package ch.qos.logback.core.rolling;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;


import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class DefaultTimeBasedFileNamingAndTriggeringPolicyTest {

    /**
     * Utility to set a private or protected field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Utility to get a private or protected field via reflection.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return (T) f.get(target);
    }

    /**
     * Creates a minimal {@link TimeBasedRollingPolicy} that can be used by the
     * {@link DefaultTimeBasedFileNamingAndTriggeringPolicy}.  The real
     * {@code TimeBasedRollingPolicy} class has a public no‑arg constructor,
     * therefore we can instantiate it directly and then inject the needed
     * collaborators (FileNamePattern and RollingCalendar) via reflection.
     */
    private TimeBasedRollingPolicy<?> createRollingPolicy(String pattern, boolean hasIntegerToken) throws Exception {
        TimeBasedRollingPolicy<Object> tbrp = new TimeBasedRollingPolicy<>();
        // Context is required for the policy to work.
        tbrp.setContext(new ContextBase());

        // RollingCalendar – a simple instance is sufficient for the test.
        RollingCalendar rc = new RollingCalendar();
        // FileNamePattern – the constructor used by Logback is
        // FileNamePattern(String pattern, RollingCalendar rc)
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, rc);
        // The field name inside TimeBasedRollingPolicy is "fileNamePattern".
        setField(tbrp, "fileNamePattern", fileNamePattern);

        // The policy also holds a version of the pattern without the compression
        // suffix (e.g. ".gz").  For the purpose of our tests we can reuse the same
        // instance.
        setField(tbrp, "fileNamePatternWithoutCompSuffix", fileNamePattern);

        // Store the RollingCalendar as the policy expects it.
        setField(tbrp, "rc", rc);

        return tbrp;
    }

    @Test
    public void testStartFailsWhenIntegerTokenPresent() throws Exception {
        // Pattern containing an integer token (%i) – this should make start()
        // abort with an error.
        String patternWithInt = "log-%d{yyyy-MM-dd}.%i.log";

        TimeBasedRollingPolicy<?> tbrp = createRollingPolicy(patternWithInt, true);
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();

        // Attach the rolling policy to the naming/triggering policy.
        policy.setTimeBasedRollingPolicy(tbrp);
        // Provide a context so that error messages are recorded.
        policy.setContext(new ContextBase());

        policy.start();

        // Because the pattern contains %i the policy must not be marked as started.
        assertFalse("Policy should not be started when integer token is present", policy.isStarted());

        // The error message is added to the StatusManager; we can verify that at
        // least one error status exists.
        ContextBase ctx = (ContextBase) policy.getContext();
        assertTrue("There should be at least one error status", ctx.getStatusManager().hasErrorStatus());
    }

    @Test
    public void testStartSucceedsWhenPatternIsValid() throws Exception {
        // A valid pattern without an integer token.
        String validPattern = "log-%d{yyyy-MM-dd}.log";

        TimeBasedRollingPolicy<?> tbrp = createRollingPolicy(validPattern, false);
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();

        policy.setTimeBasedRollingPolicy(tbrp);
        policy.setContext(new ContextBase());

        policy.start();

        // The policy should be started.
        assertTrue("Policy should be started with a valid pattern", policy.isStarted());

        // ArchiveRemover must have been created.
        ArchiveRemover remover = policy.getArchiveRemover();
        assertNotNull("ArchiveRemover must be initialized after successful start", remover);
        assertTrue("ArchiveRemover must be an instance of TimeBasedArchiveRemover",
                remover instanceof TimeBasedArchiveRemover);
    }

    @Test
    public void testIsTriggeringEventReturnsTrueAndUpdatesState() throws Exception {
        // Use a simple, valid pattern.
        String pattern = "log-%d{yyyy-MM-dd}.log";

        TimeBasedRollingPolicy<?> tbrp = createRollingPolicy(pattern, false);
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();

        policy.setTimeBasedRollingPolicy(tbrp);
        policy.setContext(new ContextBase());
        policy.start();

        // Force the internal next‑check time to be in the past so that a trigger
        // will occur.
        AtomicLong atomicNextCheck = getField(policy, "atomicNextCheck");
        atomicNextCheck.set(0L); // any value < current time

        // Set a known current time (e.g. 2023‑01‑01T00:00:00Z)
        long fixedNow = Instant.parse("2023-01-01T00:00:00Z").toEpochMilli();
        policy.setCurrentTime(fixedNow);

        // Invoke the method under test.
        boolean triggered = policy.isTriggeringEvent(null, null);
        assertTrue("Trigger should be true when current time >= next check", triggered);

        // Verify that the next check has been recomputed (it must be > current time)
        long nextCheck = atomicNextCheck.get();
        assertTrue("Next check must be in the future", nextCheck > fixedNow);

        // Verify that the elapsed period filename was set based on the pattern.
        String elapsedFileName = policy.getElapsedPeriodsFileName();
        assertNotNull("Elapsed periods file name must be set after a trigger", elapsedFileName);

        // The expected filename can be derived from the pattern and the fixed date.
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                .withZone(ZoneId.systemDefault());
        String expectedDatePart = fmt.format(Instant.ofEpochMilli(fixedNow));
        String expectedFileName = "log-" + expectedDatePart + ".log";

        assertEquals("Elapsed periods file name must match pattern conversion",
                expectedFileName, elapsedFileName);
    }

    @Test
    public void testIsTriggeringEventReturnsFalseWhenNotDue() throws Exception {
        String pattern = "log-%d{yyyy-MM-dd}.log";

        TimeBasedRollingPolicy<?> tbrp = createRollingPolicy(pattern, false);
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();

        policy.setTimeBasedRollingPolicy(tbrp);
        policy.setContext(new ContextBase());
        policy.start();

        // Set next check far in the future.
        AtomicLong atomicNextCheck = getField(policy, "atomicNextCheck");
        long futureCheck = System.currentTimeMillis() + 60_000L; // +1 minute
        atomicNextCheck.set(futureCheck);

        // Current time is now.
        long now = System.currentTimeMillis();
        policy.setCurrentTime(now);

        // The trigger must be false.
        boolean triggered = policy.isTriggeringEvent(null, null);
        assertFalse("Trigger should be false when current time < next check", triggered);
    }

    @Test
    public void testToStringReturnsClassName() {
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy",
                policy.toString());
    }
}
