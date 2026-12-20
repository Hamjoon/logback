import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_addError_2_Test {

    @Mock
    Context mockContext;

    @Mock
    StatusManager mockStatusManager;

    // The object that will act as the “origin” for the ContextAwareImpl instance
    private Object origin;

    // Instance under test
//     private ContextAwareImpl contextAwareImpl;

    /**
     * Sub‑class that overrides {@code getOrigin()} to return a custom value.
     */
//     class CustomOriginContextAware extends ContextAwareImpl {

        CustomOriginContextAware(Context ctx, Object origin) {
            super(ctx, origin);
        }

//         @Override
//         protected Object getOrigin() {
//             return "myOrigin";
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // any non‑null object works as the origin
        origin = new Object();
        // By default the mock context returns a mock status manager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Create the instance under test using the public constructor that accepts a Context and an origin
//         contextAwareImpl = new ContextAwareImpl(mockContext, origin);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid interaction bleed‑through
        reset(mockContext, mockStatusManager);
    }

    // -------------------------------------------------------------------------
    private static Stream<Arguments> nullCombinationProvider() {
        return Stream.of(Arguments.of(null, new RuntimeException("boom")), Arguments.of("Only message", null), Arguments.of(null, null));
    }

    @Test
    void addError_shouldCreateErrorStatusAndAddItToStatusManager() {
        // GIVEN
        String expectedMessage = "test error message";
        Throwable expectedThrowable = new IllegalArgumentException("illegal argument");
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        // WHEN
        contextAwareImpl.addError(expectedMessage, expectedThrowable);
        // THEN
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();
        assertTrue(capturedStatus instanceof ErrorStatus, "Captured status should be an instance of ErrorStatus");
        ErrorStatus errorStatus = (ErrorStatus) capturedStatus;
        assertEquals(expectedMessage, errorStatus.getMessage(), "ErrorStatus message should match the supplied message");
        assertEquals(expectedThrowable, errorStatus.getThrowable(), "ErrorStatus throwable should be the same as the supplied throwable");
        assertEquals(origin, errorStatus.getOrigin(), "ErrorStatus origin should be the same object passed to the constructor");
    }

    // -------------------------------------------------------------------------
    @Test
    void addError_WithMessageAndThrowable_ShouldCreateErrorStatusAndAddItToStatusManager() {
        // GIVEN
        String expectedMessage = "Error occurred";
        RuntimeException expectedThrowable = new RuntimeException("boom");
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        // WHEN
        contextAwareImpl.addError(expectedMessage, expectedThrowable);
        // THEN
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertTrue(captured instanceof ErrorStatus, "Captured status must be an ErrorStatus");
        ErrorStatus errorStatus = (ErrorStatus) captured;
        assertEquals(expectedMessage, errorStatus.getMessage(), "Message must match the supplied one");
        assertEquals(expectedThrowable, errorStatus.getThrowable(), "Throwable must be the same instance");
        assertEquals(origin, errorStatus.getOrigin(), "Origin must be the object supplied to the constructor");
    }

    // -------------------------------------------------------------------------
    @Test
    void addError_WithNullMessage_ShouldPassNullMessageToErrorStatus() {
        // GIVEN
        String message = null;
        IllegalArgumentException ex = new IllegalArgumentException("bad arg");
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        // WHEN
        contextAwareImpl.addError(message, ex);
        // THEN
        verify(mockStatusManager, times(1)).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof ErrorStatus);
        ErrorStatus errorStatus = (ErrorStatus) captured;
        assertNull(errorStatus.getMessage(), "Message should be null");
        assertEquals(ex, errorStatus.getThrowable(), "Throwable should be preserved");
        assertEquals(origin, errorStatus.getOrigin());
    }

    // -------------------------------------------------------------------------
    @Test
    void addError_WithNullThrowable_ShouldCreateErrorStatusWithNullThrowable() {
        // GIVEN
        String message = "Only a message";
        Throwable ex = null;
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        // WHEN
        contextAwareImpl.addError(message, ex);
        // THEN
        verify(mockStatusManager, times(1)).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof ErrorStatus);
        ErrorStatus errorStatus = (ErrorStatus) captured;
        assertEquals(message, errorStatus.getMessage());
        assertNull(errorStatus.getThrowable(), "Throwable should be null");
        assertEquals(origin, errorStatus.getOrigin());
    }

    // -------------------------------------------------------------------------
    @Test
    void addError_WithNullMessageAndThrowable_ShouldCreateErrorStatusWithBothNull() {
        // GIVEN
        String message = null;
        Throwable ex = null;
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        // WHEN
        contextAwareImpl.addError(message, ex);
        // THEN
        verify(mockStatusManager, times(1)).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof ErrorStatus);
        ErrorStatus errorStatus = (ErrorStatus) captured;
        assertNull(errorStatus.getMessage());
        assertNull(errorStatus.getThrowable());
        assertEquals(origin, errorStatus.getOrigin());
    }

    // -------------------------------------------------------------------------
    @Test
    void addError_WhenStatusManagerIsNull_ShouldNotThrowAndDoNothing() {
        // GIVEN
        when(mockContext.getStatusManager()).thenReturn(null);
        String msg = "No manager";
        IllegalStateException ex = new IllegalStateException();
        // WHEN / THEN – the call must not throw any exception
        assertDoesNotThrow(() -> contextAwareImpl.addError(msg, ex));
        // Verify that we queried the context for the manager exactly once
        verify(mockContext, times(1)).getStatusManager();
        // No interactions with mockStatusManager because it is not reachable
        verifyNoInteractions(mockStatusManager);
    }

    // -------------------------------------------------------------------------
