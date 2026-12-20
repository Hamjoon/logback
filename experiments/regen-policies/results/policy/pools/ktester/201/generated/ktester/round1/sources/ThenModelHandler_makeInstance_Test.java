package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import ch.qos.logback.core.model.processor.ModelHandlerBase;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ThenModelHandler_makeInstance_Test {

    private static Context context;

    private static ModelInterpretationContext mic;

    @BeforeAll
    static void setupBeforeAll() {
        // Use a real Context implementation for the default test suite.
        context = new ch.qos.logback.core.ContextBase();
        mic = new ModelInterpretationContext(context);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release static references.
        context = null;
        mic = null;
    }

    private static Stream<Arguments> provideContextsForReturnTest() {
        // Two different mock Contexts, the second test passes a null ModelInterpretationContext.
        Context mock1 = mock(Context.class, "mockContext1");
        Context mock2 = mock(Context.class, "mockContext2");
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        return Stream.of(
                Arguments.of("Valid mock Context, non‑null MIC", mock1, mockMic),
                Arguments.of("Valid mock Context, null MIC", mock2, null)
        );
    }

    /* --------------------------------------------------------------
     *  Helper: reflectively obtain the Context stored inside a handler.
     * -------------------------------------------------------------- */
    private static Context extractContextFromHandler(ModelHandlerBase handler) throws Exception {
        // The Context field is defined in the superclass ModelHandlerBase (protected field named "context").
        Field ctxField = ModelHandlerBase.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        return (Context) ctxField.get(handler);
    }

    /**
     * Returns the {@link Context} associated with this handler.
     *
     * @return the stored context
     */
    public Context getContext() {
        return context;
    }

    @Test
    void makeInstance_shouldReturnThenModelHandlerInstance() {
        // GIVEN: a valid Context and ModelInterpretationContext (prepared in @BeforeAll)
        // WHEN: invoking the static factory method
        ModelHandlerBase handler = ThenModelHandler.makeInstance(context, mic);
        // THEN: a non‑null instance of ThenModelHandler is returned
        assertNotNull(handler, "Factory method returned null");
        assertTrue(handler instanceof ThenModelHandler, "Factory method should return an instance of ThenModelHandler");
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for the "makeInstance_ReturnsNewHandler" group
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideContextsForReturnTest")
    void makeInstance_ReturnsNewHandler(String description, Context suppliedContext, ModelInterpretationContext suppliedMic) throws Exception {
        // WHEN
        ModelHandlerBase handler = ThenModelHandler.makeInstance(suppliedContext, suppliedMic);
        // THEN
        assertNotNull(handler, "Handler must not be null");
        assertTrue(handler instanceof ThenModelHandler, "Handler must be an instance of ThenModelHandler");
        // Verify that the internal Context field equals the supplied mock Context.
        Context internal = extractContextFromHandler(handler);
        assertSame(suppliedContext, internal, "The internal Context stored in ThenModelHandler should be the one supplied to makeInstance");
    }

    /* --------------------------------------------------------------
     *  Test for the "makeInstance_NullContext" group
     * -------------------------------------------------------------- */
    @Test
    void makeInstance_NullContext_shouldThrowNullPointerException() {
        // GIVEN
        ModelInterpretationContext anyMic = mock(ModelInterpretationContext.class);
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> ThenModelHandler.makeInstance(null, anyMic),
                "Passing a null Context should result in NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Test for the "makeInstance_DistinctInstances" group
     * -------------------------------------------------------------- */
    @Test
    void makeInstance_DistinctInstances_returnsDifferentObjects() {
        // GIVEN
        Context mockCtx = mock(Context.class);
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        // WHEN
        ModelHandlerBase first = ThenModelHandler.makeInstance(mockCtx, mockMic);
        ModelHandlerBase second = ThenModelHandler.makeInstance(mockCtx, mockMic);
        // THEN
        assertNotSame(first, second, "Two consecutive calls must return distinct instances");
    }

    /* --------------------------------------------------------------
     *  Test for the "makeInstance_IgnoresModelInterpretationContext" group
     * -------------------------------------------------------------- */
    @Test
    void makeInstance_IgnoresModelInterpretationContext_noInteraction() {
        // GIVEN
        Context mockCtx = mock(Context.class);
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        // WHEN
        ThenModelHandler.makeInstance(mockCtx, mockMic);
        // THEN
        // Verify that makeInstance does not invoke any method on the supplied ModelInterpretationContext.
        verifyNoInteractions(mockMic);
    }
}