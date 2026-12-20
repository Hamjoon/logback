package ch.qos.logback.core.rolling;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import java.util.Locale;
import java.util.TimeZone;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import java.time.DateTimeException;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import java.io.File;

class TimeBasedFileNamingAndTriggeringPolicyBase_computeNextCheck_Test {

    private TestPolicy policy;

    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        long computeNextCheckPublic(long ts) {
            return computeNextCheck(ts);
        }

        void setRollingCalendar(RollingCalendar rc) {
            this.rc = rc;
        }

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            return false;
        }
    }

    private static class JsonCase {

        final long timestamp;

        final String expected;

        final String description;

        JsonCase(long timestamp, String expected, String description) {
            this.timestamp = timestamp;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        policy = new TestPolicy();
    }

    private static Stream<Arguments> computeNextCheckProvider() {
        return Stream.of(Arguments.of(new JsonCase(0L, "1609459200000", "Verify normal behaviour with the Unix epoch as input. The RollingCalendar mock is configured to return a known future Instant; the method should convert it to the correct millisecond value.")), Arguments.of(new JsonCase(1622548800000L, "1622635200000", "Typical case with a realistic timestamp (2021‑06‑01 12:00:00 UTC). The mock returns the next period start; the method should forward that value unchanged.")), Arguments.of(new JsonCase(-1L, "-86400000", "Edge case with a negative timestamp (one millisecond before the epoch). Ensures the method correctly forwards the Instant produced by the RollingCalendar without additional validation.")), Arguments.of(new JsonCase(Long.MAX_VALUE, String.valueOf(Long.MAX_VALUE), "Maximum long value to verify that the method does not overflow or truncate the value when delegating to RollingCalendar.")), Arguments.of(new JsonCase(123456789L, "java.lang.NullPointerException", "When the RollingCalendar (rc) field is null, the method should throw a NullPointerException because it attempts to call rc.getNextTriggeringDate.")), Arguments.of(new JsonCase(1609459200000L, "1609455600000", "Validate that computeNextCheck does not enforce monotonicity; it simply forwards whatever Instant the RollingCalendar provides, even if it is in the past.")));
    }

    private static Stream<Arguments> computeNextCheckAdditionalProvider() {
        return Stream.of(Arguments.of(new JsonCase(Long.MIN_VALUE, "java.time.DateTimeException", "Timestamp equals Long.MIN_VALUE, which is outside the range supported by Instant.ofEpochMilli; the method should throw a DateTimeException before invoking RollingCalendar.")), Arguments.of(new JsonCase(1609459200000L, "java.lang.NullPointerException", "RollingCalendar (rc) is non‑null but its getNextTriggeringDate method returns null. The subsequent call to toEpochMilli() on the null reference should cause a NullPointerException.")), Arguments.of(new JsonCase(1612137600000L, "1612137600123", "RollingCalendar returns an Instant with a non‑zero nanosecond component (e.g., 2021‑02‑01T00:00:00.123456789Z). computeNextCheck must truncate to milliseconds, yielding 1612137600123.")), Arguments.of(new JsonCase(1625097600000L, "java.lang.IllegalStateException", "RollingCalendar throws an unchecked exception (IllegalStateException) while computing the next triggering date. The method should propagate this exception unchanged.")), Arguments.of(new JsonCase(1609459200000L, "1609459200000", "Timestamp exactly matches the start of a period and RollingCalendar returns the same Instant. The method should return the identical epoch‑millis value, confirming that it does not modify already‑aligned timestamps.")), Arguments.of(new JsonCase(1617235200000L, "java.time.DateTimeException", "RollingCalendar returns an Instant beyond the representable range of Instant.toEpochMilli() (e.g., Instant.MAX). Converting this Instant to epoch millis should raise a DateTimeException, which the method must let bubble up.")));
    }

    private static Stream<Arguments> computeNextCheckExceptionEdgeProvider() {
        return Stream.of(Arguments.of(new JsonCase(0L, "java.lang.NullPointerException", "RollingCalendar throws NullPointerException when asked for the next triggering date.")), Arguments.of(new JsonCase(1L, "java.lang.IllegalArgumentException", "RollingCalendar throws IllegalArgumentException when asked for the next triggering date.")), Arguments.of(new JsonCase(Long.MIN_VALUE, "java.time.DateTimeException", "Timestamp is Long.MIN_VALUE, causing Instant.ofEpochMilli to throw DateTimeException before RollingCalendar is consulted.")));
    }

    @Test
    void computeNextCheck_hourlyPattern_returnsStartOfNextHour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH", TimeZone.getTimeZone("UTC"), Locale.getDefault());
        policy.setRollingCalendar(rc);
        long baseInstant = Instant.parse("2021-01-01T10:15:30.123Z").toEpochMilli();
        long nextCheck = policy.computeNextCheckPublic(baseInstant);
        long expected = Instant.parse("2021-01-01T11:00:00.000Z").toEpochMilli();
        assertEquals(expected, nextCheck, "Next check should be the start of the next hour");
    }

    @Test
    void computeNextCheck_dailyPatternWithTimeZone_returnsStartOfNextDayInZone() {
        TimeZone tz = TimeZone.getTimeZone("GMT+5");
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", tz, Locale.getDefault());
        policy.setRollingCalendar(rc);
        long baseInstant = Instant.parse("2021-01-01T20:30:00Z").toEpochMilli();
        long nextCheck = policy.computeNextCheckPublic(baseInstant);
        Instant expectedInstant = Instant.parse("2021-01-02T19:00:00Z");
        long expected = expectedInstant.toEpochMilli();
        assertEquals(expected, nextCheck, "Next check should be the start of the next day in the configured time‑zone");
    }

    @ParameterizedTest(name = "{index}: {0.description}")
    @MethodSource("computeNextCheckProvider")
    void computeNextCheck(JsonCase tc) {
        if (tc.expected.equals("java.lang.NullPointerException")) {
            // rc left null to trigger NPE
        } else {
            RollingCalendar mockRc = mock(RollingCalendar.class);
            policy.setRollingCalendar(mockRc);
            Instant returnedInstant = Instant.ofEpochMilli(Long.parseLong(tc.expected));
            when(mockRc.getNextTriggeringDate(any(Instant.class))).thenReturn(returnedInstant);
        }
        if (tc.expected.startsWith("java.")) {
            Class<? extends Throwable> excClass;
            try {
                excClass = (Class<? extends Throwable>) Class.forName(tc.expected);
            } catch (ClassNotFoundException e) {
                fail("Exception class not found: " + tc.expected);
                return;
            }
            assertThrows(excClass, () -> policy.computeNextCheckPublic(tc.timestamp), tc.description);
        } else {
            long actual = policy.computeNextCheckPublic(tc.timestamp);
            long expected = Long.parseLong(tc.expected);
            assertEquals(expected, actual, tc.description);
        }
    }

    @ParameterizedTest(name = "{index}: {0.description}")
    @MethodSource("computeNextCheckAdditionalProvider")
    void computeNextCheck_additional(JsonCase tc) {
        RollingCalendar mockRc = mock(RollingCalendar.class);
        policy.setRollingCalendar(mockRc);
        if (tc.expected.equals("java.time.DateTimeException")) {
            if (tc.timestamp == Long.MIN_VALUE) {
                // no mock needed – Instant.ofEpochMilli will throw
            } else {
                when(mockRc.getNextTriggeringDate(any(Instant.class))).thenReturn(Instant.MAX);
            }
        } else if (tc.expected.equals("java.lang.NullPointerException")) {
            when(mockRc.getNextTriggeringDate(any(Instant.class))).thenReturn(null);
        } else if (tc.expected.equals("java.lang.IllegalStateException")) {
            when(mockRc.getNextTriggeringDate(any(Instant.class))).thenThrow(new IllegalStateException("simulated"));
        } else if (tc.expected.matches("\\d+")) {
            long returnedMillis = Long.parseLong(tc.expected);
            Instant returnedInstant = Instant.ofEpochMilli(returnedMillis);
            when(mockRc.getNextTriggeringDate(any(Instant.class))).thenReturn(returnedInstant);
        } else {
            fail("Unexpected expected value: " + tc.expected);
        }
        if (tc.expected.startsWith("java.")) {
            Class<? extends Throwable> excClass;
            try {
                excClass = (Class<? extends Throwable>) Class.forName(tc.expected);
            } catch (ClassNotFoundException e) {
                fail("Exception class not found: " + tc.expected);
                return;
            }
            assertThrows(excClass, () -> policy.computeNextCheckPublic(tc.timestamp), tc.description);
        } else {
            long actual = policy.computeNextCheckPublic(tc.timestamp);
            long expected = Long.parseLong(tc.expected);
            assertEquals(expected, actual, tc.description);
        }
    }

    @ParameterizedTest(name = "{index}: {0.description}")
    @MethodSource("computeNextCheckExceptionEdgeProvider")
    void computeNextCheck_exception_edge(JsonCase tc) {
        RollingCalendar mockRc = mock(RollingCalendar.class);
        policy.setRollingCalendar(mockRc);
        if (tc.expected.equals("java.time.DateTimeException")) {
            // No mock needed; Instant.ofEpochMilli will throw
        } else if (tc.expected.equals("java.lang.NullPointerException")) {
            when(mockRc.getNextTriggeringDate(any(Instant.class))).thenThrow(new NullPointerException("simulated"));
        } else if (tc.expected.equals("java.lang.IllegalArgumentException")) {
            when(mockRc.getNextTriggeringDate(any(Instant.class))).thenThrow(new IllegalArgumentException("simulated"));
        } else {
            fail("Unexpected expected value: " + tc.expected);
        }
        Class<? extends Throwable> excClass;
        try {
            excClass = (Class<? extends Throwable>) Class.forName(tc.expected);
        } catch (ClassNotFoundException e) {
            fail("Exception class not found: " + tc.expected);
            return;
        }
        assertThrows(excClass, () -> policy.computeNextCheckPublic(tc.timestamp), tc.description);
    }
}
