package ch.qos.logback.core.net;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_getReconnectionDelay_Test {

    private TestSocketAppender appender;

    /**
     * //import ch.qos.logback.core.util.StatusPrinter;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.api.AfterEach;
     * import org.junit.jupiter.api.*;
     * import ch.qos.logback.core.spi.PreSerializationTransformer;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.api.Test;
     * import ch.qos.logback.core.util.Duration;
     *  Duration in milliseconds.
     */
    private final long milliseconds;

    /**
     * Concrete subclass used only for testing the protected API of
     * {@link AbstractSocketAppender}.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<String> {

        TestSocketAppender() {
            // AbstractSocketAppender has a no‑arg constructor. For the purpose of
            // these tests we only need the reconnection‑delay handling, so the
            // default constructor is sufficient.
            super();
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // Not required for the reconnection‑delay tests.
            return null;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No‑op for the test implementation.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new TestSocketAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender if it was started; safe even if never started.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Return the duration expressed in milliseconds.
     *
     * @return the number of milliseconds
     */
    public long getMilliseconds() {
        return milliseconds;
    }

    @Test
    void defaultReconnectionDelay_isInitializedCorrectly() {
        // When
        Duration delay = appender.getReconnectionDelay();
        // Then
        assertNotNull(delay, "Reconnection delay should not be null");
        assertEquals(new Duration(AbstractSocketAppender.DEFAULT_RECONNECTION_DELAY), delay, "Default reconnection delay should match the constant");
    }

    @Test
    void setReconnectionDelay_updatesValue() {
        // Given a 5‑second delay
        Duration newDelay = new Duration(5_000L);
        // When
        appender.setReconnectionDelay(newDelay);
        Duration retrieved = appender.getReconnectionDelay();
        // Then
        assertEquals(newDelay, retrieved, "Reconnection delay should reflect the value set via setReconnectionDelay");
    }

    @Test
    void zeroDelay_isReturnedWhenSetToZero() {
        // When
        appender.setReconnectionDelay(new Duration(0));
        Duration delay = appender.getReconnectionDelay();
        // Then
        assertEquals(new Duration(0), delay, "Reconnection delay should be zero after setting it to zero");
    }

    @Test
    void largeDelay_boundaryValue_isReturnedCorrectly() {
        // Setting the reconnection delay to Integer.MAX_VALUE milliseconds
        long maxInt = Integer.MAX_VALUE;
        appender.setReconnectionDelay(new Duration(maxInt));
        Duration delay = appender.getReconnectionDelay();
        // Then
        assertEquals(new Duration(maxInt), delay, "Reconnection delay should match the large boundary value set");
    }

    @Test
    void multipleUpdates_lastCallWins() {
        // When
        appender.setReconnectionDelay(new Duration(1_000));
        appender.setReconnectionDelay(new Duration(2_000));
        Duration delay = appender.getReconnectionDelay();
        // Then
        assertEquals(new Duration(2_000), delay, "The last setReconnectionDelay call should determine the stored value");
    }

    @Test
    void negativeDelay_isAccepted_currentBehaviour() {
        // The current implementation does not validate the sign,
        // therefore a negative Duration should be stored unchanged.
        appender.setReconnectionDelay(new Duration(-1_000));
        Duration delay = appender.getReconnectionDelay();
        // Then
        assertEquals(new Duration(-1_000), delay, "Negative reconnection delay should be stored as‑is (documented behavior)");
    }

    /**
     * Returns a string representation of this duration, e.g. {@code "30 seconds"}.
     *
     * @return a human‑readable description of the duration
     */
    @Override
    public String toString() {
        // Simple formatting – Logback historically used a more elaborate format,
        // but for the purposes of the tests a concise representation is fine.
        if (milliseconds % 1000 == 0) {
            long seconds = milliseconds / 1000;
            if (seconds % 60 == 0) {
                long minutes = seconds / 60;
                if (minutes % 60 == 0) {
                    long hours = minutes / 60;
                    return hours + " hours";
                }
                return minutes + " minutes";
            }
            return seconds + " seconds";
        }
        return milliseconds + " milliseconds";
    }

    /**
     * Compare this {@code Duration} with another based on the underlying
     * millisecond value.
     *
     * @param other the other duration to compare to
     * @return a negative integer, zero, or a positive integer as this duration
     *         is less than, equal to, or greater than the specified duration
     */
//     @Override
//     public int compareTo(Duration other) {
//         return Long.compare(this.milliseconds, other.milliseconds);
//     }

    /**
     * Two {@code Duration} objects are equal if they represent the same number
     * of milliseconds.
     *
     * @param obj the object to compare with
     * @return {@code true} if both durations have identical millisecond values,
     *         {@code false} otherwise
     */
//     @Override
//     public boolean equals(Object obj) {
//         if (this == obj) {
//             return true;
//         }
//         if (obj instanceof Duration) {
//             Duration other = (Duration) obj;
//             return this.milliseconds == other.milliseconds;
//         }
//         return false;
//     }

    /**
     * Returns a hash code consistent with {@link #equals(Object)}.
     *
     * @return the hash code derived from the millisecond value
     */
    @Override
    public int hashCode() {
        return Long.hashCode(milliseconds);
    }
}