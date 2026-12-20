package ch.qos.logback.core.rolling;
import ch.qos.logback.core.rolling.helper.FileNamePattern;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.TimeZone;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TimeBasedFileNamingAndTriggeringPolicyBaseTest {

    /** A minimal concrete subclass so we can instantiate the abstract base class. */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {
        // No extra behaviour – all logic lives in the base class.
    }

    private TestPolicy policy;
    private TimeBasedRollingPolicy<Object> mockTbrp;
    private DateTokenConverter<Object> mockDateTokenConverter;
    private FileNamePattern mockFileNamePattern;
    private FileNamePattern mockFileNamePatternWithoutCompSuffix;

    @Before
    public void setUp() {
        // Create the concrete policy instance.
        policy = new TestPolicy();

        // Mock the TimeBasedRollingPolicy and the collaborators it exposes.
        mockTbrp = Mockito.mock(TimeBasedRollingPolicy.class);
        mockDateTokenConverter = Mockito.mock(DateTokenConverter.class);
        mockFileNamePattern = Mockito.mock(FileNamePattern.class);
        mockFileNamePatternWithoutCompSuffix = Mockito.mock(FileNamePattern.class);

        // Wire the mocks together as the real start() method expects.
        Mockito.when(mockTbrp.fileNamePattern).thenReturn(mockFileNamePattern);
        Mockito.when(mockTbrp.fileNamePatternWithoutCompSuffix).thenReturn(mockFileNamePatternWithoutCompSuffix);
        Mockito.when(mockFileNamePattern.getPrimaryDateTokenConverter()).thenReturn(mockDateTokenConverter);
        Mockito.when(mockFileNamePattern.getPattern()).thenReturn("log-%d{yyyy-MM-dd}.log");
        Mockito.when(mockDateTokenConverter.getDatePattern()).thenReturn("yyyy-MM-dd");
        Mockito.when(mockDateTokenConverter.getZoneId()).thenReturn(null);
        Mockito.when(mockFileNamePatternWithoutCompSuffix.convert(Mockito.any(Instant.class)))
                .thenAnswer(invocation -> {
                    Instant instant = invocation.getArgument(0);
                    // Simple deterministic conversion for verification.
                    return "log-" + instant.toString() + ".log";
                });

        // The policy needs a reference to its rolling policy.
        policy.setTimeBasedRollingPolicy(mockTbrp);
    }

    @Test
    public void testIsStartedInitiallyFalse() {
        assertFalse("Policy should not be started before start() is called", policy.isStarted());
    }

    @Test
    public void testSetAndGetCurrentTime() {
        long forcedTime = 1_600_000_000_000L; // a fixed epoch milli value
        policy.setCurrentTime(forcedTime);
        assertEquals("getCurrentTime() must return the forced time", forcedTime, policy.getCurrentTime());
    }

    @Test
    public void testGetCurrentTimeFallsBackToSystemClock() {
        // Ensure artificial time is not set.
        policy.setCurrentTime(-1);
        long before = System.currentTimeMillis();
        long now = policy.getCurrentTime();
        long after = System.currentTimeMillis();

        assertThat("Current time should be between before and after timestamps",
                now, allOf(greaterThanOrEqualTo(before), lessThanOrEqualTo(after)));
    }

    @Test
    public void testStartInitialisesRollingCalendarAndNextCheck() {
        // Force a known current time so the test is deterministic.
        long fixedNow = 1_600_000_000_000L; // 2020‑09‑13T12:26:40Z
        policy.setCurrentTime(fixedNow);

        // Invoke start()
        policy.start();

        // The rolling calendar must have been created with the supplied pattern.
        RollingCalendar rc = policy.rc;
        assertNotNull("RollingCalendar should be initialised", rc);
        assertEquals("RollingCalendar must use the same date pattern as the token converter",
                "yyyy-MM-dd", rc.getDatePattern());

        // The date in the current period should match the forced time.
        assertEquals("dateInCurrentPeriod must reflect the forced current time",
                Instant.ofEpochMilli(fixedNow), policy.dateInCurrentPeriod);

        // The next check must be the next triggering instant according to the calendar.
        long expectedNext = rc.getNextTriggeringDate(Instant.ofEpochMilli(fixedNow)).toEpochMilli();
        assertEquals("atomicNextCheck must contain the next trigger instant",
                expectedNext, policy.atomicNextCheck.get());
    }

    @Test(expected = IllegalStateException.class)
    public void testStartThrowsWhenNoDateToken() {
        // Simulate a missing primary date token.
        Mockito.when(mockFileNamePattern.getPrimaryDateTokenConverter()).thenReturn(null);

        // start() should now throw IllegalStateException.
        policy.start();
    }

    @Test
    public void testComputeNextCheckMatchesCalendar() {
        long timestamp = 1_600_000_000_000L;
        // Initialise a RollingCalendar directly (same logic as start()).
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        policy.rc = rc;

        long nextCheck = policy.computeNextCheck(timestamp);
        long expected = rc.getNextTriggeringDate(Instant.ofEpochMilli(timestamp)).toEpochMilli();

        assertEquals("computeNextCheck must delegate to RollingCalendar", expected, nextCheck);
    }

    @Test
    public void testGetElapsedPeriodsFileNameInitiallyNull() {
        assertNull("elapsedPeriodsFileName should be null before any rollover", policy.getElapsedPeriodsFileName());
    }

    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix() {
        // Choose a deterministic instant.
        Instant testInstant = Instant.parse("2020-01-01T00:00:00Z");
        policy.dateInCurrentPeriod = testInstant;

        String result = policy.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        assertEquals("Should delegate to fileNamePatternWithoutCompSuffix", 
                "log-" + testInstant.toString() + ".log", result);
    }

    @Test
    public void testWithErrorsAndIsErrorFree() {
        assertTrue("Initially the policy should be error‑free", policy.isErrorFree());
        policy.withErrors();
        assertFalse("After withErrors() the policy must report errors", policy.isErrorFree());
    }

    @Test
    public void testStopResetsStartedFlag() throws Exception {
        // Manually set the flag to true (protected field is accessible from subclass).
        policy.started = true;
        assertTrue("Precondition: started flag must be true", policy.isStarted());

        policy.stop();
        assertFalse("After stop() the started flag must be false", policy.isStarted());
    }

    @Test
    public void testGetArchiveRemoverReturnsNullByDefault() {
        assertNull("archiveRemover is null until a concrete subclass sets it", policy.getArchiveRemover());
    }
}
