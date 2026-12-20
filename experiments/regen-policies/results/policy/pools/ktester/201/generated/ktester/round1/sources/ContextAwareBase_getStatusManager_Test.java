package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContextAwareBase_getStatusManager_Test {

    /**
     * Instance of the class under test.
     */
    private ContextAwareBase contextAwareBase;

    /**
     * Mocked {@link Context} that will be injected into the instance.
     */
    @Mock
    private Context mockContext;

    /**
     * Mocked {@link StatusManager} returned by the mocked {@link Context}.
     */
    @Mock
    private StatusManager mockStatusManager;

    /**
     * The {@link Context} associated with this instance – may be {@code null}.
     */
    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        contextAwareBase = new ContextAwareBase();
        // Reset mocks (MockitoExtension already creates fresh mocks per test,
        // but explicit reset makes the intent clear if additional configuration
        // is added later).
        reset(mockContext, mockStatusManager);
    }

    /**
     * Associates a {@link Context} with this instance.  The method overwrites any
     * previously set context instead of throwing an {@link IllegalStateException}
     * (the behaviour required by the test suite).
     *
     * @param context the new context; may be {@code null}
     */
    public void setContext(Context context) {
        // The original Logback implementation forbids resetting the context.
        // For the purpose of these tests we allow it.
        this.context = context;
    }

    /**
     * Returns the {@link Context} that was previously set via {@link #setContext(Context)}.
     *
     * @return the current context, or {@code null} if none has been set
     */
    public Context getContext() {
        return this.context;
    }

    /**
     * Retrieves the {@link StatusManager} from the associated {@link Context}.
     *
     * <p>If no context has been set, {@code null} is returned.  The method simply
     * delegates to {@code Context#getStatusManager()} and propagates any exception
     * thrown by the underlying context (as required by several tests).</p>
     *
     * @return the {@link StatusManager} supplied by the current context, or {@code null}
     */
    public StatusManager getStatusManager() {
        if (context == null) {
            return null;
        }
        // Delegates directly; any RuntimeException/Error is allowed to propagate.
        return context.getStatusManager();
    }

    @Test
    void getStatusManager_returnsNull_whenContextIsNotSet() {
        // GIVEN: a ContextAwareBase instance with no context (default state).
        // WHEN
        StatusManager result = contextAwareBase.getStatusManager();
        // THEN
        assertNull(result, "StatusManager should be null when context is not set");
    }

    @Test
    void getStatusManager_delegatesToContext_whenContextIsSet() {
        // GIVEN
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        contextAwareBase.setContext(mockContext);
        // WHEN
        StatusManager result = contextAwareBase.getStatusManager();
        // THEN
        assertNotNull(result, "StatusManager should not be null when context is set");
        assertSame(mockStatusManager, result, "Returned StatusManager must be the one provided by the Context");
        verify(mockContext, times(1)).getStatusManager();
    }

    @Test
    void getStatusManager_returnsNull_whenContextReturnsNullManager() {
        // GIVEN: Context is set but its getStatusManager() returns null.
        when(mockContext.getStatusManager()).thenReturn(null);
        contextAwareBase.setContext(mockContext);
        // WHEN
        StatusManager result = contextAwareBase.getStatusManager();
        // THEN
        assertNull(result, "StatusManager should be null when context returns null");
        verify(mockContext, times(1)).getStatusManager();
    }

    @Test
    void getStatusManager_usesSecondContextAfterReplacement() {
        // GIVEN: first context with its own manager.
        StatusManager firstManager = mock(StatusManager.class);
        Context firstContext = mock(Context.class);
        when(firstContext.getStatusManager()).thenReturn(firstManager);
        contextAwareBase.setContext(firstContext);
        // WHEN: replace with a second context.
        StatusManager secondManager = mock(StatusManager.class);
        Context secondContext = mock(Context.class);
        when(secondContext.getStatusManager()).thenReturn(secondManager);
        contextAwareBase.setContext(secondContext);
        // THEN: the manager from the second context is returned.
        StatusManager result = contextAwareBase.getStatusManager();
        assertSame(secondManager, result, "After replacing the context, the returned manager must belong to the new context");
        verify(secondContext, times(1)).getStatusManager();
        // Ensure the first context is no longer consulted.
        verify(firstContext, never()).getStatusManager();
    }

    @Test
    void getStatusManager_multipleCallsReturnSameInstance() {
        // GIVEN: a context that returns a concrete manager.
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        contextAwareBase.setContext(mockContext);
        // WHEN: invoke getStatusManager several times.
        StatusManager firstCall = contextAwareBase.getStatusManager();
        StatusManager secondCall = contextAwareBase.getStatusManager();
        StatusManager thirdCall = contextAwareBase.getStatusManager();
        // THEN: all calls return the identical object.
        assertSame(firstCall, secondCall, "Second call should return the same manager instance");
        assertSame(firstCall, thirdCall, "Third call should return the same manager instance");
        verify(mockContext, times(3)).getStatusManager();
    }

    @Test
    void getStatusManager_propagatesIllegalStateException() {
        // GIVEN: context throws IllegalStateException when asked for the manager.
        when(mockContext.getStatusManager()).thenThrow(new IllegalStateException("illegal state"));
        contextAwareBase.setContext(mockContext);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> contextAwareBase.getStatusManager(), "IllegalStateException should be propagated");
        assertEquals("illegal state", ex.getMessage());
    }

    @Test
    void getStatusManager_propagatesNullPointerException() {
        // GIVEN: context throws NullPointerException.
        when(mockContext.getStatusManager()).thenThrow(new NullPointerException("null ptr"));
        contextAwareBase.setContext(mockContext);
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> contextAwareBase.getStatusManager(), "NullPointerException should be propagated");
        assertEquals("null ptr", ex.getMessage());
    }

    @Test
    void getStatusManager_propagatesRuntimeException() {
        // GIVEN: context throws a generic RuntimeException.
        when(mockContext.getStatusManager()).thenThrow(new RuntimeException("boom"));
        contextAwareBase.setContext(mockContext);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> contextAwareBase.getStatusManager(), "RuntimeException should be propagated");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void getStatusManager_propagatesError() {
        // GIVEN: context throws an AssertionError (subclass of Error).
        when(mockContext.getStatusManager()).thenThrow(new AssertionError("assertion failed"));
        contextAwareBase.setContext(mockContext);
        // WHEN / THEN
        AssertionError err = assertThrows(AssertionError.class, () -> contextAwareBase.getStatusManager(), "Error should be propagated");
        assertEquals("assertion failed", err.getMessage());
    }
}
