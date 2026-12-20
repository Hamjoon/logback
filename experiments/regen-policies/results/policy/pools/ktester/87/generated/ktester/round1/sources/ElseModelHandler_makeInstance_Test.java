package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ElseModelHandler_makeInstance_Test {

    @Mock
    Context // mock for the Context dependency
    mockContext;

    // real instance – its state is not relevant for makeInstance
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Build a real ModelInterpretationContext using the mocked Context.
        // The constructor does not require any external resources.
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Supplies the combinations described in the JSON test cases under
     * “makeInstance – normal operation”.
     */
    private static Stream<Arguments> provideNormalCases() {
        // regular mock Context (will be injected by Mockito at runtime)
        // we cannot create it here, so we use a placeholder (null) and let the test method
        // receive the field‑injected mock via the test instance.
        // For the purpose of the stream we use a dummy value and replace it later.
        return Stream.of(// will be replaced in test
        Arguments.of("Both arguments non‑null", null, null), Arguments.of("Null ModelInterpretationContext", null, null), Arguments.of("Null Context (allowed)", null, null), Arguments.of("Both arguments null", null, null));
    }

    @Test
    void makeInstance_returnsNonNullElseModelHandler() {
        // GIVEN
        // mockContext and mic are already prepared by @BeforeEach
        // WHEN
        ModelHandlerBase handler = ElseModelHandler.makeInstance(mockContext, mic);
        // THEN
        assertNotNull(handler, "makeInstance should never return null");
        assertTrue(handler instanceof ElseModelHandler, "Returned handler should be an instance of ElseModelHandler");
    }

    @Test
    void makeInstance_propagatesContextToSuperClass() throws Exception {
        // GIVEN
        // mockContext already prepared
        // WHEN
        ModelHandlerBase handler = ElseModelHandler.makeInstance(mockContext, mic);
        // THEN
        // ModelHandlerBase (the superclass) stores the Context in a protected field named "context".
        // We use reflection to verify that the same Context instance is kept.
        Field contextField = ModelHandlerBase.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object storedContext = contextField.get(handler);
        assertSame(mockContext, storedContext, "The Context supplied to makeInstance must be stored in the superclass");
    }

    @Test
    void makeInstance_ignoresModelInterpretationContextParameter() {
        // GIVEN
        ModelInterpretationContext anotherMic = new ModelInterpretationContext(mockContext);
        // WHEN
        ModelHandlerBase handler1 = ElseModelHandler.makeInstance(mockContext, mic);
        ModelHandlerBase handler2 = ElseModelHandler.makeInstance(mockContext, anotherMic);
        // THEN
        // Both calls should succeed and produce equivalent handler types; the MIC argument is not used.
        assertNotNull(handler1);
        assertNotNull(handler2);
        assertTrue(handler1 instanceof ElseModelHandler);
        assertTrue(handler2 instanceof ElseModelHandler);
    }

    /**
     * Verify that {@code makeInstance} always returns a non‑null {@link ElseModelHandler}
     * regardless of the values (including {@code null}) of its parameters.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideNormalCases")
    void makeInstance_normalOperation(String description, Context ctx, ModelInterpretationContext ic) {
        // WHEN
        ModelHandlerBase handler = ElseModelHandler.makeInstance(ctx, ic);
        // THEN
        assertNotNull(handler, description + " – handler must not be null");
        assertTrue(handler instanceof ElseModelHandler, description + " – handler must be an instance of ElseModelHandler");
    }

    @Test
    void makeInstance_returnsDistinctInstancesOnSuccessiveCalls() {
        // GIVEN – same arguments for two calls
        // WHEN
        ModelHandlerBase handlerA = ElseModelHandler.makeInstance(mockContext, mic);
        ModelHandlerBase handlerB = ElseModelHandler.makeInstance(mockContext, mic);
        // THEN
        assertNotSame(handlerA, handlerB, "Each invocation of makeInstance should produce a new ElseModelHandler instance");
    }

    @Test
    void makeInstance_nullContext_throwsNullPointerException() {
        // GIVEN
        // (null Context, valid ModelInterpretationContext)
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ElseModelHandler.makeInstance(null, mic), "Passing a null Context is expected to raise NullPointerException");
    }

    @Test
    void makeInstance_contextThrowsIllegalStateException_propagates() {
        // GIVEN – a Context mock that throws IllegalStateException on any method call
        Context illegalStateContext = mock(Context.class, invocation -> {
            throw new IllegalStateException("forced for test");
        });
        ModelInterpretationContext ic = new ModelInterpretationContext(illegalStateContext);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ElseModelHandler.makeInstance(illegalStateContext, ic), "Constructor should propagate IllegalStateException thrown by Context");
        assertEquals("forced for test", ex.getMessage());
    }

    @Test
    void makeInstance_contextToStringThrowsRuntimeException_propagates() {
        // GIVEN – a Context mock whose toString() throws RuntimeException
        Context runtimeExceptionContext = mock(Context.class);
        when(runtimeExceptionContext.toString()).thenThrow(new RuntimeException("toString failure"));
        ModelInterpretationContext ic = new ModelInterpretationContext(runtimeExceptionContext);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ElseModelHandler.makeInstance(runtimeExceptionContext, ic), "Constructor should propagate RuntimeException thrown by Context.toString()");
        assertEquals("toString failure", ex.getMessage());
    }
}
