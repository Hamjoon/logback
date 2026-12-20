package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class TimeBasedFileNamingAndTriggeringPolicyBase_getCurrentTime_Test {

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid state leakage.
        policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        policy = null;
    }

    @Test
    @DisplayName("getCurrentTime() returns system time when artificial time is not set")
    void testGetCurrentTimeUsesSystemTime() {
        // GIVEN – a freshly created policy (artificialCurrentTime = -1)
        // WHEN
        long beforeCall = System.currentTimeMillis();
        long result = policy.getCurrentTime();
        long afterCall = System.currentTimeMillis();
        // THEN – the result must be between the two system timestamps captured
        // around the call. A small tolerance is allowed for the execution time.
        assertTrue(result >= beforeCall && result <= afterCall, () -> "Expected system time between " + beforeCall + " and " + afterCall + " but got " + result);
    }

    @Test
    @DisplayName("getCurrentTime() returns the artificial time when it has been set")
    void testGetCurrentTimeUsesArtificialTime() {
        // GIVEN
        // an arbitrary fixed timestamp
        long artificialTime = 1_640_000_000_000L;
        policy.setCurrentTime(artificialTime);
        // WHEN
        long result = policy.getCurrentTime();
        // THEN
        assertEquals(artificialTime, result, "When artificialCurrentTime is set, getCurrentTime() must return that exact value.");
    }

    @ParameterizedTest(name = "[{index}] initial artificialCurrentTime = {0}")
    @CsvSource({ "-1, Default value (no explicit set).", "-100, Explicit negative value.", "-1, Reset after a previous positive value (setCurrentTime(-1))." })
    @DisplayName("getCurrentTime() falls back to system time when artificialCurrentTime is negative")
    void testGetCurrentTimeFallsBackToSystemTime(long initialArtificialTime, String description) {
        // GIVEN – optionally set a negative artificial time.
        // For the “reset after a previous positive value” case we first set a positive value,
        // then reset to -1.
        if (description.contains("previous positive")) {
            // any positive value
            policy.setCurrentTime(123456L);
        }
        policy.setCurrentTime(initialArtificialTime);
        // WHEN – capture system time before and after the call to bound the expected range.
        long before = System.currentTimeMillis();
        long result = policy.getCurrentTime();
        long after = System.currentTimeMillis();
        // THEN – result must be within the captured window (allowing for execution latency).
        assertTrue(result >= before && result <= after, () -> "Failed: " + description + " Expected system time between " + before + " and " + after + " but got " + result);
    }

    @Test
    @DisplayName("getCurrentTime() returns the artificial time after being reset to -1")
    void testResetArtificialTimeToNegative() {
        // GIVEN – set a positive artificial time first
        long forced = 987654321L;
        policy.setCurrentTime(forced);
        assertEquals(forced, policy.getCurrentTime(), "Pre‑condition: forced time should be returned.");
        // WHEN – reset to -1 (the sentinel for “use system time”)
        policy.setCurrentTime(-1L);
        long before = System.currentTimeMillis();
        long result = policy.getCurrentTime();
        long after = System.currentTimeMillis();
        // THEN – result must be real system time, not the previously forced value
        assertNotEquals(forced, result, "After resetting to -1, getCurrentTime() must not return the old forced value.");
        assertTrue(result >= before && result <= after, "Result should be within the system time window after reset.");
    }
}
