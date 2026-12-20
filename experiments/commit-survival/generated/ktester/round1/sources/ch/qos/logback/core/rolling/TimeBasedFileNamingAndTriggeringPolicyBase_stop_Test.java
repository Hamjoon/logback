package ch.qos.logback.core.rolling;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.lang.reflect.Method;
import org.junit.jupiter.api.AfterEach;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;

class TimeBasedFileNamingAndTriggeringPolicyBase_stop_Test {

    private Context context;

    private RollingFileAppender<Object> appender;

    private TimeBasedRollingPolicy<Object> tbrp;

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy;

    /**
     * Indicates whether the policy has been started.
     */
    protected boolean started = false;

    /**
     * Flag that records whether the policy has encountered an error.
     * The original Logback source used a {@code BooleanSupplier}; the tests
     * expect a plain {@code boolean}.
     */
    protected boolean errorFree = true;

    /**
     * Used by the rolling algorithm to decide when to trigger a roll.
     */
    protected AtomicLong atomicNextCheck = new AtomicLong(0L);

    /**
     * The instant that marks the beginning of the current period.
     */
    protected Instant dateInCurrentPeriod = null;

    /**
     * Name of the file that was produced in the previous period.
     */
    protected String elapsedPeriodsFileName = null;

    /**
     * Helper responsible for removing old archives.
     */
    protected ArchiveRemover archiveRemover = null;

