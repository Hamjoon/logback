package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBaseTest {

    /**
     * Minimal concrete implementation of the abstract base class so that we can
     * instantiate it and test the protected / public behaviour that does not
     * depend on the full Logback infrastructure.
     */
    static class ConcretePolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {
        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
            // trivial implementation – not relevant for the tests
            return false;
        }
    }

    /**
     * Helper to set a protected field via reflection.
     */
    private static void setProtectedField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Helper to read a protected field via reflection.
     */
    private static Object getProtectedField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    // -------------------------------------------------------------------------
    // 1. Public method signatures (extracted from the source)
    // -------------------------------------------------------------------------
    // boolean isStarted()
    // void start()
    // void stop()
    // long computeNextCheck(long timestamp)
    // String getElapsedPeriodsFileName()
    // String getCurrentPeriodsFileNameWithoutCompressionSuffix()
    // void setCurrentTime(long timeInMillis)
    // long getCurrentTime()
    // void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<E> _tbrp)
    // ArchiveRemover getArchiveRemover()
    // -------------------------------------------------------------------------

    @Test
    public void testInitialState() {
        ConcretePolicy policy = new ConcretePolicy();
        assertFalse("Policy should not be started initially", policy.isStarted());
        assertTrue("Policy should be error‑free initially", policy.isErrorFree());
    }

    @Test
    public void testSetAndGetCurrentTime_Artificial() {
        ConcretePolicy policy = new ConcretePolicy();
        long forced = 1_600_000_000_000L; // some fixed epoch millis
        policy.setCurrentTime(forced);
        assertEquals("Artificial time must be returned by getCurrentTime()", forced, policy.getCurrentTime());
    }

    @Test
    public void testGetCurrentTime_UsesSystemWhenNoArtificial() {
        ConcretePolicy policy = new ConcretePolicy();
        // ensure artificial time is disabled
        policy.setCurrentTime(-1L);
        long before = System.currentTimeMillis();
        long now = policy.getCurrentTime();
        long after = System.currentTimeMillis();

        // now must lie between before and after (allowing a small margin)
        assertTrue("Returned time should be >= system time before call", now >= before);
        assertTrue("Returned time should be <= system time after call", now <= after);
    }

    @Test
    public void testWithErrorsChangesErrorState() {
        ConcretePolicy policy = new ConcretePolicy();
        assertTrue("Initially errorFree must be true", policy.isErrorFree());
        policy.withErrors();
        assertFalse("After withErrors() errorFree must be false", policy.isErrorFree());
    }

    @Test
    public void testStopResetsStartedFlag() throws Exception {
        ConcretePolicy policy = new ConcretePolicy();

        // Force the protected 'started' flag to true via reflection
        setProtectedField(policy, "started", true);
        assertTrue("Started flag should now be true", policy.isStarted());

        policy.stop();
        assertFalse("After stop() the started flag must be false", policy.isStarted());
    }

    @Test
    public void testComputeNextCheckReturnsFutureInstant() throws Exception {
        ConcretePolicy policy = new ConcretePolicy();

        // Prepare a RollingCalendar with a simple daily pattern
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        setProtectedField(policy, "rc", rc);

        // Use a known instant (2023‑01‑01 00:00:00 UTC)
        long timestamp = Instant.parse("2023-01-01T00:00:00Z").toEpochMilli();

        long nextCheck = policy.computeNextCheck(timestamp);
        assertTrue("Next check must be after the supplied timestamp", nextCheck > timestamp);

        // For a daily pattern the next check should be roughly 24 h later
        long diff = nextCheck - timestamp;
        long oneDay = CoreConstants.MILLIS_IN_ONE_DAY;
        assertTrue("Difference should be close to one day", Math.abs(diff - oneDay) < CoreConstants.MILLIS_IN_ONE_HOUR);
    }

    @Test
    public void testGetElapsedPeriodsFileName_DefaultsToNull() {
        ConcretePolicy policy = new ConcretePolicy();
        assertNull("elapsedPeriodsFileName should be null before being set", policy.getElapsedPeriodsFileName());
    }

    @Test
    public void testStartThrowsWhenTimeBasedRollingPolicyIsNull() {
        ConcretePolicy policy = new ConcretePolicy();
        // tbrp is null by default – start() should fail with NPE (the first line dereferences tbrp)
        try {
            policy.start();
            fail("Expected NullPointerException because tbrp is not set");
        } catch (NullPointerException e) {
            // Expected path
        }
    }

    @Test
    public void testSetCurrentTimeWithNegativeValueDoesNotOverrideSystemTime() {
        ConcretePolicy policy = new ConcretePolicy();
        policy.setCurrentTime(-5L); // negative values are ignored by getCurrentTime()
        long sysNow = System.currentTimeMillis();
        long policyNow = policy.getCurrentTime();
        // policyNow should be close to sysNow (within a second)
        assertTrue(Math.abs(policyNow - sysNow) < 1000);
    }

    @Test
    public void testGetArchiveRemoverReturnsNullWhenNotSet() {
        ConcretePolicy policy = new ConcretePolicy();
        assertNull("ArchiveRemover should be null if never set", policy.getArchiveRemover());
    }
}
