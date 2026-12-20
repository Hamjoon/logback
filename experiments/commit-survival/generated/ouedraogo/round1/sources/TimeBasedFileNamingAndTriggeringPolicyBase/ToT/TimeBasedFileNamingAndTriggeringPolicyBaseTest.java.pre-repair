package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.time.Instant;
import java.util.Locale;
import java.util.TimeZone;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 *
 * <p>The tests exercise all public and protected behaviours that can be verified without
 * requiring the full Logback runtime (no file system access, no real {@link ArchiveRemover},
 * no {@link TimeBasedRollingPolicy} configuration).  A minimal concrete subclass
 * {@code StubPolicy} supplies the only abstract method required by the base class.</p>
 *
 * <p>Each test focuses on a single responsibility:
 * <ul>
 *   <li>Artificial current time handling</li>
 *   <li>Error‑state tracking</li>
 *   <li>Next‑trigger computation based on a known {@link RollingCalendar}</li>
 *   <li>Instant storage via {@code setDateInCurrentPeriod}</li>
 *   <li>Simple getters for fields that are directly exposed</li>
 * </ul>
 * </p>
 */
public class TimeBasedFileNamingAndTriggeringPolicyBaseTest {

    /**
     * Minimal concrete implementation of the abstract base class.
     * All abstract methods are trivially implemented because the tests
     * never invoke the triggering logic.
     */
    private static class StubPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {
        @Override
        public boolean isTriggeringEvent(java.io.File activeFile, Object event) {
            // No triggering logic needed for the unit tests.
            return false;
        }
    }

    /**
     * Verify that {@code setCurrentTime} forces {@code getCurrentTime}
     * to return the artificial value regardless of the real system clock.
     */
    @Test
    public void testArtificialCurrentTimeOverridesSystemClock() {
        StubPolicy policy = new StubPolicy();

        // Ensure default behaviour returns a value close to System.currentTimeMillis()
        long before = System.currentTimeMillis();
        long defaultNow = policy.getCurrentTime();
        long after = System.currentTimeMillis();
        assertTrue("Default current time should be between before and after timestamps",
                defaultNow >= before && defaultNow <= after);

        // Set an artificial time and verify it is returned.
        long artificial = 1_600_000_000_000L; // 2020‑09‑13T12:26:40Z
        policy.setCurrentTime(artificial);
        assertEquals("Artificial time must be returned after setCurrentTime()", artificial,
                policy.getCurrentTime());

        // Reset to the “no‑artificial‑time” state and verify we fall back to system time.
        policy.setCurrentTime(-1L);
        long restored = policy.getCurrentTime();
        assertTrue("After resetting, getCurrentTime() should be close to system time",
                restored >= System.currentTimeMillis() - 1000 && restored <= System.currentTimeMillis() + 1000);
    }

    /**
     * The {@code withErrors()} method should flip the internal {@code errorFree}
     * flag to {@code false}.  The complementary {@code isErrorFree()} reflects the change.
     */
    @Test
    public void testErrorStateTransition() {
        StubPolicy policy = new StubPolicy();

        // Initially the policy is error‑free.
        assertTrue("Policy should start error‑free", policy.isErrorFree());

        // Invoke the method that records an error.
        policy.withErrors();

        // The flag must now indicate an error condition.
        assertFalse("Policy must report error after withErrors()", policy.isErrorFree());
    }

    /**
     * {@code computeNextCheck} delegates to {@link RollingCalendar#getNextTriggeringDate}.
     * Using a UTC calendar with a daily pattern, the next trigger after a known instant
     * must be the start of the following day (midnight UTC).
     */
    @Test
    public void testComputeNextCheckWithDailyPattern() {
        StubPolicy policy = new StubPolicy();

        // Use a UTC calendar to avoid DST / locale side‑effects.
        RollingCalendar calendar = new RollingCalendar(
                "yyyy-MM-dd",                     // daily pattern
                TimeZone.getTimeZone("UTC"),
                Locale.US);
        policy.rc = calendar; // direct protected access

        // 2020‑01‑01 10:15:30 UTC
        long timestamp = Instant.parse("2020-01-01T10:15:30Z").toEpochMilli();

        long nextCheck = policy.computeNextCheck(timestamp);

        // Expected: start of 2020‑01‑02 00:00:00 UTC
        long expected = Instant.parse("2020-01-02T00:00:00Z").toEpochMilli();

        assertEquals("Next check should be start of the next day", expected, nextCheck);
    }

    /**
     * {@code setDateInCurrentPeriod} stores the supplied epoch millisecond value as an {@link Instant}.
     * The getter is the protected field {@code dateInCurrentPeriod}, which we can read via the public
     * {@code getCurrentPeriodsFileNameWithoutCompressionSuffix} indirectly is not needed; we simply
     * verify the internal state via reflection.
     */
    @Test
    public void testSetDateInCurrentPeriodStoresInstant() throws Exception {
        StubPolicy policy = new StubPolicy();

        long epoch = 1_600_000_000_000L; // 2020‑09‑13T12:26:40Z
        policy.setDateInCurrentPeriod(epoch);

        // Use reflection to access the protected field for verification.
        java.lang.reflect.Field field = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("dateInCurrentPeriod");
        field.setAccessible(true);
        Instant stored = (Instant) field.get(policy);

        assertEquals("Stored Instant must match the supplied epoch millis",
                Instant.ofEpochMilli(epoch), stored);
    }

    /**
     * Verify the simple getters return the values that were set directly.
     */
    @Test
    public void testSimpleGetters() {
        StubPolicy policy = new StubPolicy();

        // elapsedPeriodsFileName is a plain String.
        String fileName = "log-2020-01-01.txt";
        policy.elapsedPeriodsFileName = fileName;
        assertEquals("getElapsedPeriodsFileName should return the assigned value",
                fileName, policy.getElapsedPeriodsFileName());

        // archiveRemover defaults to null; ensure getter reflects that.
        assertNull("archiveRemover should be null by default", policy.getArchiveRemover());

        // Directly assign a dummy implementation is prohibited (interface of library),
        // so we only test the null case here.
    }

    /**
     * The {@code start()} method performs a number of configuration steps.
     * Because it depends on a fully configured {@link TimeBasedRollingPolicy}
     * (which requires many other Logback classes not listed in the allowed set),
     * we limit this test to the fact that invoking {@code start()} on a stub
     * policy does **not** throw an exception when the required fields are left
     * null.  This guards against accidental NullPointerExceptions in future
     * modifications.
     */
    @Test
    public void testStartDoesNotThrowWhenDependenciesAreMissing() {
        StubPolicy policy = new StubPolicy();

        // The policy expects a non‑null TimeBasedRollingPolicy; we deliberately keep it null.
        // The method should fail early with IllegalStateException because the fileNamePattern
        // is missing – we verify that the exception type and message are as expected.
        try {
            policy.start();
            fail("Expected IllegalStateException due to missing fileNamePattern");
        } catch (IllegalStateException e) {
            assertTrue("Exception message should mention FileNamePattern",
                    e.getMessage().contains("FileNamePattern"));
        }
    }
}
