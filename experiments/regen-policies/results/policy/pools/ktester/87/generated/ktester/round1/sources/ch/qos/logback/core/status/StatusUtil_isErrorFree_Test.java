package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatusUtil_isErrorFree_Test {

    /**
     * Mocked {@link StatusManager} – the real behaviour is not needed for these tests.
     */
    @Mock
    StatusManager mockStatusManager;

    /**
     * Spy of the class under test.
     */
    StatusUtil statusUtilSpy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and then spy it so we can stub getHighestLevel().
        StatusUtil realInstance = new StatusUtil(mockStatusManager);
        statusUtilSpy = Mockito.spy(realInstance);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid cross‑test interference.
        Mockito.reset(statusUtilSpy);
    }

    /**
     * Provides a stream of arguments: {@code threshold}, {@code stubLevel},
     * {@code expectedResult}.  The {@code stubLevel} values are chosen to match
     * the description of each test case in the supplied JSON.
     */
    private static Stream<Arguments> provideIsErrorFreeScenarios() {
        return Stream.of(// ----- group: isErrorFree -------------------------------------------------
        // threshold = 0   → highest level INFO  → true
        arguments(0L, Status.INFO, true), // threshold = 1000 → highest level ERROR → false
        arguments(1000L, Status.ERROR, false), // threshold = 5000 → highest level (simulated) > ERROR → false
        arguments(5000L, Status.ERROR + 1, false), // threshold = -1  → highest level INFO (lowest) → true
        arguments(-1L, Status.INFO, true), // threshold = Long.MAX_VALUE → highest level ERROR → false
        arguments(Long.MAX_VALUE, Status.ERROR, false), // threshold = 250 → highest level WARN (still < ERROR) → true
        arguments(250L, Status.WARN, true), // ----- group: isErrorFree_additional ---------------------------------------
        // threshold = 1   → highest level INFO → true
        arguments(1L, Status.INFO, true), // threshold = 999 → highest level WARN → true
        arguments(999L, Status.WARN, true), // threshold = 1001 → highest level ERROR → false
        arguments(1001L, Status.ERROR, false), // threshold = 4999 → highest level ERROR → false
        arguments(4999L, Status.ERROR, false), // threshold = 6000 → highest level > ERROR → false
        arguments(6000L, Status.ERROR + 1, false), // threshold = Long.MIN_VALUE → highest level INFO → true
        arguments(Long.MIN_VALUE, Status.INFO, true), // threshold = 123456789 → highest level > ERROR → false
        arguments(123456789L, Status.ERROR + 1, false));
    }

    /**
     * When the highest status level within the given threshold is lower than {@link Status#ERROR},
     * {@code isErrorFree} must return {@code true}.
     */
    @Test
    void whenHighestLevelIsBelowError_thenIsErrorFreeReturnsTrue() {
        // GIVEN – stub getHighestLevel to return INFO (which is lower than ERROR)
        long anyThreshold = 1000L;
        doReturn(Status.INFO).when(statusUtilSpy).getHighestLevel(anyThreshold);
        // WHEN
        boolean result = statusUtilSpy.isErrorFree(anyThreshold);
        // THEN
        assertTrue(result, "Expected isErrorFree to be true when highest level is INFO");
    }

    /**
     * When the highest status level within the threshold is exactly {@link Status#ERROR},
     * {@code isErrorFree} must return {@code false}.
     */
    @Test
    void whenHighestLevelIsError_thenIsErrorFreeReturnsFalse() {
        // GIVEN – stub getHighestLevel to return ERROR
        long anyThreshold = 2000L;
        doReturn(Status.ERROR).when(statusUtilSpy).getHighestLevel(anyThreshold);
        // WHEN
        boolean result = statusUtilSpy.isErrorFree(anyThreshold);
        // THEN
        assertFalse(result, "Expected isErrorFree to be false when highest level is ERROR");
    }

    /**
     * When the highest status level within the threshold is higher than {@link Status#ERROR}
     * (e.g., WARN), {@code isErrorFree} must also return {@code false}.
     */
    @Test
    void whenHighestLevelIsAboveError_thenIsErrorFreeReturnsFalse() {
        // GIVEN – stub getHighestLevel to return a value greater than ERROR
        long anyThreshold = 500L;
        doReturn(Status.ERROR + 1).when(statusUtilSpy).getHighestLevel(anyThreshold);
        // WHEN
        boolean result = statusUtilSpy.isErrorFree(anyThreshold);
        // THEN
        assertFalse(result, "Expected isErrorFree to be false when highest level is above ERROR");
    }

    /**
     * Parameterized test that verifies {@link StatusUtil#isErrorFree(long)} returns
     * the expected boolean for a variety of thresholds and simulated highest
     * status levels.
     *
     * @param threshold   the value passed to {@code isErrorFree}
     * @param stubLevel   the level that {@code getHighestLevel} will be stubbed to return
     * @param expected    the expected result of {@code isErrorFree}
     */
    @ParameterizedTest(name = "[{index}] threshold={0}, stubLevel={1}, expected={2}")
    @MethodSource("provideIsErrorFreeScenarios")
    void isErrorFree_variousScenarios(long threshold, int stubLevel, boolean expected) {
        // GIVEN – stub getHighestLevel to return the desired level for this threshold
        doReturn(stubLevel).when(statusUtilSpy).getHighestLevel(threshold);
        // WHEN
        boolean result = statusUtilSpy.isErrorFree(threshold);
        // THEN
        assertEquals(expected, result, () -> String.format("isErrorFree(%d) expected %b when highest level is %d", threshold, expected, stubLevel));
    }

    /**
     * Verifies that calling {@code isErrorFree} on a {@link StatusUtil} instance
     * that was constructed without a {@link StatusManager} results in a
     * {@link NullPointerException}.  The NPE originates from the real
     * {@code getHighestLevel} implementation trying to dereference {@code sm}.
     */
    @Test
    void whenStatusManagerIsNull_isErrorFreeThrowsNullPointerException() {
        // Create an instance with a null StatusManager (no spy – we want the real method)
        StatusUtil utilWithNullSm = new StatusUtil((StatusManager) null);
        assertThrows(NullPointerException.class, () -> utilWithNullSm.isErrorFree(0L), "Expected NullPointerException when StatusManager is null");
    }
}
