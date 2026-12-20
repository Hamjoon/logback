package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_addError_Test {

    @Mock
    Context mockContext;

    @Mock
    StatusManager mockStatusManager;

    // the object that will be used as the origin for the ContextAwareImpl instance
    private Object origin;

    // instance under test
    private ContextAwareImpl contextAwareImpl;

    @BeforeEach
    void setupBeforeEach() {
        // any non‑null object works as a default origin
        origin = new Object();
        // make the context return the mocked StatusManager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // create the class under test with the default (non‑null) origin
        contextAwareImpl = new ContextAwareImpl(mockContext, origin);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions have occurred
        verifyNoMoreInteractions(mockContext, mockStatusManager);
    }

    /* --------------------------------------------------------------
     *  Null / empty / long message handling (parameterised)
     * -------------------------------------------------------------- */
    private static Stream<Arguments> messageProvider() {
        return Stream.of(Arguments.of(null, "null message"), Arguments.of("", "empty message"), Arguments.of("A".repeat(5_000), "long message"));
    }

    @Test
    void addError_ShouldCreateErrorStatusAndAddItToStatusManager() {
        // given
        String message = "sample error message";
        // when
        contextAwareImpl.addError(message);
        // then
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();
        assertTrue(capturedStatus instanceof ErrorStatus, "The status added to the manager should be an instance of ErrorStatus");
        assertEquals(message, capturedStatus.getMessage(), "The message of the captured ErrorStatus should match the input");
        assertEquals(origin, capturedStatus.getOrigin(), "The origin of the captured ErrorStatus should be the origin supplied to ContextAwareImpl");
    }

    /* --------------------------------------------------------------
     *  Null origin handling
     * -------------------------------------------------------------- */
    @Test
    void addError_NullOrigin_ShouldCreateErrorStatusWithNullOrigin() {
        // given – construct a ContextAwareImpl with a null origin
        ContextAwareImpl implWithNullOrigin = new ContextAwareImpl(mockContext, null);
        String msg = "Origin is null";
        // when
        implWithNullOrigin.addError(msg);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        Status status = captor.getValue();
        assertTrue(status instanceof ErrorStatus, "Status must be an ErrorStatus");
        assertEquals(msg, status.getMessage(), "Message must be preserved");
        assertNull(status.getOrigin(), "Origin should be null when ContextAwareImpl is constructed with null");
    }

    @ParameterizedTest(name = "addError with {1}")
    @MethodSource("messageProvider")
    void addError_VariousMessageInputs_ShouldCreateErrorStatus(String inputMsg, String description) {
        // given – the default instance (non‑null origin) is already prepared
        // when
        contextAwareImpl.addError(inputMsg);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        Status status = captor.getValue();
        assertTrue(status instanceof ErrorStatus, "Status must be an ErrorStatus");
        assertEquals(inputMsg, status.getMessage(), "The message stored in ErrorStatus must match the supplied value (" + description + ")");
        assertEquals(origin, status.getOrigin(), "Origin must be the one supplied to the constructor");
    }

    /* --------------------------------------------------------------
     *  Status manager forwarding – already covered by the first test,
     *  but we keep a focused version for clarity.
     * -------------------------------------------------------------- */
    @Test
    void addError_ShouldDelegateToStatusManagerExactlyOnce() {
        // given
        String msg = "Database connection failed";
        // when
        contextAwareImpl.addError(msg);
        // then
        verify(mockStatusManager, times(1)).add(any(ErrorStatus.class));
    }

    /* --------------------------------------------------------------
     *  Context without a StatusManager (null return from getStatusManager())
     * -------------------------------------------------------------- */
    @Test
    void addError_ContextWithoutStatusManager_ShouldDoNothingAndNotThrow() {
        // given – make the context return null for its StatusManager
        when(mockContext.getStatusManager()).thenReturn(null);
        // re‑create the instance so it picks up the new behaviour
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, origin);
        String msg = "No manager";
        // when – we expect no exception
        assertDoesNotThrow(() -> impl.addError(msg));
        // then – because the manager is null, there must be no interaction
        // the call itself
        verify(mockContext).getStatusManager();
        verifyNoInteractions(mockStatusManager);
    }
}