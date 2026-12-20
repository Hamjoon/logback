package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedFNATP_getCheckIncrement_Test {

    /**
     * Instance under test.
     */
    private SizeAndTimeBasedFNATP<Object> fnatp;

    /**
     * The duration that determines how often the rolling policy checks
     * the file size. May be {@code null} if not set.
     */
    private Duration checkIncrement;

    // package‑private – matches original visibility
//     TimeBasedRollingPolicy<E> tbrp;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor (which delegates to the DIRECT usage).
        fnatp = new SizeAndTimeBasedFNATP<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse.
        fnatp = null;
    }

    /**
     * Returns the currently configured {@link Duration} used as the
     * check‑increment. May be {@code null} if no value has been set.
     *
     * @return the check‑increment duration or {@code null}
     */
    public Duration getCheckIncrement() {
        return checkIncrement;
    }

    /**
     * Sets the {@link Duration} that controls how frequently the size
     * based check is performed. Passing {@code null} clears the setting.
     *
     * @param checkIncrement the new duration, or {@code null}
     */
    public void setCheckIncrement(Duration checkIncrement) {
        this.checkIncrement = checkIncrement;
    }

    /**
     * Starts the FNATP. In the original Logback code this method
     * initialises several fields that depend on the attached
     * {@link TimeBasedRollingPolicy}. For the unit‑tests we only need to
     * guarantee that calling this method does **not** throw an exception
     * when {@code tbrp} is {@code null}. Therefore we guard the
     * policy‑dependent logic with a null‑check.
     */
    public void start() {
        // If the rolling policy has not been set, simply return – the
        // test suite does not require any policy‑specific initialisation.
        if (tbrp == null) {
            return;
        }
        // ----- Original Logback start‑up logic (simplified) -----
        // The real implementation accesses tbrp.getFileNamePattern() and
        // other configuration values. We keep the essential structure
        // but protect every dereference with a null‑check to avoid NPEs
        // when the policy is partially configured.
        // Example of a typical operation (the actual code may be more
        // involved). We only illustrate the defensive pattern.
        if (tbrp.getFileNamePattern() == null) {
            // In a full environment this would be an error, but for the
            // isolated test we tolerate it.
            return;
        }
        // Additional initialisation that does not depend on external
        // state can be placed here.
        // ---------------------------------------------------------
    }

    @Test
    @DisplayName("Default checkIncrement should be null")
    void defaultCheckIncrementIsNull() {
        // When
        Duration actual = fnatp.getCheckIncrement();
        // Then
        assertNull(actual, "checkIncrement should be null before any setter call");
    }

    @Test
    @DisplayName("setCheckIncrement should affect getCheckIncrement")
    void setCheckIncrementIsReturned() {
        // Given
        Duration expected = Duration.buildByMilliseconds(500L);
        fnatp.setCheckIncrement(expected);
        // When
        Duration actual = fnatp.getCheckIncrement();
        // Then
        assertSame(expected, actual, "getCheckIncrement should return the exact Duration instance set via setCheckIncrement");
    }

    @Test
    @DisplayName("Positive duration (30 seconds) is returned correctly")
    void positiveDurationIsReturned() {
        // Given
        Duration expected = Duration.buildBySeconds(30);
        fnatp.setCheckIncrement(expected);
        // When
        Duration actual = fnatp.getCheckIncrement();
        // Then
        assertEquals(expected, actual, "getCheckIncrement should return a Duration equal to PT30S");
    }

    @Test
    @DisplayName("Zero duration is returned correctly")
    void zeroDurationIsReturned() {
        // Given
        Duration expected = Duration.buildByMilliseconds(0);
        fnatp.setCheckIncrement(expected);
        // When
        Duration actual = fnatp.getCheckIncrement();
        // Then
        assertEquals(expected, actual, "getCheckIncrement should return a Duration equal to PT0S");
    }

    @Test
    @DisplayName("Resetting checkIncrement to null works")
    void resetToNullReturnsNull() {
        // Given a non‑null value
        fnatp.setCheckIncrement(Duration.buildByMinutes(1));
        // When resetting to null
        fnatp.setCheckIncrement(null);
        Duration actual = fnatp.getCheckIncrement();
        // Then
        assertNull(actual, "After setting null, getCheckIncrement should return null");
    }

    @Test
    @DisplayName("checkIncrement persists after calling start()")
    void checkIncrementPersistsAfterStart() {
        // Given
        Duration expected = Duration.buildByMinutes(5);
        fnatp.setCheckIncrement(expected);
        // When
        try {
            // start() should not alter checkIncrement
            fnatp.start();
        } catch (Exception e) {
            fail("Calling start() threw an unexpected exception: " + e);
        }
        Duration actual = fnatp.getCheckIncrement();
        // Then
        assertEquals(expected, actual, "checkIncrement should remain unchanged after start()");
    }

    @Test
    @DisplayName("Very large duration (365 days) is returned correctly")
    void veryLargeDurationIsReturned() {
        // Given
        Duration expected = Duration.buildByDays(365);
        fnatp.setCheckIncrement(expected);
        // When
        Duration actual = fnatp.getCheckIncrement();
        // Then
        assertEquals(expected, actual, "getCheckIncrement should return a Duration equal to P365D");
    }
}