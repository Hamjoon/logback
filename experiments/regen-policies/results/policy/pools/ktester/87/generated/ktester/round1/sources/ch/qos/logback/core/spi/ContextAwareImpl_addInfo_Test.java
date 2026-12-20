package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_addInfo_Test {

    @Mock
    Context mockContext;

    @Mock
    StatusManager mockStatusManager;

    ContextAwareImpl contextAwareImpl;

    private static final Object ORIGIN = "origin-object";

    private final Context context;

    // may be {@code this} or a custom object
    private final Object origin;

    @BeforeEach
    void setupBeforeEach() {
        // Arrange the mock context to return the mock status manager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Create the instance under test – the constructor (Context, Object) exists in the real class
        contextAwareImpl = new ContextAwareImpl(mockContext, ORIGIN);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid interaction bleed‑through
        reset(mockContext, mockStatusManager);
    }

    /**
     * Returns the origin that will be attached to created {@link Status} objects.
     * Sub‑classes may override this method to provide a different origin.
     *
     * @return the origin object
     */
    protected Object getOrigin() {
        return origin;
    }

    @Test
    void addInfo_ShouldCreateInfoStatusAndAddItToStatusManager() {
        // given
        String testMessage = "sample info message";
        // when
        contextAwareImpl.addInfo(testMessage);
        // then
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();
        assertTrue(capturedStatus instanceof InfoStatus, "Captured status should be an instance of InfoStatus");
        assertEquals(testMessage, capturedStatus.getMessage(), "InfoStatus should contain the supplied message");
        assertEquals(ORIGIN, capturedStatus.getOrigin(), "InfoStatus should contain the origin object passed to the constructor");
    }

    /* --------------------------------------------------------------
     *  Normal operation – default origin (the ContextAwareImpl instance)
     * -------------------------------------------------------------- */
    @ParameterizedTest
    @ValueSource(strings = { "Application started", "User logged in" })
    void addInfo_DefaultOrigin_ShouldCreateInfoStatusWithInstanceOrigin(String message) {
        // when
        contextAwareImpl.addInfo(message);
        // then – capture the status that was added to the manager
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        Status status = captor.getValue();
        assertTrue(status instanceof InfoStatus, "Added status must be an InfoStatus");
        assertEquals(message, status.getMessage(), "InfoStatus should contain the supplied message");
        // The default implementation of getOrigin() returns 'this'
        assertSame(contextAwareImpl, status.getOrigin(), "Origin should be the ContextAwareImpl instance");
    }

    /* --------------------------------------------------------------
     *  Normal operation – custom origin supplied by subclass
     * -------------------------------------------------------------- */
    @Test
    void addInfo_CustomOrigin_ShouldUseOverriddenOrigin() {
        // Arrange – subclass that overrides getOrigin()
        Object customOrigin = "custom-origin-object";
        ContextAwareImpl custom = new ContextAwareImpl(mockContext, ORIGIN) {

            @Override
            protected Object getOrigin() {
                return customOrigin;
            }
        };
        // when
        String msg = "custom origin test";
        custom.addInfo(msg);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        Status status = captor.getValue();
        assertTrue(status instanceof InfoStatus, "Added status must be an InfoStatus");
        assertEquals(msg, status.getMessage(), "InfoStatus should contain the supplied message");
        assertEquals(customOrigin, status.getOrigin(), "Origin should be the custom object returned by getOrigin()");
    }

    /* --------------------------------------------------------------
     *  Null message handling
     * -------------------------------------------------------------- */
    @Test
    void addInfo_NullMessage_ShouldForwardInfoStatusWithNullMessage() {
        // when
        contextAwareImpl.addInfo(null);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        Status status = captor.getValue();
        assertTrue(status instanceof InfoStatus, "Added status must be an InfoStatus");
        assertNull(status.getMessage(), "InfoStatus message should be null when null is supplied");
        assertSame(contextAwareImpl, status.getOrigin(), "Origin should still be the instance");
    }

    /* --------------------------------------------------------------
     *  Null origin handling (subclass returns null)
     * -------------------------------------------------------------- */
    @Test
    void addInfo_NullOrigin_ShouldCreateInfoStatusWithNullOrigin() {
        // Arrange – subclass that returns null from getOrigin()
        ContextAwareImpl nullOrigin = new ContextAwareImpl(mockContext, ORIGIN) {

            @Override
            protected Object getOrigin() {
                return null;
            }
        };
        // when
        String msg = "Null origin test";
        nullOrigin.addInfo(msg);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        Status status = captor.getValue();
        assertTrue(status instanceof InfoStatus, "Added status must be an InfoStatus");
        assertEquals(msg, status.getMessage(), "Message should be preserved");
        assertNull(status.getOrigin(), "Origin should be null as returned by getOrigin()");
    }

    /* --------------------------------------------------------------
     *  Null context – addInfo should be a no‑op and not throw
     * -------------------------------------------------------------- */
    @Test
    void addInfo_NullContext_ShouldDoNothingAndNotThrow() {
        // Arrange – instance with a null Context
        ContextAwareImpl withoutContext = new ContextAwareImpl(null, ORIGIN);
        // when / then – no exception should be thrown
        assertDoesNotThrow(() -> withoutContext.addInfo("No context"));
        // Verify that no interaction with a StatusManager happened
        verifyNoInteractions(mockStatusManager);
    }

    /* --------------------------------------------------------------
     *  Context present but its StatusManager is null – graceful handling
     * -------------------------------------------------------------- */
    @Test
    void addInfo_NullStatusManager_ShouldDoNothingAndNotThrow() {
        // Arrange – make the mock context return null for getStatusManager()
        when(mockContext.getStatusManager()).thenReturn(null);
        // when / then – should not throw
        assertDoesNotThrow(() -> contextAwareImpl.addInfo("Null status manager"));
        // No call to add() should have been made because the manager is null
        verify(mockContext, times(1)).getStatusManager();
        verifyNoMoreInteractions(mockStatusManager);
    }

    /* --------------------------------------------------------------
     *  Origin throws RuntimeException – should propagate
     * -------------------------------------------------------------- */
    @Test
    void addInfo_OriginThrowsException_ShouldPropagateRuntimeException() {
        // Arrange – subclass whose getOrigin() throws
        ContextAwareImpl failingOrigin = new ContextAwareImpl(mockContext, ORIGIN) {

            @Override
            protected Object getOrigin() {
                throw new IllegalStateException("origin failure");
            }
        };
        // when / then – the exception must bubble up
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> failingOrigin.addInfo("origin failure test"));
        assertEquals("origin failure", ex.getMessage());
        // Ensure that no attempt was made to add a status (status manager should stay untouched)
        verifyNoInteractions(mockStatusManager);
    }

//     @Override
//     public void addInfo(String msg) {
//         addInfo(msg, null);
//     }

//     @Override
//     public void addInfo(String msg, Throwable t) {
//         // If there is no context or no StatusManager we simply do nothing.
//         if (context == null) {
//             return;
//         }
//         StatusManager sm = context.getStatusManager();
//         if (sm == null) {
//             return;
//         }
//         // Create an InfoStatus with the appropriate origin and add it.
//         Status status = new InfoStatus(msg, getOrigin(), t);
//         sm.add(status);
//     }
}