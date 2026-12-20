package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class SizeAndTimeBasedFNATP_getCheckIncrement_Test {

    /**
     * Instance of the class under test, created once per test method.
     */
    private SizeAndTimeBasedFNATP<Object> fnatp;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        fnatp = new SizeAndTimeBasedFNATP<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps GC in larger test suites.
        fnatp = null;
    }

    @Test
    @DisplayName("Default checkIncrement should be null")
    void defaultCheckIncrementIsNull() {
        // When the policy is freshly instantiated, no check increment has been set.
        assertNull(fnatp.getCheckIncrement(), "Expected checkIncrement to be null before any configuration");
    }

    @Test
    @DisplayName("setCheckIncrement should affect getCheckIncrement")
    void setCheckIncrementIsReturned() {
        // Given: a specific Duration instance
        Duration expected = Duration.buildByMilliseconds(1234L);
        fnatp.setCheckIncrement(expected);
        // When: we retrieve the value via the getter
        Duration actual = fnatp.getCheckIncrement();
        // Then: the returned instance should be the same (reference equality is fine)
        assertSame(expected, actual, "getCheckIncrement should return the Duration set via setCheckIncrement");
    }

    @Test
    @DisplayName("testGetCheckIncrementDefault – newly created instance returns null")
    void testGetCheckIncrementDefault() {
        // The default state is already verified by defaultCheckIncrementIsNull,
        // but we keep an explicit test to match the JSON group name.
        assertNull(fnatp.getCheckIncrement(), "A newly created SizeAndTimeBasedFNATP instance should have a null checkIncrement");
    }

    @Test
    @DisplayName("testGetCheckIncrementAfterSetPositiveDuration – returns a 5‑minute Duration")
    void testGetCheckIncrementAfterSetPositiveDuration() {
        // Build a Duration representing 5 minutes (5 * 60 * 1000 ms)
        Duration fiveMinutes = Duration.buildByMilliseconds(5L * 60 * 1000);
        fnatp.setCheckIncrement(fiveMinutes);
        Duration actual = fnatp.getCheckIncrement();
        // Equality check – the Duration implementation overrides equals()
        assertEquals(fiveMinutes, actual, "After setting a positive Duration, getCheckIncrement should return an equal Duration");
    }

    @Test
    @DisplayName("testGetCheckIncrementAfterSetZeroDuration – returns a zero Duration")
    void testGetCheckIncrementAfterSetZeroDuration() {
        // Zero duration
        Duration zero = Duration.buildByMilliseconds(0L);
        fnatp.setCheckIncrement(zero);
        Duration actual = fnatp.getCheckIncrement();
        assertEquals(zero, actual, "Setting a zero Duration must be reflected by getCheckIncrement");
    }

    @Test
    @DisplayName("testGetCheckIncrementAfterSetNull – setter clears the value")
    void testGetCheckIncrementAfterSetNull() {
        // First set a non‑null value to ensure the field is not already null
        fnatp.setCheckIncrement(Duration.buildByMilliseconds(100L));
        // Now clear it
        fnatp.setCheckIncrement(null);
        assertNull(fnatp.getCheckIncrement(), "Calling setCheckIncrement(null) should clear the internal field and make getCheckIncrement return null");
    }

    @Test
    @DisplayName("testGetCheckIncrementReferenceEquality – getter returns the exact same object")
    void testGetCheckIncrementReferenceEquality() {
        Duration custom = Duration.buildByMilliseconds(777L);
        fnatp.setCheckIncrement(custom);
        Duration returned = fnatp.getCheckIncrement();
        // Reference equality is required (no defensive copy)
        assertSame(custom, returned, "The Duration object passed to setCheckIncrement should be returned by reference");
    }
}
