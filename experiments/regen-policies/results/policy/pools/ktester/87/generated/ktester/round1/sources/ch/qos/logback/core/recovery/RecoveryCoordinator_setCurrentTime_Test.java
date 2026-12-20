package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class RecoveryCoordinator_setCurrentTime_Test {

    // Shared test data
    private long now;

    private RecoveryCoordinator rc;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh instance before each test so that tests are
        // independent and deterministic.
        now = System.currentTimeMillis();
        rc = new RecoveryCoordinator(now);
        // relevant for the setCurrentTime tests.
        rc = new RecoveryCoordinator();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the instance – not strictly required but
        // makes the intent clear.
        rc = null;
        rc = null;
    }

    // -----------------------------------------------------------------------
    private long getCurrentTimeViaReflection(RecoveryCoordinator instance) {
        try {
            Field field = RecoveryCoordinator.class.getDeclaredField("currentTime");
            field.setAccessible(true);
            return (long) field.get(instance);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access private field 'currentTime' via reflection", e);
            // unreachable – fail() throws AssertionError
            return -1;
        }
    }

    // -----------------------------------------------------------------------
    private static Stream<Arguments> provideSetCurrentTimeCases() {
        return Stream.of(// typical positive timestamp
        Arguments.of(12345L), // zero value
        Arguments.of(0L), // negative timestamp
        Arguments.of(-1L), // maximum long
        Arguments.of(Long.MAX_VALUE), // minimum long
        Arguments.of(Long.MIN_VALUE));
    }

    @Test
    @DisplayName("setCurrentTime updates internal time and makes isTooSoon true when within back‑off")
    void setCurrentTimeWithinBackoff_ShouldBeTooSoon() {
        // given: a time that is less than the minimum back‑off interval
        long forcedTime = now + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN / 2;
        // when: we force the coordinator's current time
        rc.setCurrentTime(forcedTime);
        // then: recovery is still considered "too soon"
        assertTrue(rc.isTooSoon(), () -> "Expected isTooSoon() to be true when forced time is within back‑off interval");
    }

    @Test
    @DisplayName("setCurrentTime updates internal time and makes isTooSoon false when beyond back‑off")
    void setCurrentTimeBeyondBackoff_ShouldNotBeTooSoon() {
        // given: a time that exceeds the minimum back‑off interval
        long forcedTime = now + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 20;
        // when: we force the coordinator's current time
        rc.setCurrentTime(forcedTime);
        // then: recovery is no longer "too soon"
        assertFalse(rc.isTooSoon(), () -> "Expected isTooSoon() to be false when forced time exceeds back‑off interval");
    }

    @Test
    @DisplayName("setCurrentTime exactly at back‑off boundary keeps isTooSoon true")
    void setCurrentTimeExactlyAtBackoff_ShouldBeTooSoon() {
        // given: a time exactly equal to the minimum back‑off interval
        long forcedTime = now + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;
        // when: we set the current time
        rc.setCurrentTime(forcedTime);
        // then: the coordinator should still consider it "too soon"
        assertTrue(rc.isTooSoon(), () -> "Expected isTooSoon() to be true when forced time equals back‑off interval");
    }

    @Test
    @DisplayName("Repeated calls to setCurrentTime simulate back‑off growth")
    void repeatedSetCurrentTime_AlternatingIsTooSoon() {
        // given: start with the minimum back‑off interval
        long offset = RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;
        // when / then: each iteration doubles the offset; the expectation
        // alternates because the internal back‑off coefficient is multiplied
        // by BACKOFF_MULTIPLIER (4) after each successful recovery detection.
        for (int i = 0; i < 8; i++) {
            long forcedTime = now + offset;
            rc.setCurrentTime(forcedTime);
            if (i % 2 == 0) {
                // use a plain string message (no lambda capturing mutable variables)
                assertTrue(rc.isTooSoon(), "Iteration " + i + ": expected isTooSoon() to be true at offset " + offset);
            } else {
                assertFalse(rc.isTooSoon(), "Iteration " + i + ": expected isTooSoon() to be false at offset " + offset);
            }
            // double the offset for the next loop
            offset *= 2;
        }
    }

    // -----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] forcedTime={0}")
    @MethodSource("provideSetCurrentTimeCases")
    @DisplayName("setCurrentTime stores the supplied value unchanged")
    void setCurrentTime_StoresValue_Unchanged(long forcedTime) {
        // Act
        rc.setCurrentTime(forcedTime);
        // Assert – read the private field to verify the exact stored value
        long actual = getCurrentTimeViaReflection(rc);
        assertEquals(forcedTime, actual, () -> "Expected internal currentTime to be " + forcedTime + " but was " + actual);
    }

    // -----------------------------------------------------------------------
    @Test
    @DisplayName("setCurrentTime overwrites previous value on successive calls")
    void setCurrentTime_SequentialCalls_Overwrite() {
        // first call
        rc.setCurrentTime(100L);
        long afterFirst = getCurrentTimeViaReflection(rc);
        assertEquals(100L, afterFirst, "First call should store 100L");
        // second call – should replace the earlier value
        rc.setCurrentTime(200L);
        long afterSecond = getCurrentTimeViaReflection(rc);
        assertEquals(200L, afterSecond, "Second call should overwrite previous value and store 200L");
    }
}