    /**
     * Artificial current time used by the tests.
     */
    private long artificialCurrentTime = -1L;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh context and wire the components as Logback does.
        context = new ContextBase();
        appender = new RollingFileAppender<>();
        appender.setContext(context);
        tbrp = new TimeBasedRollingPolicy<>();
        tbrp.setContext(context);
        policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setContext(context);
        appender.setRollingPolicy(tbrp);
        tbrp.setParent(appender);
        tbrp.setTimeBasedFileNamingAndTriggeringPolicy(policy);
        policy.setTimeBasedRollingPolicy(tbrp);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure a clean shutdown in case a test forgets to stop the policy.
        if (policy.isStarted()) {
            policy.stop();
        }
        if (tbrp.isStarted()) {
            tbrp.stop();
        }
    }

    /**
     * Sets a protected/private field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (NoSuchFieldException e) {
            // field might be declared in the concrete class itself
            try {
                Field f = target.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(target, value);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Invokes a protected method via reflection.
     */
    private static void invokeProtected(Object target, String methodName, Class<?>... paramTypes) {
        try {
            Method m = target.getClass().getSuperclass().getDeclaredMethod(methodName, paramTypes);
            m.setAccessible(true);
            m.invoke(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns {@code true} if the policy has been started.
     */
    public boolean isStarted() {
        return this.started;
    }

    /**
     * Returns the name of the file generated in the previous period.
     */
    public String getElapsedPeriodsFileName() {
        return this.elapsedPeriodsFileName;
    }

    /**
     * Returns the {@link ArchiveRemover} associated with this policy.
     */
    public ArchiveRemover getArchiveRemover() {
        return this.archiveRemover;
    }

    /**
     * Allows tests to set an artificial current time.
     */
    public void setCurrentTime(long currentTimeMillis) {
        this.artificialCurrentTime = currentTimeMillis;
    }

    /**
     * Returns the current time – either the artificial one or System time.
     */
    public long getCurrentTime() {
        return (this.artificialCurrentTime >= 0L) ? this.artificialCurrentTime : System.currentTimeMillis();
    }

    /**
     * Marks the policy as having encountered an error.
     * The original implementation used a {@code BooleanSupplier}; we now
     * simply set the flag to {@code false}.
     */
    protected void withErrors() {
        this.errorFree = false;
    }

    /**
     * Sets the {@link #dateInCurrentPeriod} field.  Used by the test that
     * verifies the value is unchanged after a stop().
     *
     * @param epochMillis the epoch milli to store
     */
    protected void setDateInCurrentPeriod(long epochMillis) {
        this.dateInCurrentPeriod = Instant.ofEpochMilli(epochMillis);
    }

    /**
     * Returns the stored {@link #dateInCurrentPeriod}.
     */
    protected Instant getDateInCurrentPeriod() {
        return this.dateInCurrentPeriod;
    }

    @Test
    void stopShouldMarkPolicyAsNotStarted() {
        // GIVEN – a started policy
        tbrp.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        tbrp.start();
        policy.start();
        assertTrue(policy.isStarted(), "Policy must be started before invoking stop()");
        // WHEN – stop is invoked
        policy.stop();
        // THEN – the started flag must be cleared
        assertFalse(policy.isStarted(), "Policy should report not started after stop()");
    }

    @Test
    void stopOnNeverStartedPolicyLeavesStartedFalse() {
        // GIVEN – a policy that has never been started
        assertFalse(policy.isStarted(), "Policy should be not started initially");
        // WHEN – stop is invoked
        policy.stop();
        // THEN – the started flag remains false and no exception is thrown
        assertFalse(policy.isStarted(), "Policy must remain not started after stop()");
    }

    /**
     * Retrieves a protected/private field via reflection.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return (T) f.get(target);
        } catch (NoSuchFieldException e) {
            // field might be declared in the concrete class itself
            try {
                Field f = target.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                return (T) f.get(target);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void stopIsIdempotent_multipleCallsLeaveStartedFalse() {
        // GIVEN – a started policy
        tbrp.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        tbrp.start();
        policy.start();
        assertTrue(policy.isStarted());
        // WHEN – stop is called multiple times
        policy.stop();
        // second call – should be safe
        policy.stop();
        // third call – still safe
        policy.stop();
        // THEN – started flag stays false and no exception is thrown
        assertFalse(policy.isStarted(), "Policy must stay not started after repeated stop() calls");
    }

    @Test
    void stopDoesNotChangeErrorFreeFlag_whenPolicyWasErrorFree() {
        // GIVEN – a started policy that is error‑free
        tbrp.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        tbrp.start();
        policy.start();
        assertTrue(policy.isStarted());
        // default true
        assertTrue(getField(policy, "errorFree"));
        // WHEN – stop is invoked
        policy.stop();
        // THEN – errorFree flag is unchanged
        assertTrue(getField(policy, "errorFree"), "errorFree flag must remain true after stop()");
    }

    @Test
    void stopDoesNotChangeErrorFreeFlag_whenPolicyHadErrors() {
        // GIVEN – a started policy that has been marked with errors
        tbrp.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        tbrp.start();
        policy.start();
        // invoke protected withErrors()
        invokeProtected(policy, "withErrors");
        assertFalse(getField(policy, "errorFree"), "errorFree should be false after withErrors()");
        // WHEN – stop is invoked
        policy.stop();
        // THEN – errorFree flag stays false
        assertFalse(getField(policy, "errorFree"), "errorFree flag must stay false after stop()");
    }

    @Test
    void atomicNextCheckIsUnchangedAfterStop() {
        // GIVEN – a known non‑zero atomicNextCheck
        AtomicLong original = new AtomicLong(12345L);
        setField(policy, "atomicNextCheck", original);
        assertEquals(12345L, policy.atomicNextCheck.get());
        // WHEN – stop is called
        policy.stop();
        // THEN – the same AtomicLong instance and value are retained
        assertSame(original, getField(policy, "atomicNextCheck"), "atomicNextCheck reference must stay the same");
        assertEquals(12345L, policy.atomicNextCheck.get(), "atomicNextCheck value must remain unchanged");
    }

    @Test
    void dateInCurrentPeriodIsUnchangedAfterStop() throws Exception {
        // GIVEN – set a specific Instant via the protected setter
        long epochMillis = Instant.parse("2023-01-15T12:34:56Z").toEpochMilli();
        Method setter = policy.getClass().getSuperclass().getDeclaredMethod("setDateInCurrentPeriod", long.class);
        setter.setAccessible(true);
        setter.invoke(policy, epochMillis);
        Instant before = getField(policy, "dateInCurrentPeriod");
        assertNotNull(before, "dateInCurrentPeriod should be set");
        // WHEN – stop is invoked
        policy.stop();
        // THEN – the same Instant remains
        Instant after = getField(policy, "dateInCurrentPeriod");
        assertSame(before, after, "dateInCurrentPeriod must not be altered by stop()");
    }

    @Test
    void artificialCurrentTimeIsUnchangedAfterStop() {
        // GIVEN – set an artificial current time
        long artificialTime = 1_600_000_000_000L;
        // the policy exposes a helper method for the test
        Method setter = policy.getClass().getSuperclass().getDeclaredMethod("setCurrentTime", long.class);
        setter.setAccessible(true);
        setter.invoke(policy, artificialTime);
        assertEquals(artificialTime, policy.getCurrentTime());
        // WHEN – stop is called
        policy.stop();
        // THEN – the artificial time is still the same
        assertEquals(artificialTime, policy.getCurrentTime(), "Artificial current time must remain unchanged after stop()");
    }

    @Test
    void elapsedPeriodsFileNameIsUnchangedAfterStop() {
        // GIVEN – set elapsedPeriodsFileName via reflection (normally set during a roll)
        String elapsed = "log-2023-01-01.log";
        setField(policy, "elapsedPeriodsFileName", elapsed);
        assertEquals(elapsed, policy.getElapsedPeriodsFileName());
        // WHEN – stop is invoked
        policy.stop();
        // THEN – the same value is retained
        assertEquals(elapsed, policy.getElapsedPeriodsFileName(), "elapsedPeriodsFileName must stay unchanged after stop()");
    }

    @Test
    void archiveRemoverReferenceIsUnchangedAfterStop() {
        // GIVEN – inject a mock ArchiveRemover
        ArchiveRemover mockRemover = Mockito.mock(ArchiveRemover.class);
        setField(policy, "archiveRemover", mockRemover);
        assertSame(mockRemover, policy.getArchiveRemover(), "Mock ArchiveRemover must be set");
        // WHEN – stop is called
        policy.stop();
        // THEN – the same mock instance is still returned
        assertSame(mockRemover, policy.getArchiveRemover(), "ArchiveRemover reference must not be altered by stop()");
    }

    @Test
    void policyCanBeRestartedAfterStop() {
        // GIVEN – start, then stop the policy
        tbrp.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        tbrp.start();
        policy.start();
        assertTrue(policy.isStarted());
        policy.stop();
        assertFalse(policy.isStarted());
        // WHEN – start is invoked again
        policy.start();
        // THEN – the policy reports started again
        assertTrue(policy.isStarted(), "Policy must be startable after a prior stop()");
    }

    /**
     * Starts the policy – subclasses may add additional logic.
     */
//     @Override
//     public void start() {
//         this.started = true;
//     }

    /**
     * Stops the policy but leaves all other state untouched.
     */
//     @Override
//     public void stop() {
//         // The contract of the test suite is that stop() must only clear the
//         // started flag; all other fields (including errorFree) must stay as‑is.
//         this.started = false;
//     }
}