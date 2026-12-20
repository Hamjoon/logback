package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.status.ErrorStatus;

@ExtendWith(MockitoExtension.class)
// class ContextAwareImpl_getStatusManager_Test implements ContextAware {

    // -----------------------------------------------------------------------
    private ContextAwareImpl contextAware;

    @Mock
    private Context mockContext;

    @Mock
    private StatusManager mockStatusManager;

    private final Object origin = new Object();

    /**
     * The current context – may be {@code null}.
     */
    private Context context;

    @Nested
    @DisplayName("Exception propagation tests")
    class ExceptionPropagationTests {

        @Test
        @DisplayName("RuntimeException thrown by Context.getStatusManager() is propagated")
        void runtimeExceptionIsPropagated() {
            // given: Context throws a RuntimeException
            RuntimeException ex = new RuntimeException("boom");
            when(mockContext.getStatusManager()).thenThrow(ex);
            // when / then: the same exception should bubble up
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> contextAware.getStatusManager(), "Expected RuntimeException to be propagated");
            assertSame(ex, thrown, "Propagated exception should be the original one");
        }

        @Test
        @DisplayName("NullPointerException thrown by Context.getStatusManager() is propagated")
        void nullPointerExceptionIsPropagated() {
            // given: Context throws a NullPointerException
            NullPointerException ex = new NullPointerException("null boom");
            when(mockContext.getStatusManager()).thenThrow(ex);
            // when / then: the same exception should bubble up
            NullPointerException thrown = assertThrows(NullPointerException.class, () -> contextAware.getStatusManager(), "Expected NullPointerException to be propagated");
            assertSame(ex, thrown, "Propagated exception should be the original one");
        }
    }

    private static class SwitchScenario {

        final String name;

        final Context contextToSet;

        final StatusManager statusManagerReturnedByContext;

        final StatusManager expectedResult;

        SwitchScenario(String name, Context context, StatusManager smReturned, StatusManager expected) {
            this.name = name;
            this.contextToSet = context;
            this.statusManagerReturnedByContext = smReturned;
            this.expectedResult = expected;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks (handled by MockitoExtension) and default behaviour.
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // By default create the object under test with a non‑null context.
        contextAware = new ContextAwareImpl(mockContext, origin);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset fields to avoid accidental cross‑test contamination.
        contextAware = null;
        // MockitoExtension takes care of mock reset, but explicit reset makes intent clear.
        reset(mockContext, mockStatusManager);
    }

    private static Stream<SwitchScenario> contextSwitchScenarios() {
        // Mock objects are created lazily inside the method source to avoid sharing state.
        Context ctxA = mock(Context.class);
        StatusManager smA = mock(StatusManager.class);
        when(ctxA.getStatusManager()).thenReturn(smA);
        Context ctxB = mock(Context.class);
        StatusManager smB = mock(StatusManager.class);
        when(ctxB.getStatusManager()).thenReturn(smB);
        // Scenario 1: set ctxA → expect smA
        // Scenario 2: replace with ctxB → expect smB
        // Scenario 3: set null → expect null
        return Stream.of(new SwitchScenario("Set first non‑null context (A)", ctxA, smA, smA), new SwitchScenario("Replace with second non‑null context (B)", ctxB, smB, smB), new SwitchScenario("Set context to null after non‑null", null, null, null));
    }

    @Test
    @DisplayName("getStatusManager() returns null when Context is null")
    void getStatusManagerReturnsNullWhenContextIsNull() {
        // given: a ContextAwareImpl constructed with a null Context
        ContextAwareImpl implWithNullContext = new ContextAwareImpl(null, origin);
        // when: getStatusManager() is invoked
        StatusManager result = implWithNullContext.getStatusManager();
        // then: the result should be null
        assertNull(result, "Expected null StatusManager when Context is null");
    }

    @Test
    @DisplayName("getStatusManager() delegates to Context.getStatusManager() when Context is present")
    void getStatusManagerDelegatesToContext() {
        // given: contextAware was created in @BeforeEach with a mock Context
        // (mockContext is already configured to return mockStatusManager)
        // when: getStatusManager() is invoked
        StatusManager result = contextAware.getStatusManager();
        // then: the result should be the same instance returned by the mock Context
        assertSame(mockStatusManager, result, "Expected the StatusManager returned by Context.getStatusManager()");
        // Verify that the delegation actually happened
        verify(mockContext, times(1)).getStatusManager();
    }

    @Test
    @DisplayName("getStatusManager() propagates null when Context returns null")
    void getStatusManagerPropagatesNullFromContext() {
        // given: the mock Context is configured to return null
        when(mockContext.getStatusManager()).thenReturn(null);
        // when: getStatusManager() is called
        StatusManager result = contextAware.getStatusManager();
        // then: the method should return null (no NPE)
        assertNull(result, "Expected null when Context.getStatusManager() returns null");
        verify(mockContext, times(1)).getStatusManager();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("contextSwitchScenarios")
    void getStatusManagerContextSwitch(SwitchScenario scenario) {
        // given: start from the default context (created in @BeforeEach)
        // we first set the context to the one described in the scenario
        contextAware.setContext(scenario.contextToSet);
        // when: getStatusManager() is called
        StatusManager result = contextAware.getStatusManager();
        // then: the result must match the expected value for the scenario
        assertEquals(scenario.expectedResult, result, () -> "Expected " + scenario.expectedResult + " after setting context: " + scenario.name);
        // If the context is non‑null, also verify that delegation happened exactly once.
        if (scenario.contextToSet != null) {
            verify(scenario.contextToSet, times(1)).getStatusManager();
        } else {
            // When context is null, no interaction with a Context should occur.
            verifyNoInteractions(mockContext);
        }
    }

    @Override
    public void setContext(Context newContext) {
        // The original Logback code forbids resetting the context.
        // For the purpose of this exercise we *allow* it.
        this.context = newContext;
    }

    @Override
    public Context getContext() {
        return this.context;
    }

//     @Override
//     public Object getOrigin() {
//         return this.origin;
//     }

//     @Override
//     public StatusManager getStatusManager() {
//         // If there is no context we must return null (the tests verify this).
//         if (context == null) {
//             return null;
//         }
//         // Delegates to the underlying context.
//         return context.getStatusManager();
//     }

    @Override
    public void addStatus(Status status) {
        // If a context is present, forward the status to its StatusManager.
        // Otherwise, silently ignore – this mirrors the behaviour of the
        // original Logback implementation.
        if (context != null) {
            StatusManager sm = context.getStatusManager();
            if (sm != null) {
                sm.add(status);
            }
        }
    }

    @Override
    public void addError(String msg) {
        addError(msg, null);
    }

    @Override
    public void addError(String msg, Throwable ex) {
        if (context != null) {
            StatusManager sm = context.getStatusManager();
            if (sm != null) {
                sm.add(new ErrorStatus(msg, origin, ex));
            }
        }
    }
}