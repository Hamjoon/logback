package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TimeBasedFileNamingAndTriggeringPolicyBase_getCurrentTime_Test {

    private Context context;

    private RollingFileAppender<Object> rfa;

    private TimeBasedRollingPolicy<Object> tbrp;

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> fnatp;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh context and the required rolling components.
        context = new ContextBase();
        rfa = new RollingFileAppender<>();
        rfa.setContext(context);
        tbrp = new TimeBasedRollingPolicy<>();
        tbrp.setContext(context);
        fnatp = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        fnatp.setContext(context);
        // Wire the objects together exactly as the production code expects.
        rfa.setRollingPolicy(tbrp);
        tbrp.setParent(rfa);
        tbrp.setTimeBasedFileNamingAndTriggeringPolicy(fnatp);
        fnatp.setTimeBasedRollingPolicy(tbrp);
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the policy to release any resources (not strictly required for these tests).
        if (fnatp.isStarted()) {
            fnatp.stop();
        }
        if (tbrp.isStarted()) {
            tbrp.stop();
        }
    }

    @Test
    void getCurrentTimeReturnsArtificialTimeWhenSet() {
        // GIVEN an artificial current time is supplied
        // some fixed epoch millis
        long forcedTime = 1_600_000_000_000L;
        fnatp.setCurrentTime(forcedTime);
        // WHEN getCurrentTime() is invoked
        long actual = fnatp.getCurrentTime();
        // THEN the forced value is returned, regardless of the real system clock
        assertEquals(forcedTime, actual, "getCurrentTime() should return the artificial time when it is set");
    }

    @Test
    void getCurrentTimeFallsBackToSystemTimeWhenNoArtificialTime() {
        // GIVEN no artificial time has been set (default is -1)
        // Ensure we are in the default state
        fnatp.setCurrentTime(-1L);
        // Capture system time before and after the call
        long before = System.currentTimeMillis();
        long actual = fnatp.getCurrentTime();
        long after = System.currentTimeMillis();
        // THEN the returned value must be between the two captured system times
        assertTrue(actual >= before && actual <= after, "When no artificial time is set, getCurrentTime() should return System.currentTimeMillis()");
    }

    @Test
    void getCurrentTimeReflectsChangeAfterResettingArtificialTime() {
        // GIVEN an artificial time is set first
        long forcedTime = 1_600_000_000_000L;
        fnatp.setCurrentTime(forcedTime);
        assertEquals(forcedTime, fnatp.getCurrentTime(), "Artificial time should be returned initially");
        // WHEN the artificial time is cleared (set to a negative value)
        fnatp.setCurrentTime(-1L);
        // THEN the method should now return a value based on the real system clock
        long before = System.currentTimeMillis();
        long actual = fnatp.getCurrentTime();
        long after = System.currentTimeMillis();
        assertTrue(actual >= before && actual <= after, "After clearing artificial time, getCurrentTime() should fall back to System.currentTimeMillis()");
    }

    @ParameterizedTest(name = "Artificial time = {0} should be returned unchanged")
    @CsvSource({ // zero is a valid non‑negative artificial time
    "0", // Long.MAX_VALUE – upper boundary
    "9223372036854775807" })
    void getCurrentTimeReturnsNonNegativeArtificialTime(long artificialTime) {
        // GIVEN a non‑negative artificial time
        fnatp.setCurrentTime(artificialTime);
        // WHEN getCurrentTime() is called
        long actual = fnatp.getCurrentTime();
        // THEN the exact artificial value is returned
        assertEquals(artificialTime, actual, "Artificial time " + artificialTime + " should be returned unchanged");
    }

    @ParameterizedTest(name = "Negative artificial time {0} should be ignored")
    @CsvSource({ "-100", // Long.MIN_VALUE – extreme negative value
    "-9223372036854775808" })
    void getCurrentTimeIgnoresNegativeArtificialTime(long negativeArtificialTime) {
        // GIVEN a negative artificial time (should be treated as “not set”)
        fnatp.setCurrentTime(negativeArtificialTime);
        // Capture system time before and after the call
        long before = System.currentTimeMillis();
        long actual = fnatp.getCurrentTime();
        long after = System.currentTimeMillis();
        // THEN the method falls back to the real system clock
        assertTrue(actual >= before && actual <= after, "Negative artificial time must be ignored; result should be within system time range");
    }

    @Test
    void multipleSequentialCallsWhileArtificialTimeIsForced() {
        // GIVEN an artificial time is forced
        long forced = 1_650_000_000_000L;
        fnatp.setCurrentTime(forced);
        // WHEN getCurrentTime() is called several times
        for (int i = 0; i < 4; i++) {
            long actual = fnatp.getCurrentTime();
            // THEN each call must return the same forced value
            assertEquals(forced, actual, "Call #" + (i + 1) + " should still return the forced artificial time");
        }
    }

    @Test
    void changingArtificialTimeToAnotherPositiveValue() {
        // GIVEN an initial artificial time
        // 2021‑01‑01 00:00:00 UTC
        long initial = 1_609_459_200_000L;
        fnatp.setCurrentTime(initial);
        assertEquals(initial, fnatp.getCurrentTime(), "Initial artificial time must be returned");
        // WHEN the artificial time is changed to a different positive value
        // 2021‑02‑01 00:00:00 UTC
        long newTime = 1_612_137_600_000L;
        fnatp.setCurrentTime(newTime);
        // THEN the new value is now returned
        assertEquals(newTime, fnatp.getCurrentTime(), "After changing, getCurrentTime() must return the newly forced value");
    }

    @Test
    void systemTimeFallbackMonotonicityWhenArtificialTimeIsNotSet() {
        // GIVEN artificial time stays at default (-1)
        fnatp.setCurrentTime(-1L);
        // WHEN getCurrentTime() is invoked three times in quick succession
        long t1 = fnatp.getCurrentTime();
        long t2 = fnatp.getCurrentTime();
        long t3 = fnatp.getCurrentTime();
        // THEN each returned value must be >= the previous one (system clock must not move backwards)
        assertTrue(t2 >= t1, "Second call should not be earlier than the first call");
        assertTrue(t3 >= t2, "Third call should not be earlier than the second call");
    }
}
