package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatusUtil_isWarningOrErrorFree_Test {

    @Mock
    StatusManager // dependency of StatusUtil
    mockStatusManager;

    // the real instance we will spy
    StatusUtil realStatusUtil;

    // spy to stub getHighestLevel
    StatusUtil spyStatusUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real StatusUtil with the mocked StatusManager
        realStatusUtil = new StatusUtil(mockStatusManager);
        // Spy the real instance so we can stub getHighestLevel while keeping
        // other behaviour intact
        spyStatusUtil = Mockito.spy(realStatusUtil);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions after each test to avoid cross‑test contamination
        clearInvocations(mockStatusManager);
        clearInvocations(spyStatusUtil);
    }

    /**
     * Supplies the data for {@link #whenThresholdProvided_thenResultMatchesExpected}.
     *
     * <p>The mapping follows the natural‑language description of each case:
     * <ul>
     *   <li>INFO (or any level lower than WARN) → {@code true}</li>
     *   <li>WARN or higher → {@code false}</li>
     * </ul>
     * </p>
     */
    private static Stream<Arguments> provideThresholdsAndExpectedResults() {
        return Stream.of(// No status entries → level below WARN (use INFO)
        Arguments.of(0L, Status.INFO, true), // Highest level exactly WARN → should be false
        Arguments.of(1000L, Status.WARN, false), // An ERROR appears after the threshold → false
        Arguments.of(5000L, Status.ERROR, false), // Negative threshold, but no WARN/ERROR present → true
        Arguments.of(-1L, Status.INFO, true), // Long.MAX_VALUE with no matching statuses → true
        Arguments.of(Long.MAX_VALUE, Status.INFO, true), // WARN before threshold, INFO after → only INFO considered → true
        Arguments.of(2000L, Status.INFO, true), // ERROR exactly at threshold → false
        Arguments.of(3000L, Status.ERROR, false), // Only DEBUG (or any level < WARN) after threshold → true
        // DEBUG is not guaranteed to exist in all Logback versions, so we reuse INFO.
        Arguments.of(4000L, Status.INFO, true), // Negative threshold where a WARN exists → false
        Arguments.of(-100L, Status.WARN, false), // ERROR at Long.MAX_VALUE-1 (included) → false
        Arguments.of(Long.MAX_VALUE - 1, Status.ERROR, false));
    }

    @Test
    void whenHighestLevelIsInfo_thenIsWarningOrErrorFreeReturnsTrue() {
        // given
        long anyThreshold = 0L;
        // stub the method that computes the highest level to return INFO (which is lower than WARN)
        when(spyStatusUtil.getHighestLevel(anyThreshold)).thenReturn(Status.INFO);
        // when
        boolean result = spyStatusUtil.isWarningOrErrorFree(anyThreshold);
        // then
        assertTrue(result, "Expected true when highest level is INFO (no WARN/ERROR present)");
        // verify that getHighestLevel was indeed called
        verify(spyStatusUtil).getHighestLevel(anyThreshold);
    }

    @Test
    void whenHighestLevelIsWarn_thenIsWarningOrErrorFreeReturnsFalse() {
        // given
        long anyThreshold = 0L;
        // stub to return WARN – the boundary condition where the method should return false
        when(spyStatusUtil.getHighestLevel(anyThreshold)).thenReturn(Status.WARN);
        // when
        boolean result = spyStatusUtil.isWarningOrErrorFree(anyThreshold);
        // then
        assertFalse(result, "Expected false when highest level is WARN");
        verify(spyStatusUtil).getHighestLevel(anyThreshold);
    }

    @Test
    void whenHighestLevelIsError_thenIsWarningOrErrorFreeReturnsFalse() {
        // given
        long anyThreshold = 0L;
        // stub to return ERROR – definitely not warning/error free
        when(spyStatusUtil.getHighestLevel(anyThreshold)).thenReturn(Status.ERROR);
        // when
        boolean result = spyStatusUtil.isWarningOrErrorFree(anyThreshold);
        // then
        assertFalse(result, "Expected false when highest level is ERROR");
        verify(spyStatusUtil).getHighestLevel(anyThreshold);
    }

    /**
     * Parameterized test covering the exhaustive list of thresholds described
     * in the JSON test specification.  For each threshold we stub
     * {@code getHighestLevel} to return a concrete {@link Status} level and
     * assert the boolean outcome of {@code isWarningOrErrorFree}.
     */
    @ParameterizedTest(name = "threshold={0} → stubbedLevel={1} → expected={2}")
    @MethodSource("provideThresholdsAndExpectedResults")
    void whenThresholdProvided_thenResultMatchesExpected(long threshold, int stubbedLevel, boolean expected) {
        // Arrange – make the spy return the desired level for the given threshold
        when(spyStatusUtil.getHighestLevel(threshold)).thenReturn(stubbedLevel);
        // Act – invoke the method under test
        boolean actual = spyStatusUtil.isWarningOrErrorFree(threshold);
        // Assert – the result must match the expectation
        assertEquals(expected, actual, () -> String.format("Unexpected result for threshold %d (stubbed level %d)", threshold, stubbedLevel));
        // Verify that the delegated method was indeed called
        verify(spyStatusUtil).getHighestLevel(threshold);
    }

    /**
     * Verifies that constructing {@link StatusUtil} without a {@link StatusManager}
     * leads to a {@link NullPointerException} when {@code isWarningOrErrorFree}
     * attempts to delegate to {@code getHighestLevel}.
     */
    @Test
    void whenStatusManagerIsNull_thenIsWarningOrErrorFreeThrowsNPE() {
        // Arrange – create an instance with a null manager (cast to avoid ambiguity)
        StatusUtil utilWithoutManager = new StatusUtil((StatusManager) null);
        // Act & Assert – the call must throw NPE
        assertThrows(NullPointerException.class, () -> utilWithoutManager.isWarningOrErrorFree(0L), "Expected NullPointerException when StatusManager is null");
    }
}
