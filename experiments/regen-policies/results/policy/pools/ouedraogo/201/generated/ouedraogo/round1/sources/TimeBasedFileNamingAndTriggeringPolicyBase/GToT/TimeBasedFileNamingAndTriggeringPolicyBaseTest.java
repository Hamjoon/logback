package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.File;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 *
 * <p>The test class creates a concrete subclass {@code TestPolicy} that implements the
 * single abstract method {@link TimeBasedFileNamingAndTriggeringPolicyBase#isTriggeringEvent(File, Object)}.
 * The subclass also exposes protected members (e.g. {@code rc}, {@code dateInCurrentPeriod})
 * through package‑private setters / getters so that the behaviour of the base class can be
 * verified without resorting to mocks or external Logback infrastructure.</p>
 *
 * <p>The suite covers:</p>
 * <ul>
 *   <li>Public API sanity checks (getter / setter behaviour).</li>
 *   <li>Correct handling of artificial current time.</li>
 *   <li>Correct calculation of the next triggering instant via {@code computeNextCheck}.</li>
 *   <li>Edge‑case handling such as negative timestamps, {@code Long.MAX_VALUE}, and the
 *       error‑state flag.</li>
 * </ul>
 */
public class TimeBasedFileNamingAndTriggeringPolicyBaseTest {

    /**
     * Minimal concrete implementation of the abstract base class.
     * Only the {@code isTriggeringEvent} method is required for compilation.
     * Additional helper methods expose protected fields for testing.
     */
    static class TestPolicy<E> extends TimeBasedFileNamingAndTriggeringPolicyBase<E> {

        // ---------------------------------------------------------------------
        // Implementation of abstract contract
        // ---------------------------------------------------------------------
        @Override
        public boolean isTriggeringEvent(File activeFile, E event) {
            // Trivial implementation – not used in the current tests.
            return false;
        }

        // ---------------------------------------------------------------------
        // Helper methods to expose protected members
        // ---------------------------------------------------------------------
        void setRollingCalendar(RollingCalendar rc) {
            this.rc = rc;
        }

        RollingCalendar getRollingCalendar() {
            return this.rc;
        }

        Instant getDateInCurrentPeriod() {
            return this.dateInCurrentPeriod;
        }

        void setDateInCurrentPeriod(long timestamp) {
            super.setDateInCurrentPeriod(timestamp);
        }

        long computeNextCheckPublic(long timestamp) {
            return super.computeNextCheck(timestamp);
        }

        AtomicLong getAtomicNextCheck() {
            return this.atomicNextCheck;
        }
    }

    // -------------------------------------------------------------------------
    // 1. Verify default state of a freshly created policy
    // -------------------------------------------------------------------------
    @Test
    public void defaultState_isStartedFalse_andErrorFreeTrue() {
        TestPolicy<Object> policy = new TestPolicy<>();
        assertFalse("Policy should not be started initially", policy.isStarted());
        assertTrue("Policy should be error‑free initially", policy.isErrorFree());
    }

    // -------------------------------------------------------------------------
    // 2. setCurrentTime / getCurrentTime – normal and edge values
    // -------------------------------------------------------------------------
    @Test
    public void getCurrentTime_returnsArtificialWhenSet() {
        TestPolicy<Object> policy = new TestPolicy<>();
        long forced = 1_600_000_000_000L; // some fixed epoch‑ms
        policy.setCurrentTime(forced);
        assertEquals("Forced current time must be returned", forced, policy.getCurrentTime());
    }

    @Test
    public void getCurrentTime_returnsSystemTimeWhenNotForced() {
        TestPolicy<Object> policy = new TestPolicy<>();
        long before = System.currentTimeMillis();
        long actual = policy.getCurrentTime();
        long after = System.currentTimeMillis();

        assertTrue("Returned time should be within the call window",
                actual >= before && actual <= after);
    }

    @Test
    public void setCurrentTime_allowsExtremeValues() {
        TestPolicy<Object> policy = new TestPolicy<>();

        // Zero (epoch)
        policy.setCurrentTime(0L);
        assertEquals(0L, policy.getCurrentTime());

        // Long.MAX_VALUE (far future)
        policy.setCurrentTime(Long.MAX_VALUE);
        assertEquals(Long.MAX_VALUE, policy.getCurrentTime());

        // Negative value – should be treated as a forced time as well
        long negative = -12345L;
        policy.setCurrentTime(negative);
        assertEquals(negative, policy.getCurrentTime());
    }

    // -------------------------------------------------------------------------
    // 3. withErrors / isErrorFree flag handling
    // -------------------------------------------------------------------------
    @Test
    public void withErrors_flipsErrorFreeFlag() {
        TestPolicy<Object> policy = new TestPolicy<>();
        assertTrue(policy.isErrorFree());
        policy.withErrors();
        assertFalse(policy.isErrorFree());
    }

    // -------------------------------------------------------------------------
    // 4. setDateInCurrentPeriod & getter exposure
    // -------------------------------------------------------------------------
    @Test
    public void setDateInCurrentPeriod_storesInstantCorrectly() {
        TestPolicy<Object> policy = new TestPolicy<>();
        long ts = 1_600_000_000_123L;
        policy.setDateInCurrentPeriod(ts);
        Instant stored = policy.getDateInCurrentPeriod();
        assertEquals("Instant should match supplied timestamp", Instant.ofEpochMilli(ts), stored);
    }

    // -------------------------------------------------------------------------
    // 5. computeNextCheck – basic periodicity (daily) and edge cases
    // -------------------------------------------------------------------------
    /**
     * Helper that builds a {@link RollingCalendar} for a daily pattern.
     */
    private RollingCalendar dailyCalendar() {
        // Simple ISO‑like date pattern – daily period.
        return new RollingCalendar("yyyy-MM-dd");
    }

    @Test
    public void computeNextCheck_returnsNextDayMidnight_forDailyPattern() {
        TestPolicy<Object> policy = new TestPolicy<>();
        RollingCalendar rc = dailyCalendar();
        policy.setRollingCalendar(rc);

        // Choose a timestamp that is exactly 10:30 on 2020‑09‑01 UTC
        Instant instant = Instant.parse("2020-09-01T10:30:00Z");
        long ts = instant.toEpochMilli();

        long nextCheck = policy.computeNextCheckPublic(ts);
        // Expected next trigger is the start of 2020‑09‑02 (midnight UTC)
        Instant expected = Instant.parse("2020-09-02T00:00:00Z");
        assertEquals("Next check should be start of next day", expected.toEpochMilli(), nextCheck);
    }

    @Test
    public void computeNextCheck_handlesEpochStart() {
        TestPolicy<Object> policy = new TestPolicy<>();
        RollingCalendar rc = dailyCalendar();
        policy.setRollingCalendar(rc);

        long epoch = 0L; // 1970‑01‑01T00:00:00Z
        long next = policy.computeNextCheckPublic(epoch);
        Instant expected = Instant.parse("1970-01-02T00:00:00Z");
        assertEquals(expected.toEpochMilli(), next);
    }

    @Test
    public void computeNextCheck_withFarFutureTimestamp() {
        TestPolicy<Object> policy = new TestPolicy<>();
        RollingCalendar rc = dailyCalendar();
        policy.setRollingCalendar(rc);

        // Use a date far in the future (year 3000)
        Instant farFuture = Instant.parse("3000-01-01T12:00:00Z");
        long ts = farFuture.toEpochMilli();

        long next = policy.computeNextCheckPublic(ts);
        Instant expected = Instant.parse("3000-01-02T00:00:00Z");
        assertEquals(expected.toEpochMilli(), next);
    }

    // -------------------------------------------------------------------------
    // 6. getArchiveRemover default value (null) and mutability via setter
    // -------------------------------------------------------------------------
    @Test
    public void getArchiveRemover_returnsNullWhenNotSet() {
        TestPolicy<Object> policy = new TestPolicy<>();
        assertNull("ArchiveRemover should be null by default", policy.getArchiveRemover());
    }

    @Test
    public void setTimeBasedRollingPolicy_assignsReference() {
        TestPolicy<Object> policy = new TestPolicy<>();
        TimeBasedRollingPolicy<Object> dummy = new TimeBasedRollingPolicy<>();
        policy.setTimeBasedRollingPolicy(dummy);
        // Use reflection to verify the protected field (allowed in test code)
        try {
            java.lang.reflect.Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class
                    .getDeclaredField("tbrp");
            f.setAccessible(true);
            Object value = f.get(policy);
            assertSame("tbrp field should reference the supplied policy", dummy, value);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    // -------------------------------------------------------------------------
    // 7. atomicNextCheck initialisation and visibility
    // -------------------------------------------------------------------------
    @Test
    public void atomicNextCheck_isZeroInitially() {
        TestPolicy<Object> policy = new TestPolicy<>();
        assertEquals("Atomic next check should start at 0", 0L,
                policy.getAtomicNextCheck().get());
    }

    // -------------------------------------------------------------------------
    // 8. Integration style test: simulate a start‑up sequence without
    //    invoking the real {@code start()} (which depends on many Logback
    //    internals). We manually initialise the fields that {@code start()}
    //    would have set and verify that the policy behaves as expected.
    // -------------------------------------------------------------------------
    @Test
    public void manualInitialisation_mimicsStartBehaviour() {
        TestPolicy<Object> policy = new TestPolicy<>();

        // 1. Provide a RollingCalendar (daily)
        RollingCalendar rc = dailyCalendar();
        policy.setRollingCalendar(rc);

        // 2. Simulate setting the current period to a known instant
        Instant now = Instant.parse("2022-05-15T08:45:00Z");
        policy.setDateInCurrentPeriod(now.toEpochMilli());

        // 3. Compute the next check – should be next day midnight
        long expectedNext = Instant.parse("2022-05-16T00:00:00Z").toEpochMilli();
        long actualNext = policy.computeNextCheckPublic(now.toEpochMilli());

        assertEquals(expectedNext, actualNext);
        // store the computed value in the atomic field as start() would do
        policy.getAtomicNextCheck().set(actualNext);
        assertEquals(expectedNext, policy.getAtomicNextCheck().get());
    }
}
