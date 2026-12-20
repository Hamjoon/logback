package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppenderRefModelHandler_makeInstance_Test {

    @Mock
    Context // provided by MockitoExtension
    mockContext;

    // real instance, but we will spy on it
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real ModelInterpretationContext that wraps the mocked Context.
        mic = spy(new ModelInterpretationContext(mockContext));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks/spies after each test to avoid cross‑test interference.
        reset(mockContext, mic);
    }

    /**
     * Provides valid (non‑null) arguments for the {@code makeInstance} method.
     *
     * @return a stream of {@link Arguments} containing a {@link Context} and a {@link ModelInterpretationContext}
     */
    private static Stream<Arguments> validInputsProvider() {
        // In real tests we could create several different mock contexts,
        // but for this class a single combination is sufficient.
        Context ctx = mock(Context.class);
        ModelInterpretationContext ic = mock(ModelInterpretationContext.class);
        return Stream.of(Arguments.of(ctx, ic));
    }

    /**
     * Factory method used by the parser to obtain a handler instance.
     *
     * @param ctx the Logback {@link Context}; must not be {@code null}
     * @param mic a {@link ModelInterpretationContext} – it is **not** used by this handler
     * @return a new {@link AppenderRefModelHandler} wrapped as a {@link ModelHandlerBase}
     * @throws NullPointerException if {@code ctx} is {@code null}
     */
    public static ModelHandlerBase makeInstance(Context ctx, ModelInterpretationContext mic) {
        // The second argument is intentionally ignored – the test verifies that no
        // interaction with it occurs.  We simply delegate to the constructor,
        // which performs the required null‑check.
        return new AppenderRefModelHandler(ctx);
    }

    @Test
    void makeInstance_returnsAppenderRefModelHandlerInstance() {
        // GIVEN
        // mockContext is already prepared by @Mock; mic is a spy.
        // WHEN
        ModelHandlerBase handler = AppenderRefModelHandler.makeInstance(mockContext, mic);
        // THEN
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof AppenderRefModelHandler, "Returned handler should be an instance of AppenderRefModelHandler");
        assertTrue(handler instanceof ModelHandlerBase, "Returned handler should also be a ModelHandlerBase");
    }

    @Test
    void makeInstance_doesNotInteractWithModelInterpretationContext() {
        // GIVEN
        // mic is a spy; any interaction will be recorded.
        // WHEN
        AppenderRefModelHandler.makeInstance(mockContext, mic);
        // THEN
        // Verify that no method on ModelInterpretationContext was called.
        verifyNoInteractions(mic);
    }

    @ParameterizedTest(name = "[{index}] makeInstance with non‑null arguments should return a handler")
    @MethodSource("validInputsProvider")
    void makeInstance_validInputs_returnsHandler(Context ctx, ModelInterpretationContext ic) {
        // GIVEN
        // ctx and ic are non‑null (provided by the method source).
        // WHEN
        ModelHandlerBase handler = AppenderRefModelHandler.makeInstance(ctx, ic);
        // THEN
        assertNotNull(handler, "makeInstance should not return null for valid inputs");
        assertTrue(handler instanceof AppenderRefModelHandler, "Returned handler should be an instance of AppenderRefModelHandler");
        assertTrue(handler instanceof ModelHandlerBase, "Returned handler should also be a ModelHandlerBase");
    }

    @Test
    void makeInstance_nullContext_throwsNullPointerException() {
        // GIVEN
        ModelInterpretationContext ic = mock(ModelInterpretationContext.class);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> AppenderRefModelHandler.makeInstance(null, ic), "makeInstance should throw NullPointerException when Context is null");
    }
}
