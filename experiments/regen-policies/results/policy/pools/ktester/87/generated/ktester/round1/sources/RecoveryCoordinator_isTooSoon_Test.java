package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class RecoveryCoordinator_isTooSoon_Test {

    private static final long NOW = System.currentTimeMillis();

    private RecoveryCoordinator rc;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh instance with a deterministic current time.
        rc = new RecoveryCoordinator(NOW);
    }

    /**
     * Helper to set the private field {@code next} via reflection.
     */
    private static void setNext(RecoveryCoordinator instance, long value) {
        try {
            Field f = RecoveryCoordinator.class.getDeclaredField("next");
            f.setAccessible(true);
            f.setLong(instance, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Helper to read the private field {@code next} via reflection.
     */
    private static long getNext(RecoveryCoordinator instance) {
        try {
            Field f = RecoveryCoordinator.class.getDeclaredField("next");
            f.setAccessible(true);
            return f.getLong(instance);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> provideNowGreaterThanNextCases() {
        return Stream.of(// initial next, mocked now, mocked backoff, description
        Arguments.of(1000L, 2000L, RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN, "Force `next` to past timestamp, now later"), Arguments.of(0L, 500L, RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN, "Default `next` (0) with positive now"), Arguments.of(900L, 1000L, RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN, "Custom backoff (minimum) with now just after next"));
    }

    private static Stream<Arguments> provideNowNotGreaterThanNextCases() {
        return Stream.of(Arguments.of(2000L, 2000L, "Equality case: now equals next"), Arguments.of(3000L, 2500L, "Now earlier than next (future next)"), Arguments.of(0L, 0L, "Both now and next are zero"));
    }

    /**
     * Set the private back‑off coefficient field (the field used by {@code getBackoffCoefficient()}).
     */
    private static void setBackoffCoefficient(RecoveryCoordinator instance, long value) {
        try {
            Field f = RecoveryCoordinator.class.getDeclaredField("backoffCoefficient");
            f.setAccessible(true);
            f.setLong(instance, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void recoveryNotNeededAfterInit() {
        // A plain constructor should schedule the next recovery in the future,
        // therefore the first call must report “too soon”.
        RecoveryCoordinator fresh = new RecoveryCoordinator();
        assertTrue(fresh.isTooSoon(), "Immediately after default construction recovery should be considered too soon");
    }

    @Test
    void recoveryNotNeededIfAsleepForLessThanBackOffTime() {
        rc.setCurrentTime(NOW + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN / 2);
        assertTrue(rc.isTooSoon(), "When the elapsed time is less than the minimum back‑off, recovery must be deferred");
    }

    @Test
    void recoveryNeededIfAsleepForMoreThanBackOffTime() {
        rc.setCurrentTime(NOW + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 20);
        assertFalse(rc.isTooSoon(), "When the elapsed time exceeds the minimum back‑off, recovery should be allowed");
    }

    @Test
    void recoveryNotNeededIfCurrentTimeExactlyBackOffTime() {
        rc.setCurrentTime(NOW + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN);
        assertTrue(rc.isTooSoon(), "Exactly at the back‑off threshold recovery is still considered too soon");
    }

    @Test
    void recoveryNeededIfCurrentTimeJustBeyondBackOffTime() {
        rc.setCurrentTime(NOW + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 1);
        assertFalse(rc.isTooSoon(), "Just beyond the back‑off threshold recovery must be permitted");
    }

    @Test
    void recoveryConditionDetectedEvenAfterLongIntervals() {
        // The back‑off coefficient quadruples each time recovery is performed.
        // By doubling the offset on each iteration we trigger recovery on every
        // even iteration and skip it on every odd iteration.
        long offset = RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;
        for (int i = 0; i < 16; i++) {
            rc.setCurrentTime(NOW + offset);
            if (i % 2 == 0) {
                assertTrue(rc.isTooSoon(), "Iteration " + i + ": recovery should be deferred at offset " + offset);
            } else {
                assertFalse(rc.isTooSoon(), "Iteration " + i + ": recovery should be allowed at offset " + offset);
            }
            // double the offset for the next loop
            offset *= 2;
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideNowGreaterThanNextCases")
    void whenNowGreaterThanNext_thenReturnsFalseAndUpdatesNext(long initialNext, long mockedNow, long mockedBackoff, String description) {
        // Use a fresh instance (no spying required).
        RecoveryCoordinator rc = new RecoveryCoordinator();
        // Initialise internal state.
        setNext(rc, initialNext);
        setBackoffCoefficient(rc, mockedBackoff);
        // control the current time
        rc.setCurrentTime(mockedNow);
        // Execute the method under test.
        boolean result = rc.isTooSoon();
        // Verify the boolean result.
        assertFalse(result, description + " – expected false because now > next");
        // Verify that `next` has been updated to now + backoff.
        long expectedNext = mockedNow + mockedBackoff;
        long actualNext = getNext(rc);
        assertEquals(expectedNext, actualNext, description + " – `next` should be updated to now + backoff");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideNowNotGreaterThanNextCases")
    void whenNowNotGreaterThanNext_thenReturnsTrueAndKeepsNext(long initialNext, long mockedNow, String description) {
        RecoveryCoordinator rc = new RecoveryCoordinator();
        // Initialise internal state.
        setNext(rc, initialNext);
        // control the current time
        rc.setCurrentTime(mockedNow);
        // Call the method.
        boolean result = rc.isTooSoon();
        // Verify result.
        assertTrue(result, description + " – expected true because now <= next");
        // Verify that `next` has NOT been changed.
        long actualNext = getNext(rc);
        assertEquals(initialNext, actualNext, description + " – `next` must remain unchanged");
    }
}
