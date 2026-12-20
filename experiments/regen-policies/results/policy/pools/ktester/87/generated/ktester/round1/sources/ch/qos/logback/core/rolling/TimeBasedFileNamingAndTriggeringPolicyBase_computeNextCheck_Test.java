package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.DateTimeException;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TimeBasedFileNamingAndTriggeringPolicyBase_computeNextCheck_Test {

    @Mock
    RollingCalendar mockRollingCalendar;

    /**
     * The concrete instance under test.  It is an anonymous subclass that
     * implements the minimal abstract contract of {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
     */
    TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a very small concrete implementation that satisfies the abstract methods.
        policy = new TimeBasedFileNamingAndTriggeringPolicyBase<Object>() {

            @Override
            public boolean isTriggeringEvent(File activeFile, Object event) {
                return false;
            }

            @Override
            public void start() {
                // No‑op for this test.
            }

            @Override
            public void stop() {
                // No‑op for this test.
            }

            @Override
            public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
                return null;
            }

            @Override
            public String getElapsedPeriodsFileName() {
                return null;
            }

            @Override
            public long getCurrentTime() {
                return 0L;
            }

            @Override
            public void setCurrentTime(long timeInMillis) {
                // No‑op for this test.
            }

            @Override
            protected void setDateInCurrentPeriod(long timestamp) {
                // No‑op for this test.
            }

            @Override
            public void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<Object> _tbrp) {
                // No‑op for this test.
            }

            @Override
            public ArchiveRemover getArchiveRemover() {
                return null;
            }
        };
        // Inject the mocked RollingCalendar into the protected `rc` field.
        Field rcField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("rc");
        rcField.setAccessible(true);
        rcField.set(policy, mockRollingCalendar);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(mockRollingCalendar);
    }

    /* -------------------------------------------------------------
     *  Normal behavior
     * ------------------------------------------------------------- */
    private static Stream<Arguments> normalBehaviorProvider() {
        return Stream.of(// timestamp = 1 -> RollingCalendar returns 1000 ms
        Arguments.of(1L, Instant.ofEpochMilli(1000L), 1000L), // timestamp = 2021‑06‑01 12:00:00 UTC -> next hour
        Arguments.of(1622548800000L, Instant.ofEpochMilli(1622552400000L), 1622552400000L));
    }

    /* -------------------------------------------------------------
     *  Edge cases
     * ------------------------------------------------------------- */
    private static Stream<Arguments> edgeCasesProvider() {
        return Stream.of(// negative timestamp -> calendar returns epoch (0)
        Arguments.of(-1L, Instant.ofEpochMilli(0L), 0L), // Long.MAX_VALUE -> calendar echoes the same instant
        Arguments.of(Long.MAX_VALUE, Instant.ofEpochMilli(Long.MAX_VALUE), Long.MAX_VALUE));
    }

    /* -------------------------------------------------------------
     *  Boundary timestamps
     * ------------------------------------------------------------- */
    private static Stream<Arguments> boundaryTimestampsProvider() {
        return Stream.of(// Long.MIN_VALUE echoed back
        Arguments.of(Long.MIN_VALUE, Instant.ofEpochMilli(Long.MIN_VALUE), Long.MIN_VALUE), // epoch (0) -> next day start (86 400 000)
        Arguments.of(0L, Instant.ofEpochMilli(86_400_000L), 86_400_000L));
    }

    /* -------------------------------------------------------------
     *  RollingCalendar offset variations
     * ------------------------------------------------------------- */
    private static Stream<Arguments> offsetVariationsProvider() {
        return Stream.of(// +60 000 ms offset
        Arguments.of(123_456_789L, Instant.ofEpochMilli(123_516_789L), 123_516_789L), Arguments.of(1_609_459_200_000L, Instant.ofEpochMilli(1_609_459_260_000L), 1_609_459_260_000L));
    }

    @Test
    void computeNextCheck_ForwardsTimestampAndReturnsCalendarResult() {
        // GIVEN
        long inputTimestamp = 1_600_000_000_000L;
        Instant expectedInstant = Instant.ofEpochMilli(1_600_000_123_456L);
        when(mockRollingCalendar.getNextTriggeringDate(any(Instant.class))).thenReturn(expectedInstant);
        // WHEN
        long nextCheck = policy.computeNextCheck(inputTimestamp);
        // THEN
        ArgumentCaptor<Instant> instantCaptor = ArgumentCaptor.forClass(Instant.class);
        verify(mockRollingCalendar, times(1)).getNextTriggeringDate(instantCaptor.capture());
        assertEquals(Instant.ofEpochMilli(inputTimestamp), instantCaptor.getValue(), "The Instant passed to RollingCalendar must represent the supplied timestamp");
        assertEquals(expectedInstant.toEpochMilli(), nextCheck, "computeNextCheck should return the epoch‑millis of the Instant returned by RollingCalendar");
    }

    @Test
    void computeNextCheck_WithDifferentTimestamp() {
        // GIVEN
        long ts = 2_147_483_647L;
        Instant nextInstant = Instant.ofEpochMilli(2_147_500_000L);
        when(mockRollingCalendar.getNextTriggeringDate(eq(Instant.ofEpochMilli(ts)))).thenReturn(nextInstant);
        // WHEN
        long result = policy.computeNextCheck(ts);
        // THEN
        assertEquals(nextInstant.toEpochMilli(), result, "Result must correspond to the mocked next triggering date");
        verify(mockRollingCalendar, times(1)).getNextTriggeringDate(eq(Instant.ofEpochMilli(ts)));
    }

    @ParameterizedTest(name = "[{index}] computeNextCheck normal: timestamp={0}")
    @MethodSource("normalBehaviorProvider")
    void computeNextCheck_normalBehavior(long timestamp, Instant calendarResult, long expected) {
        when(mockRollingCalendar.getNextTriggeringDate(eq(Instant.ofEpochMilli(timestamp)))).thenReturn(calendarResult);
        long actual = policy.computeNextCheck(timestamp);
        assertEquals(expected, actual);
        verify(mockRollingCalendar, times(1)).getNextTriggeringDate(eq(Instant.ofEpochMilli(timestamp)));
    }

    @ParameterizedTest(name = "[{index}] computeNextCheck edge case: timestamp={0}")
    @MethodSource("edgeCasesProvider")
    void computeNextCheck_edgeCases(long timestamp, Instant calendarResult, long expected) {
        when(mockRollingCalendar.getNextTriggeringDate(eq(Instant.ofEpochMilli(timestamp)))).thenReturn(calendarResult);
        long actual = policy.computeNextCheck(timestamp);
        assertEquals(expected, actual);
    }

    /* -------------------------------------------------------------
     *  Error handling – null RollingCalendar field
     * ------------------------------------------------------------- */
    @Test
    void computeNextCheck_nullRollingCalendarField_throwsNPE() throws Exception {
        // Set the `rc` field to null to simulate mis‑configuration.
        Field rcField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("rc");
        rcField.setAccessible(true);
        rcField.set(policy, null);
        assertThrows(NullPointerException.class, () -> policy.computeNextCheck(0L), "When rc is null, computeNextCheck should throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] computeNextCheck boundary timestamp: {0}")
    @MethodSource("boundaryTimestampsProvider")
    void computeNextCheck_boundaryTimestamps(long timestamp, Instant calendarResult, long expected) {
        when(mockRollingCalendar.getNextTriggeringDate(eq(Instant.ofEpochMilli(timestamp)))).thenReturn(calendarResult);
        assertEquals(expected, policy.computeNextCheck(timestamp));
    }

    @ParameterizedTest(name = "[{index}] computeNextCheck offset variation: timestamp={0}")
    @MethodSource("offsetVariationsProvider")
    void computeNextCheck_offsetVariations(long timestamp, Instant calendarResult, long expected) {
        when(mockRollingCalendar.getNextTriggeringDate(eq(Instant.ofEpochMilli(timestamp)))).thenReturn(calendarResult);
        assertEquals(expected, policy.computeNextCheck(timestamp));
    }

    /* -------------------------------------------------------------
     *  Exception propagation – RollingCalendar throws checked/unchecked
     * ------------------------------------------------------------- */
    @Test
    void computeNextCheck_rollingCalendarThrowsIllegalStateException_propagates() {
        long ts = 5_000L;
        when(mockRollingCalendar.getNextTriggeringDate(any())).thenThrow(new IllegalStateException("boom"));
        assertThrows(IllegalStateException.class, () -> policy.computeNextCheck(ts));
    }

    @Test
    void computeNextCheck_rollingCalendarThrowsIllegalArgumentException_propagates() {
        long ts = 12_345L;
        when(mockRollingCalendar.getNextTriggeringDate(any())).thenThrow(new IllegalArgumentException("bad arg"));
        assertThrows(IllegalArgumentException.class, () -> policy.computeNextCheck(ts));
    }

    @Test
    void computeNextCheck_rollingCalendarThrowsRuntimeException_propagates() {
        long ts = 98_765L;
        when(mockRollingCalendar.getNextTriggeringDate(any())).thenThrow(new RuntimeException("runtime"));
        assertThrows(RuntimeException.class, () -> policy.computeNextCheck(ts));
    }

    /* -------------------------------------------------------------
     *  Null return from RollingCalendar
     * ------------------------------------------------------------- */
    @Test
    void computeNextCheck_rollingCalendarReturnsNull_throwsNPE() {
        long ts = 2_500L;
        when(mockRollingCalendar.getNextTriggeringDate(any())).thenReturn(null);
        assertThrows(NullPointerException.class, () -> policy.computeNextCheck(ts), "If RollingCalendar returns null, computeNextCheck should NPE when calling toEpochMilli");
    }

    /* -------------------------------------------------------------
     *  Instant conversion exception (DateTimeException)
     * ------------------------------------------------------------- */
    @Test
    void computeNextCheck_rollingCalendarReturnsInstantMax_throwsDateTimeException() {
        long ts = 0L;
        when(mockRollingCalendar.getNextTriggeringDate(any())).thenReturn(Instant.MAX);
        assertThrows(DateTimeException.class, () -> policy.computeNextCheck(ts));
    }
}
