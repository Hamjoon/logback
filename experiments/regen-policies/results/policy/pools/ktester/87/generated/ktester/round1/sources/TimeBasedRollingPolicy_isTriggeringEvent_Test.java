package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_isTriggeringEvent_Test {

    /**
     * The policy under test.
     */
    private TimeBasedRollingPolicy<Object> rollingPolicy;

    /**
     * Mocked collaborator that performs the actual triggering logic.
     */
    @Mock
    private TimeBasedFileNamingAndTriggeringPolicy<Object> mockNamingPolicy;

    /**
     * A dummy file used as the active log file argument.
     */
    private File dummyFile;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid state leakage.
        rollingPolicy = new TimeBasedRollingPolicy<>();
        // Inject the mocked naming/triggering policy.
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingPolicy);
        // Initialise a simple File instance – the actual path is irrelevant
        // because the mock does not inspect it.
        dummyFile = new File("dummy.log");
    }

    private static Stream<Arguments> delegationProvider() {
        return Stream.of(// true case
        Arguments.of(new File("/tmp/log.txt"), "someEvent", true), // false case
        Arguments.of(new File("/tmp/other.log"), "anotherEvent", false));
    }

    @Test
    void whenUnderlyingPolicyReturnsTrue_isTriggeringEventReturnsTrue() {
        // GIVEN
        Object dummyEvent = new Object();
        when(mockNamingPolicy.isTriggeringEvent(dummyFile, dummyEvent)).thenReturn(true);
        // WHEN
        boolean result = rollingPolicy.isTriggeringEvent(dummyFile, dummyEvent);
        // THEN
        assertTrue(result, "Expected isTriggeringEvent to return true when the underlying policy returns true");
        verify(mockNamingPolicy, times(1)).isTriggeringEvent(dummyFile, dummyEvent);
    }

    @Test
    void whenUnderlyingPolicyReturnsFalse_isTriggeringEventReturnsFalse() {
        // GIVEN
        Object dummyEvent = new Object();
        when(mockNamingPolicy.isTriggeringEvent(dummyFile, dummyEvent)).thenReturn(false);
        // WHEN
        boolean result = rollingPolicy.isTriggeringEvent(dummyFile, dummyEvent);
        // THEN
        assertFalse(result, "Expected isTriggeringEvent to return false when the underlying policy returns false");
        verify(mockNamingPolicy, times(1)).isTriggeringEvent(dummyFile, dummyEvent);
    }

    @Test
    void delegatesExactlyTheSameArgumentsToTimeBasedFileNamingAndTriggeringPolicy() {
        // GIVEN
        Object dummyEvent = new Object();
        when(mockNamingPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(true);
        // WHEN
        rollingPolicy.isTriggeringEvent(dummyFile, dummyEvent);
        // THEN
        // Verify that the mock received *exactly* the same File and event instances.
        verify(mockNamingPolicy, times(1)).isTriggeringEvent(same(dummyFile), same(dummyEvent));
    }

    /**
     * Parameterized test that verifies the method returns exactly what the
     * underlying {@link TimeBasedFileNamingAndTriggeringPolicy} returns.
     */
    @ParameterizedTest(name = "[{index}] underlying returns {2}")
    @MethodSource("delegationProvider")
    void isTriggeringEvent_delegatesAndReturnsCorrectValue(File activeFile, Object event, boolean underlyingResult) {
        // GIVEN – mock behaviour
        when(mockNamingPolicy.isTriggeringEvent(activeFile, event)).thenReturn(underlyingResult);
        // WHEN
        boolean result = rollingPolicy.isTriggeringEvent(activeFile, event);
        // THEN
        assertEquals(underlyingResult, result, "The result should match the underlying policy's return value");
        verify(mockNamingPolicy, times(1)).isTriggeringEvent(activeFile, event);
    }

    @Test
    void whenPolicyNotSet_thenIsTriggeringEventThrowsNullPointerException() {
        // GIVEN – a fresh policy without a naming policy
        TimeBasedRollingPolicy<Object> policyWithoutNaming = new TimeBasedRollingPolicy<>();
        File file = new File("/tmp/log.txt");
        Object event = "event";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> policyWithoutNaming.isTriggeringEvent(file, event), "Calling isTriggeringEvent without a configured TimeBasedFileNamingAndTriggeringPolicy should throw NPE");
    }

    @Test
    void whenActiveFileIsNull_thenIsTriggeringEventThrowsNullPointerException() {
        // GIVEN – mock configured to throw NPE when file argument is null
        doThrow(new NullPointerException("activeFile is null")).when(mockNamingPolicy).isTriggeringEvent(isNull(), any());
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> rollingPolicy.isTriggeringEvent(null, "event"), "Passing a null activeFile should result in NullPointerException");
    }

    @Test
    void whenEventIsNull_thenIsTriggeringEventThrowsNullPointerException() {
        // GIVEN – mock configured to throw NPE when event argument is null
        doThrow(new NullPointerException("event is null")).when(mockNamingPolicy).isTriggeringEvent(any(File.class), isNull());
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> rollingPolicy.isTriggeringEvent(dummyFile, null), "Passing a null event should result in NullPointerException");
    }
}
