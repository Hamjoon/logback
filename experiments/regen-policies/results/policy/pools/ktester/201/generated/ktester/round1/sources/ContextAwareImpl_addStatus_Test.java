package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_addStatus_Test {

    /**
     * Mocks **
     */
    @Mock
    Context mockContext;

    @Mock
    StatusManager mockStatusManager;

    @Mock
    Status mockStatus;

    /**
     * Subject under test **
     */
    ContextAwareImpl contextAware;

    /**
     * Helpers for capturing System.out **
     */
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();

    private PrintStream originalOut;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve original System.out and redirect it to a buffer
        originalOut = System.out;
        System.setOut(new PrintStream(outContent));
        // By default, the ContextAwareImpl will be created with a non‑null context.
        // Individual tests can replace it with a different instance if required.
        contextAware = new ContextAwareImpl(mockContext, new Object());
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore original System.out
        System.setOut(originalOut);
        outContent.reset();
        // Reset mocks to avoid cross‑test interference
        reset(mockContext, mockStatusManager, mockStatus);
    }

    private static Stream<Arguments> multipleStatusProvider() {
        // Two different mock Status objects
        Status status1 = mock(Status.class);
        Status status2 = mock(Status.class);
        // Cast to Object to avoid varargs warning
        return Stream.of(Arguments.of((Object) new Status[] { status1 }), Arguments.of((Object) new Status[] { status1, status2 }));
    }

    @Test
    void addStatus_whenContextIsNull_printsWarningAndDoesNothing() {
        // Arrange: create an instance with a null context
        ContextAwareImpl caWithNullContext = new ContextAwareImpl(null, new Object());
        // Act
        caWithNullContext.addStatus(mockStatus);
        // Assert – warning message is printed exactly once
        String output = outContent.toString().trim();
        assertTrue(output.contains("LOGBACK: No context given for"), "Expected warning about missing context, got: " + output);
        // No interaction with the status (or any status manager) should happen
        verifyNoInteractions(mockStatus);
    }

    @Test
    void addStatus_whenStatusManagerIsPresent_delegatesToStatusManager() {
        // Arrange
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Act
        contextAware.addStatus(mockStatus);
        // Assert – the status manager receives exactly one add(...) call
        verify(mockStatusManager, times(1)).add(mockStatus);
        // No other interactions
        verifyNoMoreInteractions(mockStatusManager);
    }

    @Test
    void addStatus_whenStatusManagerIsNull_doesNotThrowOrInteract() {
        // Arrange
        when(mockContext.getStatusManager()).thenReturn(null);
        // Act & Assert – method should complete without exception
        assertDoesNotThrow(() -> contextAware.addStatus(mockStatus));
        // Verify that no call to add(...) was attempted
        verify(mockContext, times(1)).getStatusManager();
        verifyNoInteractions(mockStatusManager);
    }

    @Test
    void addStatus_whenContextIsNull_firstCall_printsWarningAndDoesNothing() {
        // Arrange: instance with null context
        ContextAwareImpl ca = new ContextAwareImpl(null, new Object());
        // Act
        ca.addStatus(mockStatus);
        // Assert – warning printed exactly once
        String output = outContent.toString().trim();
        assertTrue(output.contains("LOGBACK: No context given for"), "Expected warning about missing context, got: " + output);
        // No interaction with any status manager or status
        verifyNoInteractions(mockStatus);
    }

    @Test
    void addStatus_whenContextIsNull_secondCall_suppressesWarning() {
        // Arrange
        ContextAwareImpl ca = new ContextAwareImpl(null, new Object());
        // First call – prints warning
        ca.addStatus(mockStatus);
        // clear buffer for second call
        outContent.reset();
        // Act – second invocation
        ca.addStatus(mockStatus);
        // Assert – no output on second call
        assertEquals("", outContent.toString(), "No warning should be printed on subsequent calls when context is null");
        // Still no interactions with mocks
        verifyNoInteractions(mockStatus);
    }

    @Test
    void addStatus_whenStatusManagerIsPresent_delegatesOnce() {
        // Arrange
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Act
        contextAware.addStatus(mockStatus);
        // Assert – status manager receives exactly one add(...)
        verify(mockStatusManager, times(1)).add(mockStatus);
        verifyNoMoreInteractions(mockStatusManager);
    }

    @ParameterizedTest
    @MethodSource("multipleStatusProvider")
    void addStatus_multipleCalls_delegatesEachStatus(Status[] statuses) {
        // Arrange
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Act – invoke addStatus for each status in order
        for (Status s : statuses) {
            contextAware.addStatus(s);
        }
        // Assert – verify order and count
        InOrder inOrder = inOrder(mockStatusManager);
        for (Status s : statuses) {
            inOrder.verify(mockStatusManager).add(s);
        }
        verifyNoMoreInteractions(mockStatusManager);
    }

    @Test
    void addStatus_whenStatusManagerIsNull_completesSilently() {
        // Arrange
        when(mockContext.getStatusManager()).thenReturn(null);
        // Act & Assert – should not throw
        assertDoesNotThrow(() -> contextAware.addStatus(mockStatus));
        // Verify that getStatusManager() was queried but no add(...) happened
        verify(mockContext, times(1)).getStatusManager();
        verifyNoInteractions(mockStatusManager);
    }

    @Test
    void addStatus_whenStatusIsNull_forwardsNullToManager() {
        // Arrange
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Act
        contextAware.addStatus(null);
        // Assert – manager receives a single call with null argument
        verify(mockStatusManager, times(1)).add((Status) null);
        verifyNoMoreInteractions(mockStatusManager);
    }

    @Test
    void addStatus_contextSetAfterWarning_firstCallPrintsWarningSecondDelegates() {
        // Arrange: start with null context
        ContextAwareImpl ca = new ContextAwareImpl(null, new Object());
        // First call – warning should be printed
        ca.addStatus(mockStatus);
        String firstOutput = outContent.toString().trim();
        assertTrue(firstOutput.contains("LOGBACK: No context given for"), "First call should emit warning");
        // Reset output capture for the second call
        outContent.reset();
        // Set a proper context that returns a status manager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        ca.setContext(mockContext);
        // Act – second call after context is set
        ca.addStatus(mockStatus);
        // Assert – no warning printed this time
        assertEquals("", outContent.toString(), "No warning should be printed after a valid context has been set");
        // Verify delegation to status manager
        verify(mockStatusManager, times(1)).add(mockStatus);
        verifyNoMoreInteractions(mockStatusManager);
    }

    @Test
    void addStatus_whenStatusManagerThrows_propagatesException() {
        // Arrange – make getStatusManager() throw IllegalStateException
        when(mockContext.getStatusManager()).thenThrow(new IllegalStateException("boom"));
        // Act & Assert – exception should propagate
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> contextAware.addStatus(mockStatus));
        assertEquals("boom", ex.getMessage());
        // Ensure no interaction with mockStatusManager (it was never retrieved)
        verifyNoInteractions(mockStatusManager);
    }
}
