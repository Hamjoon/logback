package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.io.File;
import java.time.Instant;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBaseTest {

    /**
     * Minimal concrete implementation of the abstract base class.
     * The only abstract method is {@link #isTriggeringEvent(File, Object)} which we
     * simply return {@code false} for the purpose of the tests.
     */
    private static class SimplePolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {
        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
            return false;
        }
    }

    /**
     * A {@link RollingCalendar} that returns a deterministic next triggering date.
     * This allows us to test {@link TimeBasedFileNamingAndTriggeringPolicyBase#computeNextCheck(long)}.
     */
    private static class FixedRollingCalendar extends RollingCalendar {
        private final Instant fixedNextTrigger;

        FixedRollingCalendar(String pattern, Instant fixedNextTrigger) {
            super(pattern);
            this.fixedNextTrigger = fixedNextTrigger;
        }

        @Override
        public Instant getNextTriggeringDate(Instant instant) {
            // ignore the instant supplied – always return the fixed value
            return fixedNextTrigger;
        }
    }

    /**
     * Helper method to create a SimplePolicy with its {@code rc} field replaced by a
     * {@link FixedRollingCalendar}. The field is protected, so we can access it directly
     * because the test lives in the same package.
     */
    private SimplePolicy createPolicyWithFixedCalendar(Instant fixedNextTrigger) {
        SimplePolicy policy = new SimplePolicy();
        policy.rc = new FixedRollingCalendar("yyyy-MM-dd", fixedNextTrigger);
        return policy;
    }

    /*** 1. isStarted() ***/
    @Test
    public void testIsStartedDefaultFalse() {
        SimplePolicy policy = new SimplePolicy();
        assertFalse("Policy should not be started after construction", policy.isStarted());
    }

    /*** 2. start() – NPE when TimeBasedRollingPolicy is not set ***/
    @Test(expected = NullPointerException.class)
    public void testStartWithNullRollingPolicyThrowsNPE() {
        SimplePolicy policy = new SimplePolicy();
        // tbrp is null – the first line of start() will cause a NPE when accessing tbrp.fileNamePattern
        policy.start();
    }

    /*** 3. stop() ***/
    @Test
    public void testStopSetsStartedFalse() {
        SimplePolicy policy = new SimplePolicy();
        // manually set started to true to verify that stop() clears it
        policy.started = true;
        policy.stop();
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }

    /*** 4. computeNextCheck(long) – deterministic next check ***/
    @Test
    public void testComputeNextCheckUsesRollingCalendar() {
        // fixed next trigger = 2025‑01‑01T00:00:00Z (epoch millis = 1735689600000)
        Instant fixedInstant = Instant.ofEpochMilli(1_735_689_600_000L);
        SimplePolicy policy = createPolicyWithFixedCalendar(fixedInstant);

        long timestamp = 1_600_000_000_000L; // arbitrary current timestamp
        long nextCheck = policy.computeNextCheck(timestamp);
        assertEquals("computeNextCheck should return the fixed instant from the RollingCalendar",
                fixedInstant.toEpochMilli(), nextCheck);
    }

    /*** 5. getElapsedPeriodsFileName() ***/
    @Test
    public void testGetElapsedPeriodsFileName() {
        SimplePolicy policy = new SimplePolicy();
        policy.elapsedPeriodsFileName = "myElapsedFile.log";
        assertEquals("myElapsedFile.log", policy.getElapsedPeriodsFileName());
    }

    /*** 6. getCurrentPeriodsFileNameWithoutCompressionSuffix() – NPE when pattern missing ***/
    @Test(expected = NullPointerException.class)
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffixThrowsWhenPatternNull() {
        SimplePolicy policy = new SimplePolicy();
        // dateInCurrentPeriod must be non‑null, otherwise the convert call would also NPE.
        policy.setDateInCurrentPeriod(1_600_000_000_000L);
        // leave tbrp.fileNamePatternWithoutCompSuffix as null – the call should NPE
        policy.getCurrentPeriodsFileNameWithoutCompressionSuffix();
    }

    /*** 7. setDateInCurrentPeriod(long) ***/
    @Test
    public void testSetDateInCurrentPeriodSetsInstant() {
        SimplePolicy policy = new SimplePolicy();
        long ts = 1_610_000_000_000L;
        policy.setDateInCurrentPeriod(ts);
        assertEquals("dateInCurrentPeriod should be set to the supplied timestamp",
                Instant.ofEpochMilli(ts), policy.dateInCurrentPeriod);
    }

    /*** 8. setCurrentTime() / getCurrentTime() – artificial time overrides system time ***/
    @Test
    public void testSetAndGetCurrentTimeOverridesSystemTime() {
        SimplePolicy policy = new SimplePolicy();

        // 1) without setting artificial time – should return system time (allow small delta)
        long before = System.currentTimeMillis();
        long returned = policy.getCurrentTime();
        long after = System.currentTimeMillis();
        assertTrue("Returned time should be between before and after timestamps",
                returned >= before && returned <= after);

        // 2) after setting artificial time – should return exactly that value
        long forced = 1_620_000_000_000L;
        policy.setCurrentTime(forced);
        assertEquals("Forced time should be returned after setCurrentTime()", forced, policy.getCurrentTime());
    }

    /*** 9. setTimeBasedRollingPolicy(TimeBasedRollingPolicy) ***/
    @Test
    public void testSetTimeBasedRollingPolicyAssignsField() {
        SimplePolicy policy = new SimplePolicy();
        TimeBasedRollingPolicy<Object> dummyPolicy = new TimeBasedRollingPolicy<>();
        policy.setTimeBasedRollingPolicy(dummyPolicy);
        assertSame("The tbrp field should reference the provided rolling policy",
                dummyPolicy, policy.tbrp);
    }

    /*** 10. getArchiveRemover() – default null ***/
    @Test
    public void testGetArchiveRemoverReturnsNullWhenNotSet() {
        SimplePolicy policy = new SimplePolicy();
        assertNull("ArchiveRemover should be null if never set", policy.getArchiveRemover());
    }

    /*** 11. withErrors() / isErrorFree() ***/
    @Test
    public void testWithErrorsChangesErrorFreeFlag() {
        SimplePolicy policy = new SimplePolicy();
        assertTrue("Initially errorFree should be true", policy.isErrorFree());
        policy.withErrors();
        assertFalse("After withErrors() errorFree should be false", policy.isErrorFree());
    }

    /*** 12. isErrorFree() default value ***/
    @Test
    public void testIsErrorFreeInitiallyTrue() {
        SimplePolicy policy = new SimplePolicy();
        assertTrue("Policy should be error‑free after construction", policy.isErrorFree());
    }

    /*** 13. atomicNextCheck initial value ***/
    @Test
    public void testAtomicNextCheckInitialValue() {
        SimplePolicy policy = new SimplePolicy();
        assertEquals("Atomic next check should start at 0", 0L, policy.atomicNextCheck.get());
    }

    /*** 14. getCurrentTime when artificialCurrentTime is negative (default) ***/
    @Test
    public void testGetCurrentTimeUsesSystemWhenArtificialIsNegative() {
        SimplePolicy policy = new SimplePolicy();
        policy.artificialCurrentTime = -1; // explicitly set to default negative value
        long sys = System.currentTimeMillis();
        long now = policy.getCurrentTime();
        assertTrue("Returned time should be close to system time", Math.abs(now - sys) < 1000);
    }

    /*** 15. setCurrentTime with a negative value – should still be returned by getCurrentTime ***/
    @Test
    public void testSetCurrentTimeNegativeValueIsReturned() {
        SimplePolicy policy = new SimplePolicy();
        long negative = -12345L;
        policy.setCurrentTime(negative);
        assertEquals("Negative artificial time should be returned unchanged", negative, policy.getCurrentTime());
    }
}
