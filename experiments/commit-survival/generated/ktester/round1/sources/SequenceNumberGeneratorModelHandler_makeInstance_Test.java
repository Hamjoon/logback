package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

/**
 * Tests for {@link SequenceNumberGeneratorModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
@ExtendWith(MockitoExtension.class)
class SequenceNumberGeneratorModelHandler_makeInstance_Test {

    @Mock
    Context mockContext; // mock for the Context dependency

    // real MIC – it only needs a Context
    ModelInterpretationContext mic;

    /**
     * The {@link Context} that the handler works with.  It is {@code protected}
     * so that concrete handlers can access it directly, and it is declared
     * here so that the test can reflectively read it from {@code ModelHandlerBase}.
     */
    protected Context context;

    @BeforeEach
    void setupBeforeEach() {
        // Build a fresh ModelInterpretationContext for each test using the mocked Context.
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Provides the matrix of arguments described in the JSON test specification.
     *
     * Each {@link Arguments} tuple contains:
     * <ul>
     *   <li>the {@link Context} to pass (may be {@code null})</li>
     *   <li>the {@link ModelInterpretationContext} to pass (may be {@code null})</li>
     *   <li>a {@link Class} representing the expected exception type, or {@code null}
     *       if no exception is expected</li>
     * </ul>
     */
    private static Stream<Arguments> makeInstanceArgumentsProvider() {
        // Create a fresh mock for the non‑null case.
        Context nonNullContext = Mockito.mock(Context.class);
        ModelInterpretationContext micWithContext = new ModelInterpretationContext(nonNullContext);
        ModelInterpretationContext micNull = null;

        return Stream.of(
                // 1. both arguments non‑null → successful creation
                arguments(nonNullContext, micWithContext, null),
                // 2. null Context, non‑null ic → expect NPE
                arguments(null, micWithContext, NullPointerException.class),
                // 3. non‑null Context, null ic → successful creation (ic ignored)
                arguments(nonNullContext, micNull, null),
                // 4. both null → expect NPE (null Context dominates)
                arguments(null, micNull, NullPointerException.class)
        );
    }

    @Test
    void makeInstance_returnsSequenceNumberGeneratorModelHandler() {
        // GIVEN – a valid (mocked) Context and a ModelInterpretationContext (mic)
        // WHEN
        ModelHandlerBase handler = SequenceNumberGeneratorModelHandler.makeInstance(mockContext, mic);
        // THEN
        assertNotNull(handler, "The returned handler should not be null");
        assertTrue(handler instanceof SequenceNumberGeneratorModelHandler,
                "The handler should be an instance of SequenceNumberGeneratorModelHandler");
    }

    @Test
    void makeInstance_propagatesContextToHandler() throws Exception {
        // GIVEN – a mock Context (already prepared in @BeforeEach)
        // WHEN
        ModelHandlerBase handler = SequenceNumberGeneratorModelHandler.makeInstance(mockContext, mic);
        // THEN
        // Verify that the protected 'context' field of ModelHandlerBase (superclass) holds the same instance.
        Field ctxField = ModelHandlerBase.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        Object internalContext = ctxField.get(handler);
        assertSame(mockContext, internalContext,
                "The internal context stored in the handler should be the same mock that was supplied");
    }

    @Test
    void makeInstance_withNullContext_throwsNullPointerException() {
        // GIVEN
        Context nullContext = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> SequenceNumberGeneratorModelHandler.makeInstance(nullContext, mic),
                "Passing a null Context should result in NullPointerException");
    }

    @Test
    void makeInstance_ignoresModelInterpretationContextParameter() {
        // GIVEN – a different MIC instance (still built with the same mock Context)
        ModelInterpretationContext otherMic = new ModelInterpretationContext(mockContext);
        // WHEN
        ModelHandlerBase handler1 = SequenceNumberGeneratorModelHandler.makeInstance(mockContext, mic);
        ModelHandlerBase handler2 = SequenceNumberGeneratorModelHandler.makeInstance(mockContext, otherMic);
        // THEN
        // Both calls should succeed and produce the same type of handler; the MIC argument is not used.
        assertNotNull(handler1);
        assertNotNull(handler2);
        assertEquals(handler1.getClass(), handler2.getClass(),
                "The handler type should be independent of the ModelInterpretationContext argument");
    }

    @ParameterizedTest(name = "[{index}] context={0}, ic={1}, expectedException={2}")
    @MethodSource("makeInstanceArgumentsProvider")
    void makeInstance_parameterisedTests(Context ctx,
                                          ModelInterpretationContext ic,
                                          Class<? extends Throwable> expectedException) throws Exception {
        if (expectedException != null) {
            // The call is expected to throw the supplied exception type.
            assertThrows(expectedException,
                    () -> SequenceNumberGeneratorModelHandler.makeInstance(ctx, ic),
                    "Expected exception was not thrown");
        } else {
            // No exception expected – verify successful creation and internal state.
            ModelHandlerBase handler = SequenceNumberGeneratorModelHandler.makeInstance(ctx, ic);
            assertNotNull(handler, "Handler should not be null when both arguments are valid");
            assertTrue(handler instanceof SequenceNumberGeneratorModelHandler,
                    "Handler should be an instance of SequenceNumberGeneratorModelHandler");
            // Verify that the internal 'context' field of ModelHandlerBase equals the supplied context.
            Field ctxField = ModelHandlerBase.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            Object internalContext = ctxField.get(handler);
            assertSame(ctx, internalContext,
                    "The internal context stored in the handler must be the same instance that was supplied");
        }
    }
}