package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RecoveryCoordinator_setCurrentTime_Test {

    private long now;

    private RecoveryCoordinator rc;

    @BeforeEach
    void setupBeforeEach() {
        // Capture a stable reference time for each test.
        now = System.currentTimeMillis();
        // Initialise the coordinator with the captured time.
        rc = new RecoveryCoordinator(now);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        rc = null;
    }

    /**
     * Supplies a stream of arguments representing the different {@code forcedTime}
     * values described in the JSON test specification.
     *
     * @return a stream of {@link Arguments}
     */
    private static Stream<Arguments> provideForcedTimes() {
        return Stream.of(// group: setCurrentTime
        // zero
        Arguments.of(0L), // normal positive
        Arguments.of(1_234_567_890L), // simple negative
        Arguments.of(-1L), // group: setCurrentTime_additional
        // minimal positive non‑zero
        Arguments.of(1L), // 9223372036854775807
        Arguments.of(Long.MAX_VALUE), // -9223372036854775808
        Arguments.of(Long.MIN_VALUE), // 20
        Arguments.of(RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN), // 327680
        Arguments.of(RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX), // large negative
        Arguments.of(-1_234_567_890L));
    }

    @Test
    void setCurrentTimeLessThanBackoff_ShouldBeTooSoon() {
        // GIVEN a time that is half the minimum back‑off interval
        long forced = now + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN / 2;
        // WHEN we force the coordinator's current time
        rc.setCurrentTime(forced);
        // THEN recovery is still considered "too soon"
        assertTrue(rc.isTooSoon(), "Expected isTooSoon() to be true when forced time is less than the back‑off interval");
    }

    @Test
    void setCurrentTimeExactlyBackoff_ShouldBeTooSoon() {
        // GIVEN a time that equals the minimum back‑off interval
        long forced = now + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;
        // WHEN we force the coordinator's current time
        rc.setCurrentTime(forced);
        // THEN the coordinator should still report "too soon"
        assertTrue(rc.isTooSoon(), "Expected isTooSoon() to be true when forced time equals the back‑off interval");
    }

    @Test
    void setCurrentTimeJustBeyondBackoff_ShouldNotBeTooSoon() {
        // GIVEN a time that exceeds the minimum back‑off interval by one millisecond
        long forced = now + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 1;
        // WHEN we force the coordinator's current time
        rc.setCurrentTime(forced);
        // THEN recovery is no longer "too soon"
        assertFalse(rc.isTooSoon(), "Expected isTooSoon() to be false when forced time exceeds the back‑off interval");
    }

    @Test
    void setCurrentTimeMuchLater_ShouldRespectBackoffGrowth() {
        // The coordinator doubles its back‑off after each successful recovery.
        // Simulate a series of forced times that progressively increase.
        long offset = RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;
        for (int i = 0; i < 8; i++) {
            rc.setCurrentTime(now + offset);
            if (i % 2 == 0) {
                // Even iteration: still within back‑off window
                assertTrue(rc.isTooSoon(), "Iteration " + i + ": expected too soon for offset " + offset);
            } else {
                // Odd iteration: beyond back‑off window
                assertFalse(rc.isTooSoon(), "Iteration " + i + ": expected not too soon for offset " + offset);
            }
            // Mimic the back‑off growth that would happen after a recovery.
            offset *= 2;
        }
    }

    @Test
    void defaultConstructor_ShouldBeTooSoonInitially() {
        // GIVEN a freshly constructed coordinator with no explicit time
        RecoveryCoordinator fresh = new RecoveryCoordinator();
        // THEN it should report that recovery is "too soon"
        assertTrue(fresh.isTooSoon(), "A newly created RecoveryCoordinator should initially be in the 'too soon' state");
    }

    /**
     * Parameterised test that checks the private {@code currentTime} field is set
     * exactly to the value supplied to {@link RecoveryCoordinator#setCurrentTime(long)}.
     *
     * <p>
     * The test data covers normal, boundary and extreme values (including {@code 0},
     * negative numbers, {@code Long.MAX_VALUE} and {@code Long.MIN_VALUE}).
     * </p>
     *
     * @param forcedTime the value passed to {@code setCurrentTime}
     */
    @ParameterizedTest(name = "setCurrentTime({0}) should store the same value in the private field")
    @MethodSource("provideForcedTimes")
    void setCurrentTime_UpdatesPrivateField(long forcedTime) throws Exception {
        // WHEN we invoke the method under test
        rc.setCurrentTime(forcedTime);
        // THEN the private field `currentTime` must contain exactly the same value
        Field field = RecoveryCoordinator.class.getDeclaredField("currentTime");
        field.setAccessible(true);
        long actual = (long) field.get(rc);
        assertEquals(forcedTime, actual, () -> "Private field `currentTime` should be set to " + forcedTime);
    }
}