package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.io.File;
import java.io.IOException;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_isTriggeringEvent_Test {

    // The policy under test
    private TimeBasedRollingPolicy<Object> rollingPolicy;

    // Mocked dependency that performs the actual triggering logic
    @Mock
    private TimeBasedFileNamingAndTriggeringPolicy<Object> mockNamingAndTriggeringPolicy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test and inject the mock
        rollingPolicy = new TimeBasedRollingPolicy<>();
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingAndTriggeringPolicy);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions occurred with the mock
        verifyNoMoreInteractions(mockNamingAndTriggeringPolicy);
    }

    @Test
    void whenDelegateReturnsTrue_isTriggeringEventReturnsTrue() {
        // GIVEN
        File file = new File("dummy.log");
        Object event = new Object();
        when(mockNamingAndTriggeringPolicy.isTriggeringEvent(file, event)).thenReturn(true);
        // WHEN
        boolean result = rollingPolicy.isTriggeringEvent(file, event);
        // THEN
        assertTrue(result, "Expected isTriggeringEvent to return true when delegate returns true");
        verify(mockNamingAndTriggeringPolicy, times(1)).isTriggeringEvent(file, event);
    }

    @Test
    void whenDelegateReturnsFalse_isTriggeringEventReturnsFalse() {
        // GIVEN
        File file = new File("dummy.log");
        Object event = new Object();
        when(mockNamingAndTriggeringPolicy.isTriggeringEvent(file, event)).thenReturn(false);
        // WHEN
        boolean result = rollingPolicy.isTriggeringEvent(file, event);
        // THEN
        assertFalse(result, "Expected isTriggeringEvent to return false when delegate returns false");
        verify(mockNamingAndTriggeringPolicy, times(1)).isTriggeringEvent(file, event);
    }

    @Test
    void delegatesExactlyTheSameParameters() {
        // GIVEN
        File file = new File("specific.log");
        Object event = new Object();
        when(mockNamingAndTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(true);
        // WHEN
        rollingPolicy.isTriggeringEvent(file, event);
        // THEN
        // Verify that the mock received the exact same instances we passed
        verify(mockNamingAndTriggeringPolicy, times(1)).isTriggeringEvent(file, event);
    }

    @Test
    @DisplayName("null TimeBasedFileNamingAndTriggeringPolicy → NullPointerException")
    void nullDelegateThrowsNPE() {
        // Remove the delegate (set to null) to simulate mis‑configuration.
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(null);
        File activeFile = new File("/tmp/active.log");
        Object event = new Object();
        assertThrows(NullPointerException.class, () -> rollingPolicy.isTriggeringEvent(activeFile, event), "Calling isTriggeringEvent with a null delegate should throw NPE");
    }

    @Test
    @DisplayName("null activeFile argument is forwarded to delegate")
    void nullActiveFileIsForwarded() {
        // Configure the mock to return false when called with a null file.
        when(mockNamingAndTriggeringPolicy.isTriggeringEvent(isNull(), any())).thenReturn(false);
        Object event = new Object();
        boolean result = rollingPolicy.isTriggeringEvent(null, event);
        assertFalse(result, "Expected false when delegate returns false for null activeFile");
        verify(mockNamingAndTriggeringPolicy, times(1)).isTriggeringEvent(null, event);
    }

    @Test
    @DisplayName("null event argument is forwarded to delegate")
    void nullEventIsForwarded() {
        File activeFile = new File("/tmp/active.log");
        // Configure the mock to return false when called with a null event.
        when(mockNamingAndTriggeringPolicy.isTriggeringEvent(any(File.class), isNull())).thenReturn(false);
        boolean result = rollingPolicy.isTriggeringEvent(activeFile, null);
        assertFalse(result, "Expected false when delegate returns false for null event");
        verify(mockNamingAndTriggeringPolicy, times(1)).isTriggeringEvent(activeFile, null);
    }

    @Test
    @DisplayName("delegate throws unchecked exception → propagated unchanged")
    void delegateThrowsUncheckedException() {
        File activeFile = new File("/tmp/active.log");
        Object event = new Object();
        when(mockNamingAndTriggeringPolicy.isTriggeringEvent(activeFile, event)).thenThrow(new IllegalStateException("boom"));
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> rollingPolicy.isTriggeringEvent(activeFile, event), "Unchecked exception from delegate must be propagated");
        assertEquals("boom", thrown.getMessage());
        verify(mockNamingAndTriggeringPolicy, times(1)).isTriggeringEvent(activeFile, event);
    }

    @Test
    @DisplayName("delegate throws RuntimeException wrapping IOException → cause is IOException")
    void delegateThrowsRuntimeWrappingCheckedException() {
        File activeFile = new File("/tmp/active.log");
        Object event = new Object();
        IOException ioException = new IOException("IO failure");
        RuntimeException wrapper = new RuntimeException(ioException);
        when(mockNamingAndTriggeringPolicy.isTriggeringEvent(activeFile, event)).thenThrow(wrapper);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> rollingPolicy.isTriggeringEvent(activeFile, event), "RuntimeException should be propagated");
        assertSame(ioException, thrown.getCause(), "The cause of the RuntimeException must be the original IOException");
        verify(mockNamingAndTriggeringPolicy, times(1)).isTriggeringEvent(activeFile, event);
    }

    @Test
    @DisplayName("delegate throws NullPointerException → propagated unchanged")
    void delegateThrowsNullPointerException() {
        File activeFile = new File("/tmp/active.log");
        Object event = new Object();
        when(mockNamingAndTriggeringPolicy.isTriggeringEvent(activeFile, event)).thenThrow(new NullPointerException("null inside delegate"));
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> rollingPolicy.isTriggeringEvent(activeFile, event), "NullPointerException from delegate must be propagated");
        assertEquals("null inside delegate", thrown.getMessage());
        verify(mockNamingAndTriggeringPolicy, times(1)).isTriggeringEvent(activeFile, event);
    }
}
