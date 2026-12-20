package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class DefaultTimeBasedFileNamingAndTriggeringPolicyTest {

    /**
     * Helper that creates a fully wired {@link TimeBasedRollingPolicy} with the supplied
     * {@link FileNamePattern}. The rolling policy is attached to a {@link ContextBase}
     * because {@link DefaultTimeBasedFileNamingAndTriggeringPolicy} expects a context to be
     * present (it forwards the context to the {@link TimeBasedArchiveRemover} it creates).
     */
    private TimeBasedRollingPolicy<Object> createRollingPolicy(String pattern) {
        // Context required by the rolling policy
        ContextBase context = new ContextBase();

        // The pattern – we use the constructor that accepts the pattern string.
        // In the real Logback library this constructor exists.
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, new RollingCalendar());

        TimeBasedRollingPolicy<Object> tbrp = new TimeBasedRollingPolicy<>();
        tbrp.setContext(context);
        tbrp.setFileNamePattern(fileNamePattern);
        // The rolling policy must be started before it can be used by the naming policy.
        tbrp.start();
        assertTrue("RollingPolicy should have started", tbrp.isStarted());

        return tbrp;
    }

    /**
     * Verify that {@link DefaultTimeBasedFileNamingAndTriggeringPolicy#start()} succeeds
     * when the file name pattern does **not** contain an integer token (%i). After start
     * the policy must be marked as started and a non‑null {@link TimeBasedArchiveRemover}
     * must be attached.
     */
    @Test
    public void testStartSucceedsWithoutIntegerToken() {
        // pattern without %i – a typical daily rolling pattern
        String pattern = "%d{yyyy-MM-dd}.log";

        TimeBasedRollingPolicy<Object> tbrp = createRollingPolicy(pattern);

        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setContext(tbrp.getContext());
        policy.setTimeBasedRollingPolicy(tbrp);

        // The policy should start without error
        policy.start();
        assertTrue("Policy should be started", policy.isStarted());

        // Archive remover must have been created
        assertNotNull("ArchiveRemover must be non‑null after start", policy.getArchiveRemover());

        // toString() must return the constant string defined in the class
        assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy",
                policy.toString());
    }

    /**
     * Verify that {@link DefaultTimeBasedFileNamingAndTriggeringPolicy#start()} fails
     * when the file name pattern contains an integer token (%i). The policy must **not**
     * be marked as started and an error must be recorded in the status manager.
     */
    @Test
    public void testStartFailsWithIntegerToken() {
        // pattern deliberately contains %i which is illegal for this policy
        String pattern = "%d{yyyy-MM-dd}.%i.log";

        TimeBasedRollingPolicy<Object> tbrp = createRollingPolicy(pattern);

        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setContext(tbrp.getContext());
        policy.setTimeBasedRollingPolicy(tbrp);

        policy.start();

        // The policy must not be started
        assertFalse("Policy must not start when integer token is present", policy.isStarted());

        // The error message should be present in the context's status manager
        // (ContextBase stores statuses; we can inspect them)
        ContextBase ctx = (ContextBase) tbrp.getContext();
        boolean foundError = ctx.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s.getMessage().contains("contains an integer token converter"));
        assertTrue("An error about integer token must be recorded", foundError);
    }

    /**
     * Helper that forces the internal {@code atomicNextCheck} field to a specific value
     * using reflection. The field lives in the superclass
     * {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
     */
    private void setAtomicNextCheck(DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy, long value) throws Exception {
        Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("atomicNextCheck");
        f.setAccessible(true);
        AtomicLong atomic = (AtomicLong) f.get(policy);
        if (atomic == null) {
            atomic = new AtomicLong();
            f.set(policy, atomic);
        }
        atomic.set(value);
    }

    /**
     * Test that {@link DefaultTimeBasedFileNamingAndTriggeringPolicy#isTriggeringEvent(File, Object)}
     * returns {@code true} when the current time is equal to or greater than the next check
     * time. The test also verifies that the elapsed‑period file name is computed.
     */
    @Test
    public void testIsTriggeringEventWhenDue() throws Exception {
        String pattern = "%d{yyyy-MM-dd}.log";
        TimeBasedRollingPolicy<Object> tbrp = createRollingPolicy(pattern);

        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setContext(tbrp.getContext());
        policy.setTimeBasedRollingPolicy(tbrp);
        policy.start();
        assertTrue(policy.isStarted());

        // Force the next‑check time to the epoch (0) so that any realistic current time will be >= it
        setAtomicNextCheck(policy, 0L);

        // Set a deterministic current time – we use the current system time
        long now = System.currentTimeMillis();
        policy.setCurrentTime(now);

        // The triggering method should return true
        boolean triggered = policy.isTriggeringEvent(new File("dummy.log"), null);
        assertTrue("Triggering should be true when current time >= next check", triggered);

        // The elapsed‑period file name must have been set by the policy
        String elapsed = policy.getElapsedPeriodsFileName();
        assertNotNull("Elapsed period file name must be set", elapsed);
        // The name should end with the .log suffix defined in the pattern
        assertTrue("Elapsed file name should end with .log", elapsed.endsWith(".log"));
    }

    /**
     * Test that {@link DefaultTimeBasedFileNamingAndTriggeringPolicy#isTriggeringEvent(File, Object)}
     * returns {@code false} when the current time is still before the next check time.
     * The elapsed‑period file name must remain {@code null}.
     */
    @Test
    public void testIsTriggeringEventWhenNotDue() throws Exception {
        String pattern = "%d{yyyy-MM-dd}.log";
        TimeBasedRollingPolicy<Object> tbrp = createRollingPolicy(pattern);

        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setContext(tbrp.getContext());
        policy.setTimeBasedRollingPolicy(tbrp);
        policy.start();
        assertTrue(policy.isStarted());

        // Set next‑check far in the future (e.g., now + 1 hour)
        long future = System.currentTimeMillis() + 60 * 60 * 1000L;
        setAtomicNextCheck(policy, future);

        // Current time is now (which is less than the future value)
        policy.setCurrentTime(System.currentTimeMillis());

        boolean triggered = policy.isTriggeringEvent(new File("dummy.log"), null);
        assertFalse("Triggering must be false when current time < next check", triggered);

        // No elapsed period file name should have been computed yet
        assertNull("Elapsed period file name must remain null when not triggered",
                policy.getElapsedPeriodsFileName());
    }

    /**
     * Verify the {@code toString()} implementation returns the exact constant defined in
     * {@link DefaultTimeBasedFileNamingAndTriggeringPolicy}.
     */
    @Test
    public void testToStringReturnsConstant() {
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy",
                policy.toString());
    }
}
