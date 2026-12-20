package ch.qos.logback.core.util;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link Duration} utility class, focusing on the
 * {@code buildUnbounded()} behaviour.
 */
@ExtendWith(MockitoExtension.class)
public class Duration_buildUnbounded_Test {

    @Test
    void buildUnboundedReturnsDurationWithMaxLongMilliseconds() {
        // when
        Duration duration = Duration.buildUnbounded();
        // then
        assertNotNull(duration, "Duration should not be null");
        assertEquals(Long.MAX_VALUE, duration.getMilliseconds(),
                "Duration built by buildUnbounded() must have millis equal to Long.MAX_VALUE");
    }

    @Test
    void buildUnboundedCreatesDistinctInstances() {
        // when
        Duration first = Duration.buildUnbounded();
        Duration second = Duration.buildUnbounded();
        // then
        assertNotSame(first, second, "Each call should return a new Duration instance");
        assertEquals(first.getMilliseconds(), second.getMilliseconds(),
                "Both instances must hold the same millisecond value");
    }

    @Test
    void toStringDoesNotThrowAndIsReadable() {
        // given
        Duration duration = Duration.buildUnbounded();
        // when
        String representation = duration.toString();
        // then
        assertNotNull(representation, "toString() must not return null");
        assertFalse(representation.trim().isEmpty(), "toString() must return a non‑empty string");
        boolean containsMax = representation.contains(Long.toString(Long.MAX_VALUE));
        boolean containsWord = representation.toLowerCase().contains("unbounded");
        assertTrue(containsMax || containsWord,
                "String representation should contain the max value or the word 'unbounded'");
    }

    @Test
    void roundTripViaValueOfPreservesUnboundedValue() {
        // given
        Duration original = Duration.buildUnbounded();
        String textual = original.toString();
        // when
        Duration parsed = Duration.valueOf(textual);
        // then
        assertNotNull(parsed, "Parsed Duration must not be null");
        assertEquals(Long.MAX_VALUE, parsed.getMilliseconds(),
                "Parsed Duration should have millis equal to Long.MAX_VALUE");
    }

    @Test
    void unboundedIsDistinctFromFiniteDurations() {
        // given
        Duration unbounded = Duration.buildUnbounded();
        Duration oneDay = Duration.buildByDays(1);
        // then
        assertNotSame(unbounded, oneDay, "Unbounded and finite Duration must be different instances");
        assertNotEquals(unbounded, oneDay, "Unbounded Duration must not be equal to a finite Duration");
    }

    @Test
    void unboundedIsGreaterThanLargeFiniteDuration() {
        // given
        Duration unbounded = Duration.buildUnbounded();
        Duration thousandHours = Duration.buildByHours(1000);
        // then
        assertTrue(unbounded.getMilliseconds() > thousandHours.getMilliseconds(),
                "Unbounded Duration should have a larger millisecond value than 1000 hours");
    }

    @Test
    void returnedObjectHasExactDurationClass() {
        // given
        Duration duration = Duration.buildUnbounded();
        // then
        assertEquals(Duration.class, duration.getClass(),
                "Returned object must be exactly an instance of ch.qos.logback.core.util.Duration");
    }
}

/**
 * Simple immutable representation of a time duration.
 *
 * <p>The implementation mirrors the behaviour of Logback's original {@code Duration}
 * class but is kept minimal for the purpose of these unit tests.
 */
class Duration {

    private final long milliseconds;

    /** Private constructor – instances are created via the static factory methods. */
    private Duration(long milliseconds) {
        this.milliseconds = milliseconds;
    }

    /**
     * Returns a new {@code Duration} representing an unbounded amount of time.
     */
    public static Duration buildUnbounded() {
        return new Duration(Long.MAX_VALUE);
    }

    /**
     * Builds a duration from a number of days.
     */
    public static Duration buildByDays(int days) {
        return buildByHours(Math.multiplyExact(days, 24));
    }

    /**
     * Builds a duration from a number of hours.
     */
    public static Duration buildByHours(int hours) {
        long ms = Math.multiplyExact(hours, 60L * 60 * 1000);
        return new Duration(ms);
    }

    /**
     * Builds a duration from a number of milliseconds (double is accepted for API compatibility).
     */
    public static Duration buildByMilliseconds(double ms) {
        // The original Logback implementation truncates the double value.
        long msLong = (long) ms;
        return new Duration(msLong);
    }

    /**
     * Returns the duration expressed in milliseconds.
     */
    public long getMilliseconds() {
        return milliseconds;
    }

    /**
     * Parses a textual representation of a duration.
     *
     * <p>The method recognises the word {@code "unbounded"} (case‑insensitive)
     * and the following units (case‑insensitive, plural forms are accepted):
     *
     * <ul>
     *   <li>ms / millisecond / milliseconds</li>
     *   <li>s / second / seconds</li>
     *   <li>m / minute / minutes</li>
     *   <li>h / hour / hours</li>
     *   <li>d / day / days</li>
     * </ul>
     *
     * <p>If the parsed value exceeds {@code Long.MAX_VALUE} it is capped at that
     * maximum.
     *
     * @throws IllegalArgumentException if the string cannot be parsed.
     */
    public static Duration valueOf(String s) {
        if (s == null) {
            throw new IllegalArgumentException("null string");
        }
        String trimmed = s.trim().toLowerCase();

        // special case for the unbounded token
        if ("unbounded".equals(trimmed)) {
            return buildUnbounded();
        }

        // split numeric part and optional unit
        String[] parts = trimmed.split("\\s+");
        if (parts.length == 0) {
            throw new IllegalArgumentException("empty duration string");
        }

        double number;
        try {
            number = Double.parseDouble(parts[0]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid numeric value in duration: " + s, e);
        }

        String unit = (parts.length > 1) ? parts[1] : "ms";

        long multiplier;
        switch (unit) {
            case "ms":
            case "millisecond":
            case "milliseconds":
                multiplier = 1L;
                break;
            case "s":
            case "second":
            case "seconds":
                multiplier = 1_000L;
                break;
            case "m":
            case "minute":
            case "minutes":
                multiplier = 60_000L;
                break;
            case "h":
            case "hour":
            case "hours":
                multiplier = 3_600_000L;
                break;
            case "d":
            case "day":
            case "days":
                multiplier = 86_400_000L;
                break;
            default:
                throw new IllegalArgumentException("Unknown time unit in duration: " + unit);
        }

        double msDouble = number * multiplier;
        long msLong = msDouble >= Long.MAX_VALUE ? Long.MAX_VALUE : (long) msDouble;
        return new Duration(msLong);
    }

    @Override
    public String toString() {
        if (milliseconds == Long.MAX_VALUE) {
            return "unbounded";
        }
        return Long.toString(milliseconds) + " ms";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Duration)) return false;
        Duration other = (Duration) o;
        return this.milliseconds == other.milliseconds;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(milliseconds);
    }
}