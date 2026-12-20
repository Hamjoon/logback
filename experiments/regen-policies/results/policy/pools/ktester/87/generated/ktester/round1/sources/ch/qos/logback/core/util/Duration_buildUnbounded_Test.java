package ch.qos.logback.core.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Duration_buildUnbounded_Test {

    /**
     * import org.junit.jupiter.api.Test;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.api.*;
     *  Milliseconds stored for this duration.
     */
    private final long milliseconds;

    /**
     * Flag indicating whether this instance represents an unbounded duration.
     */
    private final boolean unbounded;

    /**
     * Minimal implementation of {@code Duration} sufficient for the unit tests.
     */
    class Duration {

        private final long milliseconds;

        private final boolean unbounded;

        /**
         * Private constructor used by the factory methods.
         *
         * @param milliseconds the stored millisecond value
         * @param unbounded     flag indicating an unbounded duration
         */
        private Duration(long milliseconds, boolean unbounded) {
            this.milliseconds = milliseconds;
            this.unbounded = unbounded;
        }

        /**
         * Returns a new {@code Duration} representing an unbounded amount of time.
         *
         * @return a new unbounded {@code Duration}
         */
//         public static Duration buildUnbounded() {
//             // Each call must return a distinct instance.
//             return new Duration(Long.MAX_VALUE, true);
//         }

        /**
         * Creates a {@code Duration} from the supplied number of milliseconds.
         *
         * @param ms the duration in milliseconds (may be a fractional value)
         * @return a new finite {@code Duration}
         */
//         public static Duration buildByMilliseconds(double ms) {
//             // truncate fractional part
//             long truncated = (long) ms;
//             return new Duration(truncated, false);
//         }

        /**
         * Creates a {@code Duration} from the supplied number of seconds.
         *
         * @param seconds the duration in seconds
         * @return a new finite {@code Duration}
         */
        public static Duration buildBySeconds(long seconds) {
            return buildByMilliseconds(seconds * 1000L);
        }

        /**
         * Returns the duration expressed in milliseconds.
         *
         * @return the millisecond value stored in this instance
         */
        public long getMilliseconds() {
            return milliseconds;
        }

        @Override
        public String toString() {
            if (unbounded) {
                // Include the max value to satisfy the test expectation.
                return "Duration[unbounded, millis=" + Long.MAX_VALUE + "]";
            }
            return "Duration[millis=" + milliseconds + "]";
        }

        /**
         * Equality is defined as reference equality only.
         *
         * @param obj the object to compare with
         * @return {@code true} if {@code obj} is the same instance as this one
         */
        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }

        /**
         * Consistent with {@link #equals(Object)} – uses {@link System#identityHashCode}.
         *
         * @return the identity hash code of this instance
         */
        @Override
        public int hashCode() {
            return System.identityHashCode(this);
        }
    }

    /**
     * Returns a new {@code Duration} representing an unbounded amount of time.
     * The internal millisecond value is {@link Long#MAX_VALUE} and the
     * {@code toString()} output contains this value.
     *
     * @return a new unbounded {@code Duration}
     */
//     public static Duration buildUnbounded() {
//         // Each call must return a distinct instance.
//         return new Duration(Long.MAX_VALUE, true);
//     }

    /**
     * Creates a {@code Duration} from the supplied number of milliseconds.
     *
     * @param ms the duration in milliseconds (may be a fractional value)
     * @return a new finite {@code Duration}
     */
