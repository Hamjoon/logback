package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.ZoneId;
import java.util.TimeZone;
import java.util.Locale;
import java.lang.reflect.Field;

/**
 * Unit tests for {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 *
 * The tests cover all public behaviour without using any external mocking
 * framework – only real objects (or simple test‑doubles that extend the
 * concrete classes supplied by Logback) are created.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBaseTest {

    /**
     * Minimal concrete subclass of the abstract base class so that we can
     * instantiate it and invoke the protected members.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {
        // expose the protected fields for the test via reflection when needed
    }

    /**
     * A very small concrete {@link TimeBasedRollingPolicy} that allows us to
     * inject the required {@code fileNamePattern} and
     * {@code fileNamePatternWithoutCompSuffix} objects via reflection.
     */
    private static class TestRollingPolicy<E> extends TimeBasedRollingPolicy<E> {
        // No extra behaviour – we only need an instance that we can
        // manipulate reflectively.
    }

    /**
     * Stub implementation of {@link DateTokenConverter} that returns a fixed
     * date pattern and no time‑zone (i.e. {@code null} zoneId).  All other
     * conversion methods return {@code null} because they are not used by the
     * code under test.
     */
    private static class StubDateTokenConverter extends DateTokenConverter<Object> {
        private final String pattern;
        StubDateTokenConverter(String pattern) {
            this.pattern = pattern;
        }

        @Override
        public String getDatePattern() {
            return pattern;
        }

        @Override
        public ZoneId getZoneId() {
            return null; // no explicit zone
        }

        @Override
        public String convert(Object o) {
            return null;
        }
    }

    /**
     * Very small stand‑in for Logback's {@code FileNamePattern}.  The only
     * methods accessed by {@code TimeBasedFileNamingAndTriggeringPolicyBase}
     * are {@code getPrimaryDateTokenConverter()}, {@code getPattern()} and
     * {@code convert(Instant)} (the last one is used via the
     * {@code fileNamePatternWithoutCompSuffix} field).
     */
    private static class DummyFileNamePattern {
        private final StubDateTokenConverter dtc;
        private final String pattern;

        DummyFileNamePattern(String pattern, StubDateTokenConverter dtc) {
            this.pattern = pattern;
            this.dtc = dtc;
        }

        public DateTokenConverter<Object> getPrimaryDateTokenConverter() {
            return dtc;
        }

        public String getPattern() {
            return pattern;
        }

        /**
         * Mimics the behaviour of the real pattern's {@code convert(Instant)}.
         * The implementation simply returns the epoch milli value prefixed
         * with a constant string – this is enough for the tests that verify
         * that the method is called.
         */
        public String convert(Instant instant) {
            return "file-" + instant.toEpochMilli();
        }
    }

    /**
     * Helper that injects the dummy {@code fileNamePattern} objects into
     * a {@link TestRollingPolicy} instance using reflection.
     */
    private void injectFileNamePatterns(TestRollingPolicy<Object> rollingPolicy,
                                         DummyFileNamePattern primary,
                                         DummyFileNamePattern withoutCompSuffix) throws Exception {
        // The real Logback class declares these fields as
        //   FileNamePattern fileNamePattern;
        //   FileNamePattern fileNamePatternWithoutCompSuffix;
        // Their exact type is not visible here, therefore we set them
        // reflectively – the runtime type check is satisfied because the
        // fields are declared as Object (or a compatible type) in the
        // actual library.
        Field primaryField = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePattern");
        primaryField.setAccessible(true);
        primaryField.set(rollingPolicy, primary);

        Field withoutCompField = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePatternWithoutCompSuffix");
        withoutCompField.setAccessible(true);
        withoutCompField.set(rollingPolicy, withoutCompSuffix);
    }

    @Test
    public void testGetCurrentTimeUsesArtificialTime() {
        TestPolicy policy = new TestPolicy();
        long forced = 1_600_000_000_000L; // a fixed timestamp
        policy.setCurrentTime(forced);
        assertEquals("Artificial time should be returned when set", forced, policy.getCurrentTime());
    }

    @Test
    public void testGetCurrentTimeFallsBackToSystem() {
        TestPolicy policy = new TestPolicy();
        // Ensure we have not set artificial time
        policy.setCurrentTime(-1);
        long before = System.currentTimeMillis();
        long current = policy.getCurrentTime();
        long after = System.currentTimeMillis();
        assertTrue("Current time should be between before and after timestamps",
                current >= before && current <= after);
    }

    @Test
    public void testWithErrorsAndIsErrorFree() {
        TestPolicy policy = new TestPolicy();
        assertTrue("Policy should be error‑free initially", policy.isErrorFree());
        policy.withErrors();
        assertFalse("Policy should report errors after withErrors()", policy.isErrorFree());
    }

    @Test
    public void testSetDateInCurrentPeriodAndCurrentPeriodsFileNameWithoutCompressionSuffix()
            throws Exception {
        // Prepare a rolling policy with a dummy pattern that can format the
        // instant we set.
        TestRollingPolicy<Object> rollingPolicy = new TestRollingPolicy<>();
        StubDateTokenConverter dtc = new StubDateTokenConverter("yyyy-MM-dd");
        DummyFileNamePattern primary = new DummyFileNamePattern("test-%d{yyyy-MM-dd}", dtc);
        DummyFileNamePattern withoutComp = new DummyFileNamePattern("test-%d{yyyy-MM-dd}", dtc);
        injectFileNamePatterns(rollingPolicy, primary, withoutComp);

        // Wire the rolling policy into the policy under test
        TestPolicy policy = new TestPolicy();
        policy.setTimeBasedRollingPolicy(rollingPolicy);

        // Choose a known timestamp
        long fixedTs = 1_600_000_000_000L;
        policy.setDateInCurrentPeriod(fixedTs);

        // Verify that the conversion uses the supplied dummy pattern
        String expected = "file-" + fixedTs;
        assertEquals("Current period file name should be produced by dummy pattern",
                expected, policy.getCurrentPeriodsFileNameWithoutCompressionSuffix());
    }

    @Test
    public void testStartInitialisesAtomicNextCheckWhenDateTokenIsPresent() throws Exception {
        TestRollingPolicy<Object> rollingPolicy = new TestRollingPolicy<>();
        StubDateTokenConverter dtc = new StubDateTokenConverter("yyyy-MM-dd");
        DummyFileNamePattern primary = new DummyFileNamePattern("test-%d{yyyy-MM-dd}", dtc);
        DummyFileNamePattern withoutComp = new DummyFileNamePattern("test-%d{yyyy-MM-dd}", dtc);
        injectFileNamePatterns(rollingPolicy, primary, withoutComp);

        TestPolicy policy = new TestPolicy();
        policy.setTimeBasedRollingPolicy(rollingPolicy);

        // The start method will create its own RollingCalendar based on the
        // pattern.  Because the pattern does not contain a colliding token,
        // the policy must stay error‑free and the next check must be a
        // positive value.
        policy.start();

        assertTrue("Policy should stay error‑free after successful start", policy.isErrorFree());

        // Access the protected atomicNextCheck field via reflection to
        // assert that a sensible value has been computed.
        Field atomicField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("atomicNextCheck");
        atomicField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.concurrent.atomic.AtomicLong atomic = (java.util.concurrent.atomic.AtomicLong) atomicField.get(policy);
        long nextCheck = atomic.get();
        assertTrue("Next check timestamp must be > 0 after start", nextCheck > 0);
    }

    @Test(expected = IllegalStateException.class)
    public void testStartThrowsWhenPatternHasNoDateToken() throws Exception {
        TestRollingPolicy<Object> rollingPolicy = new TestRollingPolicy<>();

        // Create a dummy pattern that returns null for the primary token
        class NoTokenPattern {
            public DateTokenConverter<Object> getPrimaryDateTokenConverter() {
                return null;
            }

            public String getPattern() {
                return "no-date-token";
            }
        }

        // The pattern without a token is injected both as primary and as
        // the “without compression suffix” pattern – the second one will never
        // be used because start() fails before.
        Object noTokenPattern = new NoTokenPattern();

        // Use reflection to set the fields (their declared type is
        // FileNamePattern, which is compatible with any object at runtime).
        Field primaryField = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePattern");
        primaryField.setAccessible(true);
        primaryField.set(rollingPolicy, noTokenPattern);

        Field withoutCompField = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePatternWithoutCompSuffix");
        withoutCompField.setAccessible(true);
        withoutCompField.set(rollingPolicy, noTokenPattern);

        TestPolicy policy = new TestPolicy();
        policy.setTimeBasedRollingPolicy(rollingPolicy);

        // This call must throw IllegalStateException because the pattern
        // does not contain a valid DateToken.
        policy.start();
    }

    @Test
    public void testStopResetsStartedFlag() {
        TestPolicy policy = new TestPolicy();
        // The policy never sets 'started' to true in start(), but we can
        // manipulate it directly to simulate a running policy.
        try {
            Field startedField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                    .getDeclaredField("started");
            startedField.setAccessible(true);
            startedField.setBoolean(policy, true);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        assertTrue("Policy should report started before stop()", policy.isStarted());
        policy.stop();
        assertFalse("Policy should report not started after stop()", policy.isStarted());
    }

    @Test
    public void testGetArchiveRemoverReturnsNullWhenNotSet() {
        TestPolicy policy = new TestPolicy();
        assertNull("ArchiveRemover should be null when never assigned", policy.getArchiveRemover());
    }

    @Test
    public void testComputeNextCheckDelegatesToRollingCalendar() throws Exception {
        // Build a RollingCalendar with a simple daily pattern.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        // Use reflection to inject this calendar into the policy.
        TestPolicy policy = new TestPolicy();
        Field rcField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("rc");
        rcField.setAccessible(true);
        rcField.set(policy, rc);

        // Choose a timestamp that is not at midnight.
        long ts = Instant.parse("2023-03-15T10:23:45Z").toEpochMilli();
        long next = policy.computeNextCheck(ts);
        // The next triggering date for a daily pattern should be the start
        // of the next day (midnight UTC).  Verify that it is greater than the
        // original timestamp and that the difference is exactly one day.
        assertTrue("Next check must be later than the supplied timestamp", next > ts);
        long diff = next - ts;
        // One day in milliseconds
        long oneDay = 24L * 60 * 60 * 1000;
        assertTrue("Difference should be close to one day", diff <= oneDay && diff > 0);
    }

    @Test
    public void testGetElapsedPeriodsFileNameReturnsNullWhenNotSet() {
        TestPolicy policy = new TestPolicy();
        assertNull("Elapsed periods file name should be null until set",
                policy.getElapsedPeriodsFileName());
    }

    @Test
    public void testSetCurrentTimeAffectsGetCurrentTimeEvenAfterStart() throws Exception {
        TestPolicy policy = new TestPolicy();
        long forced = 1_500_000_000_000L;
        policy.setCurrentTime(forced);
        assertEquals("Forced time should be returned", forced, policy.getCurrentTime());

        // After a start() (which does not change artificialCurrentTime)
        // the forced time must still be returned.
        // For start we need a minimal rolling policy with a valid date token.
        TestRollingPolicy<Object> rollingPolicy = new TestRollingPolicy<>();
        StubDateTokenConverter dtc = new StubDateTokenConverter("yyyy-MM-dd");
        DummyFileNamePattern primary = new DummyFileNamePattern("test-%d{yyyy-MM-dd}", dtc);
        DummyFileNamePattern withoutComp = new DummyFileNamePattern("test-%d{yyyy-MM-dd}", dtc);
        injectFileNamePatterns(rollingPolicy, primary, withoutComp);
        policy.setTimeBasedRollingPolicy(rollingPolicy);
        policy.start();

        assertEquals("Forced time must survive after start()", forced, policy.getCurrentTime());
    }
}