//     @Test
//     void addError_OriginVerification_ShouldUseOverriddenOrigin() {
//         // GIVEN
//         ContextAwareImpl custom = new CustomOriginContextAware(mockContext, origin);
//         String msg = "Check origin";
//         Exception ex = new Exception();
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         // WHEN
//         custom.addError(msg, ex);
//         // THEN
//         verify(mockStatusManager, times(1)).add(captor.capture());
//         Status captured = captor.getValue();
//         assertTrue(captured instanceof ErrorStatus);
//         ErrorStatus errorStatus = (ErrorStatus) captured;
//         assertEquals("myOrigin", errorStatus.getOrigin(), "Origin must be the overridden value");
//     }

    // -------------------------------------------------------------------------
    @Test
    void addError_WithLongMessage_ShouldPreserveFullMessage() {
        // GIVEN
        String longMessage = "A very long message " + ".........................................................................................................";
        Exception ex = new Exception();
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        // WHEN
        contextAwareImpl.addError(longMessage, ex);
        // THEN
        verify(mockStatusManager, times(1)).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof ErrorStatus);
        ErrorStatus errorStatus = (ErrorStatus) captured;
        assertEquals(longMessage, errorStatus.getMessage(), "Long message must be unchanged");
        assertEquals(ex, errorStatus.getThrowable());
    }

    // -------------------------------------------------------------------------
    @Test
    void addError_WithCustomContextAndStatusManager_ShouldAddToThatManager() {
        // GIVEN
        StatusManager customManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(customManager);
        String msg = "Context test";
        NullPointerException ex = new NullPointerException();
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        // WHEN
        contextAwareImpl.addError(msg, ex);
        // THEN
        verify(customManager, times(1)).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof ErrorStatus);
        ErrorStatus errorStatus = (ErrorStatus) captured;
        assertEquals(msg, errorStatus.getMessage());
        assertEquals(ex, errorStatus.getThrowable());
        assertEquals(origin, errorStatus.getOrigin());
    }

    @ParameterizedTest(name = "addError(msg={0}, ex={1}) – null handling")
    @MethodSource("nullCombinationProvider")
    void addError_NullCombinations_ShouldCreateErrorStatus(String msg, Throwable ex) {
        // GIVEN
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        // WHEN
        contextAwareImpl.addError(msg, ex);
        // THEN
        verify(mockStatusManager, times(1)).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof ErrorStatus);
        ErrorStatus errorStatus = (ErrorStatus) captured;
        assertEquals(msg, errorStatus.getMessage(), "Message should match the supplied value (including null)");
        assertEquals(ex, errorStatus.getThrowable(), "Throwable should match the supplied value (including null)");
        assertEquals(origin, errorStatus.getOrigin());
    }
}