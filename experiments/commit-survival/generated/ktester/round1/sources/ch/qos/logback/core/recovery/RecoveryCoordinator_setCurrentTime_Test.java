package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class RecoveryCoordinator_setCurrentTime_Test {

    /**
     * Fixed point in time used as a baseline for all tests.
     */
    private long now;

    /**
     * The object under test.
     */
    private RecoveryCoordinator rc;

    @BeforeEach
    void setupBeforeEach() {
        // Use the real system clock as a reference but keep it constant per test run.
        now = System.currentTimeMillis();
        // Initialise the coordinator with a known current time so that the back‑off logic
        // starts from a predictable state.  The real class provides a constructor that
        // accepts an initial time; the test framework assumes its existence.
        rc = new RecoveryCoordinator(now);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests.
        rc = null;
    }

    /* ------------------------------------------------------------
     *  Helper to read the private {@code currentTime} field.
     *  ------------------------------------------------------------ */
    private long getCurrentTimeField() throws Exception {
        Field field = RecoveryCoordinator.class.getDeclaredField("currentTime");
        field.setAccessible(true);
        return field.getLong(rc);
    }

    /* ------------------------------------------------------------
     *  Group: setCurrentTime - basic assignments
     *  ------------------------------------------------------------ */
    static Stream<Arguments> basicAssignmentsProvider() {
        return Stream.of(Arguments.of(0L, 0L), Arguments.of(123_456_789L, 123_456_789L), Arguments.of(-1L, -1L), Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE), Arguments.of(Long.MIN_VALUE, Long.MIN_VALUE));
    }

    /* ------------------------------------------------------------
     *  Group: setCurrentTime - overwriting and idempotence
     *  ------------------------------------------------------------ */
    static Stream<Arguments> overwritingProvider() {
        return Stream.of(// first set 100, then 200 → expect 100 then 200
        Arguments.of(new long[] { 100L, 200L }, new long[] { 100L, 200L }), // first set 200, then -1 → expect 200 then -1
        Arguments.of(new long[] { 200L, -1L }, new long[] { 200L, -1L }), // set 200 twice → expect 200 after each call (idempotent)
        Arguments.of(new long[] { 200L, 200L }, new long[] { 200L, 200L }));
    }

    /* ------------------------------------------------------------
     *  Group: setCurrentTime - backoff constant boundaries
     *  ------------------------------------------------------------ */
    static Stream<Arguments> backoffBoundariesProvider() {
        return Stream.of(Arguments.of(RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN, RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN), Arguments.of(RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN - 1, RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN - 1), Arguments.of(RecoveryCoordinator.BACKOFF_MULTIPLIER, RecoveryCoordinator.BACKOFF_MULTIPLIER), Arguments.of(RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX, RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX), Arguments.of(RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX + 1, RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX + 1));
    }

    /* ------------------------------------------------------------
     *  Group: setCurrentTime - typical timestamps and small values
     *  ------------------------------------------------------------ */
    static Stream<Arguments> typicalTimestampsProvider() {
        return Stream.of(Arguments.of(1L, 1L), Arguments.of(-100L, -100L), // approx. year 2023
        Arguments.of(1_700_000_000_000L, 1_700_000_000_000L));
    }

    @Test
    void recoveryNotNeededIfAsleepForLessThanBackOffTime() {
        // Force the internal time to a value that is still within the minimum back‑off.
        rc.setCurrentTime(now + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN / 2);
        assertTrue(rc.isTooSoon(), "When the elapsed time is less than the minimum back‑off, recovery should be considered too soon.");
    }

    @Test
    void recoveryNeededIfAsleepForMoreThanBackOffTime() {
        // Force the internal time to exceed the minimum back‑off by a margin.
        rc.setCurrentTime(now + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 20);
        assertFalse(rc.isTooSoon(), "When the elapsed time exceeds the minimum back‑off, recovery should be allowed.");
    }

    @Test
    void recoveryNotNeededIfCurrentTimeSetToExactBackOffTime() {
        // Exactly at the back‑off threshold – the original implementation treats this as “too soon”.
        rc.setCurrentTime(now + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN);
        assertTrue(rc.isTooSoon(), "When the elapsed time equals the minimum back‑off, recovery should still be considered too soon.");
    }

    @Test
    void recoveryNeededIfCurrentTimeSetJustBeyondBackOffTime() {
        // One millisecond beyond the threshold should trigger recovery.
        rc.setCurrentTime(now + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 1);
        assertFalse(rc.isTooSoon(), "When the elapsed time is just beyond the minimum back‑off, recovery should be allowed.");
    }

    @Test
    void recoveryConditionDetectedEvenAfterLongIntervals() {
        // The back‑off interval doubles after each successful recovery.
        // By repeatedly doubling the offset we expect the “too soon” flag to alternate.
        long offset = RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;
        for (int i = 0; i < 16; i++) {
            rc.setCurrentTime(now + offset);
            if (i % 2 == 0) {
                assertTrue(rc.isTooSoon(), "Iteration " + i + ": recovery should be too soon at offset " + offset);
            } else {
                assertFalse(rc.isTooSoon(), "Iteration " + i + ": recovery should be allowed at offset " + offset);
            }
            // Simulate the exponential back‑off growth.
            offset *= 2;
        }
    }

    @ParameterizedTest(name = "basic assignment forcedTime={0}")
    @MethodSource("basicAssignmentsProvider")
    void setCurrentTime_basicAssignments(long forcedTime, long expected) throws Exception {
        rc.setCurrentTime(forcedTime);
        assertEquals(expected, getCurrentTimeField(), "The private currentTime field must store the exact value passed to setCurrentTime.");
    }

    @ParameterizedTest(name = "overwriting sequence {0}")
    @MethodSource("overwritingProvider")
    void setCurrentTime_overwritingAndIdempotence(long[] sequence, long[] expected) throws Exception {
        for (int i = 0; i < sequence.length; i++) {
            rc.setCurrentTime(sequence[i]);
            assertEquals(expected[i], getCurrentTimeField(), "After invocation " + (i + 1) + " the currentTime field should be " + expected[i]);
        }
    }

    @ParameterizedTest(name = "backoff boundary forcedTime={0}")
    @MethodSource("backoffBoundariesProvider")
    void setCurrentTime_backoffConstantBoundaries(long forcedTime, long expected) throws Exception {
        rc.setCurrentTime(forcedTime);
        assertEquals(expected, getCurrentTimeField(), "The method must store the value unchanged even when it matches a back‑off constant.");
    }

    @ParameterizedTest(name = "typical timestamp forcedTime={0}")
    @MethodSource("typicalTimestampsProvider")
    void setCurrentTime_typicalTimestamps(long forcedTime, long expected) throws Exception {
        rc.setCurrentTime(forcedTime);
        assertEquals(expected, getCurrentTimeField(), "Typical timestamp values must be stored without alteration.");
    }
}
