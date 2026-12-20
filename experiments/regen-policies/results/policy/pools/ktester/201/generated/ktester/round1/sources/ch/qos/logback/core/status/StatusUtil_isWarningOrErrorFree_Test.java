package ch.qos.logback.core.status;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Context;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StatusUtil_isWarningOrErrorFree_Test {

    @Mock
    StatusManager // injected by Mockito
    mockStatusManager;

    // real instance created with the mock
    StatusUtil statusUtil;

    // spy used to stub getHighestLevel
    StatusUtil spyUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real StatusUtil that delegates to the mocked StatusManager
        statusUtil = new StatusUtil(mockStatusManager);
        // Spy the instance so we can stub the protected method getHighestLevel(...)
        spyUtil = Mockito.spy(statusUtil);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep each test isolated
        reset(mockStatusManager);
        clearInvocations(spyUtil);
    }

    /**
     * Provides test data derived from the JSON specification.
     *
     * Each argument consists of:
     * <ul>
     *   <li>threshold – the value passed to {@code isWarningOrErrorFree}</li>
     *   <li>stubbedLevel – the value that {@code getHighestLevel(threshold)} should return</li>
     *   <li>expectedResult – the boolean we expect from the method under test</li>
     *   <li>description – a short explanation used in the test name</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> warningOrErrorFreeProvider() {
        return Stream.of(// No recorded statuses (or all below WARN) → highest = INFO → true
        org.junit.jupiter.params.provider.Arguments.of(0L, Status.INFO, true, "no recorded statuses, highest level INFO"), // Highest exactly WARN → false
        org.junit.jupiter.params.provider.Arguments.of(1000L, Status.WARN, false, "highest level WARN"), // Highest ERROR → false
        org.junit.jupiter.params.provider.Arguments.of(5000L, Status.ERROR, false, "highest level ERROR"), // Negative threshold, treat as no window → simulate -1 (no status) → true
        org.junit.jupiter.params.provider.Arguments.of(-1L, -1, true, "negative threshold, no statuses considered"), // Long.MAX_VALUE, assume at least a WARN exists → false
        org.junit.jupiter.params.provider.Arguments.of(Long.MAX_VALUE, Status.WARN, false, "max long threshold with WARN present"));
    }

    @Test
    void whenHighestLevelIsInfo_thenIsWarningOrErrorFreeReturnsTrue() {
        // GIVEN – the highest recorded level is INFO (which is lower than WARN)
        doReturn(Status.INFO).when(spyUtil).getHighestLevel(anyLong());
        // WHEN
        boolean result = spyUtil.isWarningOrErrorFree(123L);
        // THEN
        assertTrue(result, "Expected true when highest level is INFO");
    }

    @Test
    void whenHighestLevelIsWarn_thenIsWarningOrErrorFreeReturnsFalse() {
        // GIVEN – the highest recorded level is WARN (equal to the threshold used in the method)
        doReturn(Status.WARN).when(spyUtil).getHighestLevel(anyLong());
        // WHEN
        boolean result = spyUtil.isWarningOrErrorFree(0L);
        // THEN
        assertFalse(result, "Expected false when highest level is WARN");
    }

    @Test
    void whenHighestLevelIsError_thenIsWarningOrErrorFreeReturnsFalse() {
        // GIVEN – the highest recorded level is ERROR (higher than WARN)
        doReturn(Status.ERROR).when(spyUtil).getHighestLevel(anyLong());
        // WHEN
        boolean result = spyUtil.isWarningOrErrorFree(Long.MAX_VALUE);
        // THEN
        assertFalse(result, "Expected false when highest level is ERROR");
    }

    @Test
    void whenNoStatusRecorded_getHighestLevelReturnsMinusOne_thenIsWarningOrErrorFreeReturnsTrue() {
        // GIVEN – simulate the situation where the manager has no statuses.
        // The real implementation returns -1 in this case; we mimic that.
        doReturn(-1).when(spyUtil).getHighestLevel(anyLong());
        // WHEN
        boolean result = spyUtil.isWarningOrErrorFree(0L);
        // THEN
        assertTrue(result, "Expected true when no statuses are recorded (highest level = -1)");
    }

    @ParameterizedTest(name = "threshold={0}, stubLevel={1} ⇒ expected={2} ({3})")
    @MethodSource("warningOrErrorFreeProvider")
    void parameterized_isWarningOrErrorFree(long threshold, int stubLevel, boolean expectedResult, String description) {
        // GIVEN – stub getHighestLevel to return the level appropriate for this case
        doReturn(stubLevel).when(spyUtil).getHighestLevel(threshold);
        // WHEN
        boolean actual = spyUtil.isWarningOrErrorFree(threshold);
        // THEN
        assertEquals(expectedResult, actual, () -> String.format("Failed for case: %s (threshold=%d, stubLevel=%d)", description, threshold, stubLevel));
    }
}
