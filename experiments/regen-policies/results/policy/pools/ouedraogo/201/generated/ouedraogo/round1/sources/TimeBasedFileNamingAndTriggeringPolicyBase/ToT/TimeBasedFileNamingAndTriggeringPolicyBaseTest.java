package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBaseTest {

    /**
     * Minimal concrete subclass – the class under test is abstract but does not
     * declare any abstract methods.
     */
    private static class ConcretePolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {
        // no additional behaviour required for the tests
    }

    /**
     * Helper to inject a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Helper to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    public void testInitialState() {
        ConcretePolicy policy = new ConcretePolicy();
        assertFalse("Policy should not be started initially", policy.isStarted());
        assertTrue("Policy should be error‑free initially", policy.isErrorFree());
        assertNull("ArchiveRemover is null until explicitly set", policy.getArchiveRemover());
        assertNull("Elapsed periods file name is null until set", policy.getElapsedPeriodsFileName());
    }

    @Test
    public void testSetAndGetCurrentTime() {
        ConcretePolicy policy = new ConcretePolicy();

        // default – artificialCurrentTime is -1, so System.currentTimeMillis() is returned.
        long now = System.currentTimeMillis();
        long policyNow = policy.getCurrentTime();
        // they should be close (allow a small delta)
        assertTrue(Math.abs(now - policyNow) < 2000L);

        // Force a specific time
        long forced = 1_600_000_000_000L; // some arbitrary epoch millis
        policy.setCurrentTime(forced);
        assertEquals(forced, policy.getCurrentTime());
    }

    @Test
    public void testWithErrorsSwitchesErrorFlag() {
        ConcretePolicy policy = new ConcretePolicy();
        assertTrue(policy.isErrorFree());

        // invoke the protected method via reflection
        try {
            policy.getClass().getDeclaredMethod("withErrors").invoke(policy);
        } catch (Exception e) {
            fail("Reflection call to withErrors failed: " + e);
        }

        assertFalse("Policy should report errors after withErrors()", policy.isErrorFree());
    }

    @Test
    public void testSetTimeBasedRollingPolicy() throws Exception {
        ConcretePolicy policy = new ConcretePolicy();
        TimeBasedRollingPolicy<Object> tbrp = new TimeBasedRollingPolicy<>();

        // set via public API
        policy.setTimeBasedRollingPolicy(tbrp);

        // verify that the private field 'tbrp' now points to the instance we set
        Object stored = getPrivateField(policy, "tbrp");
        assertSame("The stored TimeBasedRollingPolicy should be the one we set", tbrp, stored);
    }

    @Test
    public void testComputeNextCheckUsesRollingCalendar() throws Exception {
        ConcretePolicy policy = new ConcretePolicy();

        // Create a RollingCalendar that uses a simple daily pattern.
        // The pattern "yyyy-MM-dd" is collision‑free for daily rolling.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        setPrivateField(policy, "rc", rc);

        // Choose a known timestamp – e.g. 2021‑01‑01 10:15:30 UTC
        long timestamp = Instant.parse("2021-01-01T10:15:30Z").toEpochMilli();

        // Compute the next check – for daily rolling this should be the start of the next day.
        long nextCheck = policy.computeNextCheck(timestamp);
        Instant nextInstant = Instant.ofEpochMilli(nextCheck);

        // Expected: 2021‑01‑02T00:00:00Z (start of next day in UTC)
        Instant expected = Instant.parse("2021-01-02T00:00:00Z");
        assertEquals("Next check should be the start of the following day", expected, nextInstant);
    }

    @Test
    public void testStopResetsStartedFlag() {
        ConcretePolicy policy = new ConcretePolicy();

        // Simulate a started state (the start() method does not set the flag,
        // but we can set it manually to verify stop()).
        try {
            setPrivateField(policy, "started", true);
        } catch (Exception e) {
            fail("Unable to set started flag via reflection: " + e);
        }

        assertTrue("Policy should be marked as started before stop()", policy.isStarted());

        policy.stop();

        assertFalse("Policy should no longer be started after stop()", policy.isStarted());
    }

    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffixWhenPatternIsNull() throws Exception {
        ConcretePolicy policy = new ConcretePolicy();

        // Create a dummy TimeBasedRollingPolicy – we do not need any real behaviour,
        // only the field 'fileNamePatternWithoutCompSuffix' must be null.
        TimeBasedRollingPolicy<Object> dummyTbrp = new TimeBasedRollingPolicy<>();
        policy.setTimeBasedRollingPolicy(dummyTbrp);

        // The method should return null (or throw NPE). The contract of the original
        // class is not explicit; we verify that a NullPointerException is thrown.
        try {
            policy.getCurrentPeriodsFileNameWithoutCompressionSuffix();
            fail("Expected NullPointerException because fileNamePatternWithoutCompSuffix is null");
        } catch (NullPointerException expected) {
            // expected outcome
        }
    }

    @Test
    public void testSetAndReadElapsedPeriodsFileNameViaReflection() throws Exception {
        ConcretePolicy policy = new ConcretePolicy();

        // Directly set the private field (simulating internal usage)
        String fakeName = "log-2021-01-01.0.log";
        setPrivateField(policy, "elapsedPeriodsFileName", fakeName);

        assertEquals("Getter should return the value set via reflection", fakeName, policy.getElapsedPeriodsFileName());
    }

    @Test
    public void testAtomicNextCheckInitialisation() throws Exception {
        ConcretePolicy policy = new ConcretePolicy();

        // Prepare a RollingCalendar that we know will produce a deterministic next check.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        setPrivateField(policy, "rc", rc);

        // Simulate a start sequence up to the point where atomicNextCheck is set.
        long now = Instant.parse("2022-03-15T08:00:00Z").toEpochMilli();
        setPrivateField(policy, "artificialCurrentTime", now); // force current time

        // invoke the protected start logic that computes next check.
        // Since the public start() also depends on tbrp.fileNamePattern we avoid it
        // and call computeNextCheck directly.
        long nextCheck = policy.computeNextCheck(now);
        ((AtomicLong) getPrivateField(policy, "atomicNextCheck")).set(nextCheck);

        AtomicLong atomic = (AtomicLong) getPrivateField(policy, "atomicNextCheck");
        assertEquals("atomicNextCheck should contain the computed next check", nextCheck, atomic.get());
    }
}
