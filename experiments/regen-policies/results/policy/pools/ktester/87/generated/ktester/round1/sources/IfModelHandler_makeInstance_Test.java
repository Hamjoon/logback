package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IfModelHandler_makeInstance_Test {

    @Mock
    Context mockContext; // injected by Mockito

    static ModelInterpretationContext mic;

    /**
     * The {@link Context} supplied when the handler is created.
     */
    protected Context context;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ModelInterpretationContext for each test using the mocked Context
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Supplies the combinations described in the JSON test cases.
     *
     * Each element is an array:
     *   [0] – Context argument (may be null)
     *   [1] – ModelInterpretationContext argument (may be null)
     *   [2] – Description (used only for readability)
     */
    private static Stream<Arguments> makeInstanceArguments() {
        // both arguments non‑null
        Context ctxA = mock(Context.class);
        ModelInterpretationContext micA = new ModelInterpretationContext(mock(Context.class));

        // null Context, non‑null ModelInterpretationContext
        Context ctxForMic = mock(Context.class);
        ModelInterpretationContext micB = new ModelInterpretationContext(ctxForMic);

        // non‑null Context, null ModelInterpretationContext
        Context ctxC = mock(Context.class);

        return Stream.of(
                Arguments.of(ctxA, micA, "both non‑null"),
                Arguments.of(null, micB, "null Context"),
                Arguments.of(ctxC, null, "null ModelInterpretationContext")
        );
    }

    @Test
    void makeInstanceReturnsIfModelHandlerInstance() {
        // GIVEN – mockContext and mic are already prepared in @BeforeEach
        // WHEN
        ModelHandlerBase handler = IfModelHandler.makeInstance(mockContext, mic);
        // THEN
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof IfModelHandler, "Returned instance should be of type IfModelHandler");
    }

    @Test
    void makeInstanceIgnoresSecondParameterWhenNull() {
        // GIVEN – a null ModelInterpretationContext
        // WHEN
        ModelHandlerBase handler = IfModelHandler.makeInstance(mockContext, null);
        // THEN
        assertNotNull(handler, "makeInstance should still create an instance when the second argument is null");
        assertTrue(handler instanceof IfModelHandler, "Returned instance should be of type IfModelHandler even when the second argument is null");
    }

    @Test
    void makeInstanceThrowsWhenContextIsNull() {
        // GIVEN – a null Context
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> IfModelHandler.makeInstance(null, mic),
                "makeInstance should throw NullPointerException when the Context argument is null");
    }

    @ParameterizedTest(name = "makeInstance – {2}")
    @MethodSource("makeInstanceArguments")
    void makeInstanceCreatesHandler(Context suppliedContext,
                                    ModelInterpretationContext suppliedMic,
                                    String description) throws Exception {
        // WHEN – invoke the factory method
        ModelHandlerBase handler = IfModelHandler.makeInstance(suppliedContext, suppliedMic);
        // THEN – a non‑null handler of the correct concrete type must be returned
        assertNotNull(handler, "makeInstance should never return null");
        assertTrue(handler instanceof IfModelHandler, "Returned instance should be of type IfModelHandler");
        // Verify that the internal Context reference (stored in the superclass) matches the supplied one.
        // The field is protected in ModelHandlerBase; we reach it via reflection.
        Field ctxField = ModelHandlerBase.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        Object internalContext = ctxField.get(handler);
        assertSame(suppliedContext, internalContext, "The handler must store the exact Context instance that was supplied (or null).");
    }

    @Test
    void makeInstanceProducesDistinctInstancesOnRepeatedCalls() {
        // GIVEN – same arguments for two invocations
        Context ctx = mock(Context.class);
        ModelInterpretationContext ic = new ModelInterpretationContext(ctx);
        // WHEN – call the factory twice
        ModelHandlerBase first = IfModelHandler.makeInstance(ctx, ic);
        ModelHandlerBase second = IfModelHandler.makeInstance(ctx, ic);
        // THEN – both are non‑null, of correct type, and not the same object
        assertNotNull(first);
        assertNotNull(second);
        assertTrue(first instanceof IfModelHandler);
        assertTrue(second instanceof IfModelHandler);
        assertNotSame(first, second, "Each call to makeInstance should create a new handler instance");
    }

    @Test
    void makeInstanceStoresNullContextWhenSuppliedNull() throws Exception {
        // GIVEN – a null Context argument
        Context nullContext = null;
        // WHEN
        ModelHandlerBase handler = IfModelHandler.makeInstance(nullContext, mic);
        // THEN – handler is created and its internal context field is null
        assertNotNull(handler);
        assertTrue(handler instanceof IfModelHandler);
        Field ctxField = ModelHandlerBase.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        Object internalContext = ctxField.get(handler);
        assertNull(internalContext, "Internal context should be null when a null Context is supplied");
    }

    @Test
    void makeInstanceIgnoresModelInterpretationContextArgument() {
        // GIVEN – a non‑null Context and a null ModelInterpretationContext
        Context ctx = mock(Context.class);
        // WHEN
        ModelHandlerBase handler = IfModelHandler.makeInstance(ctx, null);
        // THEN – handler is created successfully; the second argument has no effect
        assertNotNull(handler);
        assertTrue(handler instanceof IfModelHandler);
    }
}