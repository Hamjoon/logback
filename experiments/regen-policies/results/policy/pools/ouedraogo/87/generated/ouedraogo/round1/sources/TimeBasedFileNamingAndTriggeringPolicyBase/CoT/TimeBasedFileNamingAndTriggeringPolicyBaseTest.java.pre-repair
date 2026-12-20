package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBaseTest {

    /**
     * Concrete subclass that simply exposes the protected members of the abstract base
     * class so that they can be exercised from the tests.
     */
    public static class TestablePolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        /** expose protected computeNextCheck */
        public long publicComputeNextCheck(long timestamp) {
            return computeNextCheck(timestamp);
        }

        /** expose protected withErrors */
        public void triggerWithErrors() {
            withErrors();
        }

        /** expose protected isErrorFree */
        public boolean publicIsErrorFree() {
            return isErrorFree();
        }

        /** expose protected setDateInCurrentPeriod (used only internally) */
        public void setDateInCurrentPeriodPublic(long timestamp) {
            setDateInCurrentPeriod(timestamp);
        }

        /** expose protected dateInCurrentPeriod for assertions */
        public Instant getDateInCurrentPeriod() {
            return dateInCurrentPeriod;
        }

        /** expose protected atomicNextCheck for assertions */
        public AtomicLong getAtomicNextCheck() {
            return atomicNextCheck;
        }
    }

    /**
     * Minimal stub of {@link DateTokenConverter} that returns a fixed date pattern
     * and no time‑zone (i.e. {@code getZoneId()} returns {@code null}).
     */
    public static class StubDateTokenConverter extends DateTokenConverter<Object> {
        @Override
        public String getDatePattern() {
            return "yyyy-MM-dd";
        }

        @Override
        public java.time.ZoneId getZoneId() {
            return null; // no explicit zone
        }
    }

    /**
     * Minimal stub that mimics the part of Logback's {@code FileNamePattern}
     * used by {@code TimeBasedFileNamingAndTriggeringPolicyBase.start()}.
     */
    public static class StubFileNamePattern {
        private final StubDateTokenConverter converter = new StubDateTokenConverter();

        public DateTokenConverter<Object> getPrimaryDateTokenConverter() {
            return converter;
        }

        public String getPattern() {
            return "log-%d{yyyy-MM-dd}.log";
        }
    }

    /**
     * A very small concrete subclass of {@link TimeBasedRollingPolicy} that
     * overrides only the method used by the policy base during {@code start()}.
     */
    public static class DummyTimeBasedRollingPolicy<E> extends TimeBasedRollingPolicy<E> {
        @Override
        public String getParentsRawFileProperty() {
            // No parent file property – forces the policy to use the current time.
            return null;
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1.  Simple getters / setters                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsStartedDefaultIsFalse() {
        TestablePolicy p = new TestablePolicy();
        assertFalse("Policy should not be started after construction", p.isStarted());
    }

    @Test
    public void testSetAndGetCurrentTime() {
        TestablePolicy p = new TestablePolicy();
        long forced = 1_623_456_789L;
        p.setCurrentTime(forced);
        assertEquals("getCurrentTime() must return the forced value", forced, p.getCurrentTime());
    }

    @Test
    public void testGetCurrentTimeFallsBackToSystemTime() {
        TestablePolicy p = new TestablePolicy();
        // Ensure the artificial time is the default (“not forced”)
        p.setCurrentTime(-1L);
        long before = System.currentTimeMillis();
        long now = p.getCurrentTime();
        long after = System.currentTimeMillis();

        assertTrue("Returned time must be >= time captured before the call", now >= before);
        assertTrue("Returned time must be <= time captured after the call", now <= after);
    }

    @Test
    public void testGetElapsedPeriodsFileNameReturnsNullByDefault() {
        TestablePolicy p = new TestablePolicy();
        assertNull("elapsedPeriodsFileName is not set by default", p.getElapsedPeriodsFileName());
    }

    @Test
    public void testGetArchiveRemoverReturnsNullByDefault() {
        TestablePolicy p = new TestablePolicy();
        assertNull("archiveRemover is not set by default", p.getArchiveRemover());
    }

    /* --------------------------------------------------------------------- */
    /* 2.  withErrors / isErrorFree                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testWithErrorsMarksPolicyAsNotErrorFree() {
        TestablePolicy p = new TestablePolicy();
        assertTrue("Policy should be error‑free before any error", p.publicIsErrorFree());
        p.triggerWithErrors();
        assertFalse("Policy should not be error‑free after withErrors()", p.publicIsErrorFree());
    }

    /* --------------------------------------------------------------------- */
    /* 3.  start() – error handling (no date token)                           */
    /* --------------------------------------------------------------------- */

    @Test(expected = IllegalStateException.class)
    public void testStartThrowsWhenFileNamePatternHasNoDateToken() throws Exception {
        TestablePolicy p = new TestablePolicy();

        // Prepare a dummy rolling policy whose fileNamePattern returns null for the token.
        DummyTimeBasedRollingPolicy<Object> dummy = new DummyTimeBasedRollingPolicy<>();

        // Use reflection to inject a stub FileNamePattern that returns null for the primary token.
        Class<?> tbrpClass = TimeBasedRollingPolicy.class;
        Field fileNamePatternField = tbrpClass.getDeclaredField("fileNamePattern");
        fileNamePatternField.setAccessible(true);
        // Create a stub that returns null for the date token.
        Object stubPattern = new Object() {
            public DateTokenConverter<Object> getPrimaryDateTokenConverter() {
                return null;
            }

            public String getPattern() {
                return "log-%d{yyyy-MM-dd}.log";
            }
        };
        fileNamePatternField.set(dummy, stubPattern);

        // Wire the dummy rolling policy into the policy base.
        p.setTimeBasedRollingPolicy(dummy);

        // This call must throw IllegalStateException because the token is missing.
        p.start();
    }

    /* --------------------------------------------------------------------- */
    /* 4.  start() – normal initialisation                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartInitialisesCalendarAndNextCheck() throws Exception {
        TestablePolicy p = new TestablePolicy();

        // Create a dummy rolling policy and inject a proper StubFileNamePattern.
        DummyTimeBasedRollingPolicy<Object> dummy = new DummyTimeBasedRollingPolicy<>();

        // Inject the stub pattern via reflection.
        Field fileNamePatternField = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePattern");
        fileNamePatternField.setAccessible(true);
        fileNamePatternField.set(dummy, new StubFileNamePattern());

        // Wire it.
        p.setTimeBasedRollingPolicy(dummy);

        // Force a known current time so the test is deterministic.
        long forcedNow = Instant.parse("2023-01-15T10:15:30.00Z").toEpochMilli();
        p.setCurrentTime(forcedNow);

        // Invoke start – this should *not* throw and should initialise internal state.
        p.start();

        // Verify that the dateInCurrentPeriod was set to the forced instant.
        assertEquals("dateInCurrentPeriod should match the forced time",
                Instant.ofEpochMilli(forcedNow), p.getDateInCurrentPeriod());

        // Verify that atomicNextCheck has been computed and is greater than the current time.
        long nextCheck = p.getAtomicNextCheck().get();
        assertTrue("nextCheck must be greater than the current timestamp", nextCheck > forcedNow);

        // Verify that the RollingCalendar instance was created (indirectly via nextCheck).
        // Compute the expected next check using the same RollingCalendar logic.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        long expected = rc.getNextTriggeringDate(Instant.ofEpochMilli(forcedNow)).toEpochMilli();
        assertEquals("Computed next check must match RollingCalendar's calculation", expected, nextCheck);
    }

    /* --------------------------------------------------------------------- */
    /* 5.  computeNextCheck – direct verification                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testComputeNextCheckReturnsCorrectValue() throws Exception {
        TestablePolicy p = new TestablePolicy();

        // Prepare a dummy rolling policy with a valid pattern.
        DummyTimeBasedRollingPolicy<Object> dummy = new DummyTimeBasedRollingPolicy<>();
        Field fileNamePatternField = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePattern");
        fileNamePatternField.setAccessible(true);
        fileNamePatternField.set(dummy, new StubFileNamePattern());

        p.setTimeBasedRollingPolicy(dummy);

        // Initialise the internal RollingCalendar by calling start().
        // Use a deterministic timestamp.
        long baseTime = Instant.parse("2022-12-01T00:00:00Z").toEpochMilli();
        p.setCurrentTime(baseTime);
        p.start();

        // Now call the exposed computeNextCheck directly.
        long computed = p.publicComputeNextCheck(baseTime);

        // Expected value using the same RollingCalendar instance.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        long expected = rc.getNextTriggeringDate(Instant.ofEpochMilli(baseTime)).toEpochMilli();

        assertEquals("publicComputeNextCheck must delegate to RollingCalendar", expected, computed);
    }

    /* --------------------------------------------------------------------- */
    /* 6.  stop() – simple state change                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStopResetsStartedFlag() {
        TestablePolicy p = new TestablePolicy();
        // Manually set the flag to true to simulate a started policy.
        // The flag is package‑private, so use reflection.
        try {
            Field startedField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("started");
            startedField.setAccessible(true);
            startedField.setBoolean(p, true);
        } catch (Exception e) {
            fail("Reflection failed while setting started flag: " + e);
        }

        assertTrue("Policy should be reported as started before stop()", p.isStarted());

        p.stop();

        assertFalse("Policy should report not started after stop()", p.isStarted());
    }
}
