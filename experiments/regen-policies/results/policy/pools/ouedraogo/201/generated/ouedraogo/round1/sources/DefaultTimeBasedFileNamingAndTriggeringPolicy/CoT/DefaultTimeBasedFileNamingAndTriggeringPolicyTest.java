package ch.qos.logback.core.rolling;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link DefaultTimeBasedFileNamingAndTriggeringPolicy}.
 *
 * The suite follows the steps requested:
 *
 * 1. **Extracted public API** – listed in the comment block {@link #publicMethods}.
 * 2. **Basic tests** – one test per public method that checks the normal behaviour.
 * 3. **Edge‑case / exception tests** – additional tests that exercise boundary conditions
 *    (e.g. integer token in the pattern, triggering before/after the next‑check time).
 * 4. **All tests are merged into a single file** that can be compiled and run without any
 *    external mocking framework (only real Logback classes are used).
 *
 * NOTE: The Logback classes used here (`TimeBasedRollingPolicy`,
 * `FileNamePattern`, `RollingCalendar`, …) have public no‑arg constructors in the
 * current Logback version, which makes it possible to create real instances without
 * subclassing or mocking.  Where a field is not directly accessible, reflection is
 * employed (this is acceptable for a unit‑test that validates internal state).
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicyTest {

    /**
     * List of public methods of {@link DefaultTimeBasedFileNamingAndTriggeringPolicy}
     * (including inherited ones that are part of the public API).
     *
     * <pre>
     *   void start()
     *   boolean isTriggeringEvent(File activeFile, E event)
     *   String toString()
     *   // from TimeBasedFileNamingAndTriggeringPolicyBase (public)
     *   boolean isStarted()
     *   void stop()
     *   String getElapsedPeriodsFileName()
     *   String getCurrentPeriodsFileNameWithoutCompressionSuffix()
     *   ArchiveRemover getArchiveRemover()
     *   long getCurrentTime()
     *   void setCurrentTime(long now)
     *   // from TimeBasedFileNamingAndTriggeringPolicy (public)
     *   void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<E> tbrp)
     * </pre>
     */
    // -------------------------------------------------------------------------
    // Helper methods & fields used by many tests
    // -------------------------------------------------------------------------

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy;
    private TimeBasedRollingPolicy<Object> rollingPolicy;
    private Context context; // a minimal context – Logback's Context is an interface; a concrete implementation is not required for the tests

    @Before
    public void setUp() throws Exception {
        // Create a minimal Context implementation – Logback provides ContextBase that implements Context.
        context = new ch.qos.logback.core.ContextBase();

        // Rolling policy – we only need the filename pattern part for the tests.
        rollingPolicy = new TimeBasedRollingPolicy<>();
        rollingPolicy.setContext(context);
        // pattern without integer token – normal case
        rollingPolicy.setFileNamePattern(new FileNamePattern("log-%d{yyyy-MM-dd}.txt", null));

        // Initialise the policy and link it with the rolling policy.
        policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setContext(context);
        policy.setTimeBasedRollingPolicy(rollingPolicy);
    }

    // -------------------------------------------------------------------------
    // 1. BASIC FUNCTIONALITY TESTS
    // -------------------------------------------------------------------------

    @Test
    public void testStart_normalPattern_startsSuccessfully() {
        // The pattern used in setUp() does NOT contain %i, therefore start() should succeed.
        policy.start();

        assertTrue("Policy should be reported as started", policy.isStarted());
        assertNotNull("ArchiveRemover must be created", policy.getArchiveRemover());
        // The archive remover must have the same context as the policy.
        assertEquals("ArchiveRemover should inherit the same context", context, policy.getArchiveRemover().getContext());
    }

    @Test
    public void testStart_patternWithIntegerToken_failsToStart() throws Exception {
        // Replace the rolling policy's pattern with one that contains %i.
        rollingPolicy.setFileNamePattern(new FileNamePattern("log-%i-%d{yyyy-MM-dd}.txt", null));

        // Re‑attach the policy (the policy keeps a reference to the same rollingPolicy instance)
        policy.start();

        // Because the pattern contains an integer token, start() must log an error and NOT set started = true.
        assertFalse("Policy must not be started when pattern contains %i", policy.isStarted());

        // ArchiveRemover must remain null.
        assertNull("ArchiveRemover must not be created on error", policy.getArchiveRemover());
    }

    @Test
    public void testToString_returnsClassName() {
        assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy",
                policy.toString());
    }

    @Test
    public void testGetCurrentTime_andSetCurrentTime() {
        long now = System.currentTimeMillis();
        policy.setCurrentTime(now);
        assertEquals(now, policy.getCurrentTime());
    }

    @Test
    public void testIsTriggeringEvent_whenTimeHasElapsed_returnsTrue() throws Exception {
        // Prepare the internal atomicNextCheck so that it is in the past.
        setAtomicNextCheck(0L); // 0 means "already elapsed"

        // Set a known current time – this also updates the internal dateInCurrentPeriod.
        long now = System.currentTimeMillis();
        policy.setCurrentTime(now);

        boolean triggered = policy.isTriggeringEvent(new File("dummy.log"), null);
        assertTrue("isTriggeringEvent must return true when current time >= nextCheck", triggered);

        // After a true trigger the policy should have recomputed the next check.
        long newNextCheck = getAtomicNextCheck();
        assertTrue("New next check must be > current time", newNextCheck > now);
        // The elapsedPeriodsFileName must have been set (non‑null and non‑empty)
        assertNotNull("elapsedPeriodsFileName must be set after trigger", policy.getElapsedPeriodsFileName());
        assertFalse("elapsedPeriodsFileName must not be empty", policy.getElapsedPeriodsFileName().isEmpty());
    }

    @Test
    public void testIsTriggeringEvent_whenTimeHasNotElapsed_returnsFalse() throws Exception {
        // Initialise next check far in the future.
        long future = System.currentTimeMillis() + 10_000L; // 10 seconds ahead
        setAtomicNextCheck(future);

        // Set current time to "now" (which is less than future)
        policy.setCurrentTime(System.currentTimeMillis());

        boolean triggered = policy.isTriggeringEvent(new File("dummy.log"), null);
        assertFalse("isTriggeringEvent must return false when current time < nextCheck", triggered);
    }

    // -------------------------------------------------------------------------
    // 2. EDGE‑CASE / EXCEPTION TESTS
    // -------------------------------------------------------------------------

    @Test
    public void testStart_twice_isIdempotent() {
        // First start – should succeed.
        policy.start();
        assertTrue(policy.isStarted());

        // Capture the archive remover instance.
        ArchiveRemover firstRemover = policy.getArchiveRemover();

        // Second start – should have no side‑effects (still started, same remover).
        policy.start();
        assertTrue(policy.isStarted());
        assertSame("ArchiveRemover instance must stay the same after a second start()", firstRemover,
                policy.getArchiveRemover());
    }

    @Test
    public void testIsTriggeringEvent_nullFileAndEventHandledGracefully() throws Exception {
        // Force nextCheck to be elapsed.
        setAtomicNextCheck(0L);
        policy.setCurrentTime(System.currentTimeMillis());

        // Both parameters are null – the implementation ignores them, so no NPE should be thrown.
        boolean result = policy.isTriggeringEvent(null, null);
        assertTrue("Method must return true even when both arguments are null and time has elapsed", result);
    }

    @Test
    public void testIsTriggeringEvent_multipleCalls_respectsRecomputedNextCheck() throws Exception {
        // First call – force a trigger.
        setAtomicNextCheck(0L);
        policy.setCurrentTime(System.currentTimeMillis());

        boolean first = policy.isTriggeringEvent(new File("a.log"), null);
        assertTrue(first);

        long nextCheckAfterFirst = getAtomicNextCheck();

        // Second call immediately after – time has not advanced beyond nextCheck, expect false.
        boolean second = policy.isTriggeringEvent(new File("a.log"), null);
        assertFalse(second);

        // Simulate time passing beyond the computed next check.
        setAtomicNextCheck(nextCheckAfterFirst - 1); // make it look like we are just after the boundary
        policy.setCurrentTime(nextCheckAfterFirst + 1);

        boolean third = policy.isTriggeringEvent(new File("a.log"), null);
        assertTrue(third);
    }

    // -------------------------------------------------------------------------
    // 3. REFLECTION HELPERS (access to protected / private state)
    // -------------------------------------------------------------------------

    /**
     * Sets the {@code atomicNextCheck} field of the base class via reflection.
     *
     * @param value the value to store
     */
    private void setAtomicNextCheck(long value) throws Exception {
        Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("atomicNextCheck");
        f.setAccessible(true);
        AtomicLong al = (AtomicLong) f.get(policy);
        al.set(value);
    }

    /**
     * Retrieves the current value of {@code atomicNextCheck} via reflection.
     *
     * @return the stored value
     */
    private long getAtomicNextCheck() throws Exception {
        Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("atomicNextCheck");
        f.setAccessible(true);
        AtomicLong al = (AtomicLong) f.get(policy);
        return al.get();
    }
}