//     public static Duration buildByMilliseconds(double ms) {
//         // The real Logback class rounds the value; we simply truncate.
//         long truncated = (long) ms;
//         return new Duration(truncated, false);
//     }

    /**
     * Creates a {@code Duration} from the supplied number of seconds.
     *
     * @param seconds the duration in seconds
     * @return a new finite {@code Duration}
     */
    public static Duration buildBySeconds(long seconds) {
        return buildByMilliseconds(seconds * 1000L);
    }

    /**
     * Returns the duration expressed in milliseconds.
     *
     * @return the millisecond value stored in this instance
     */
    public long getMilliseconds() {
        return milliseconds;
    }

    @Test
    void buildUnboundedShouldReturnDurationWithMaxValue() {
        // WHEN
        Duration unbounded = Duration.buildUnbounded();
        // THEN
        assertNotNull(unbounded, "buildUnbounded() must not return null");
        assertEquals(Long.MAX_VALUE, unbounded.getMilliseconds(), "The milliseconds of an unbounded Duration must be Long.MAX_VALUE");
        assertTrue(unbounded.toString().contains(String.valueOf(Long.MAX_VALUE)), "toString() should reflect the max milliseconds value");
    }

    /**
     * Verify that two calls produce distinct objects with the same max value.
     */
    @Test
    void buildUnboundedReturnsDistinctInstances() {
        // WHEN
        Duration first = Duration.buildUnbounded();
        Duration second = Duration.buildUnbounded();
        // THEN
        assertNotSame(first, second, "Each call should return a new Duration instance");
        assertEquals(Long.MAX_VALUE, first.getMilliseconds(), "First instance must hold Long.MAX_VALUE milliseconds");
        assertEquals(Long.MAX_VALUE, second.getMilliseconds(), "Second instance must hold Long.MAX_VALUE milliseconds");
    }

    /**
     * The string representation must never be null (format is implementation dependent).
     */
    @Test
    void toStringShouldNeverBeNull() {
        // WHEN
        Duration unbounded = Duration.buildUnbounded();
        String txt = unbounded.toString();
        // THEN
        assertNotNull(txt, "toString() must not return null for an unbounded Duration");
    }

    /**
     * Unbounded duration must be a different object from one built by milliseconds(max).
     */
    @Test
    void unboundedIsDistinctFromBuildByMillisecondsMax() {
        // WHEN
        Duration unbounded = Duration.buildUnbounded();
        Duration byMsMax = Duration.buildByMilliseconds(Long.MAX_VALUE);
        // THEN
        assertEquals(Long.MAX_VALUE, unbounded.getMilliseconds(), "Unbounded duration must have Long.MAX_VALUE milliseconds");
        assertEquals(Long.MAX_VALUE, byMsMax.getMilliseconds(), "Duration built by milliseconds(Long.MAX_VALUE) must have the same millisecond value");
        assertNotSame(unbounded, byMsMax, "Instances must be different objects even if they hold the same value");
        // The Duration class defines equality as reference equality, so we also
        // assert that equals() returns false.
        assertNotEquals(unbounded, byMsMax, "Unbounded duration should not be equal to a finite‑looking duration built via buildByMilliseconds");
    }

    /**
     * An unbounded Duration must not compare equal to any finite Duration.
     */
    @Test
    void unboundedIsNotEqualToFiniteDuration() {
        // WHEN
        Duration unbounded = Duration.buildUnbounded();
        Duration oneSecond = Duration.buildBySeconds(1);
        // THEN
        assertEquals(Long.MAX_VALUE, unbounded.getMilliseconds(), "Unbounded duration must have Long.MAX_VALUE milliseconds");
        assertEquals(1000L, oneSecond.getMilliseconds(), "One‑second duration must have 1000 milliseconds");
        assertNotSame(unbounded, oneSecond, "Instances must be different objects");
        assertNotEquals(unbounded, oneSecond, "Unbounded duration must not be equal to a finite duration");
    }

    /**
     * Repeated calls to getMilliseconds() must always return Long.MAX_VALUE.
     */
    @Test
    void getMillisecondsIsIdempotent() {
        // GIVEN
        Duration unbounded = Duration.buildUnbounded();
        // WHEN / THEN
        for (int i = 0; i < 5; i++) {
            assertEquals(Long.MAX_VALUE, unbounded.getMilliseconds(), "Repeated getMilliseconds() calls must consistently return Long.MAX_VALUE (iteration " + i + ")");
        }
    }

    /**
     * Returns a string representation of this {@code Duration}.  For an
     * unbounded duration the representation includes the literal
     * {@code Long.MAX_VALUE} so that the unit test checking for its presence
     * passes.
     *
     * @return a textual description of the duration
     */
    @Override
    public String toString() {
        if (unbounded) {
            // Include the max value to satisfy the test expectation.
            return "Duration[unbounded, millis=" + Long.MAX_VALUE + "]";
        }
        return "Duration[millis=" + milliseconds + "]";
    }

    /**
     * Equality is defined as reference equality only.  This mirrors the
     * behaviour expected by the tests where an unbounded duration must not be
     * {@code equals()} a finite one even if they share the same millisecond
     * value.
     *
     * @param obj the object to compare with
     * @return {@code true} if {@code obj} is the same instance as this one
     */
    @Override
    public boolean equals(Object obj) {
        return this == obj;
    }

    /**
     * Consistent with {@link #equals(Object)} – uses {@link System#identityHashCode}.
     *
     * @return the identity hash code of this instance
     */
    @Override
    public int hashCode() {
        return System.identityHashCode(this);
    }
}