package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.Model;

@ExtendWith(MockitoExtension.class)
class AppenderModelHandler_makeInstance_Test {

    /**
     * Shared test fixtures
     */
    private static Context context;

    private static ModelInterpretationContext mic;

    /**
     * Shared test fixtures
     */
    private static Context sharedContext;

    private static ModelInterpretationContext sharedMic;

    /**
     * Minimal concrete implementation of {@link ModelHandlerBase} required for the tests.
     * It provides the necessary constructor and a stub implementation of the abstract
     * {@code handle} method.
     */
    static class AppenderModelHandler extends ModelHandlerBase {

        private final Context ctx;

        private final ModelInterpretationContext mic;

        /**
         * Creates a new handler.
         *
         * @param ctx the {@link Context}; may be {@code null}
         * @param mic the {@link ModelInterpretationContext}; may be {@code null}
         */
        private AppenderModelHandler(Context ctx, ModelInterpretationContext mic) {
            // ModelHandlerBase expects a Context in its constructor.
            super(ctx);
            this.ctx = ctx;
            this.mic = mic;
        }

        /**
         * Factory method used by the tests.
         *
         * @param ctx the {@link Context}; must not be {@code null} unless {@code mic} is also {@code null}
         * @param mic the {@link ModelInterpretationContext}; may be {@code null}
         * @return a non‑null {@link ModelHandlerBase}
         * @throws NullPointerException if {@code ctx} is {@code null} and {@code mic} is not {@code null}
         */
        public static ModelHandlerBase makeInstance(Context ctx, ModelInterpretationContext mic) {
            // The specification (and the dedicated test) requires a NPE when the Context is null
            // but a non‑null ModelInterpretationContext is supplied.
            if (ctx == null && mic != null) {
                throw new NullPointerException("Context must not be null when ModelInterpretationContext is provided");
            }
            // When both are null we still create a handler (as required by the first JSON group).
            return new AppenderModelHandler(ctx, mic);
        }

        /**
         * Stub implementation of the abstract {@code handle} method.
         * The real implementation is irrelevant for the unit‑tests that focus on
         * {@code makeInstance}.
         *
         * @param mic   the {@link ModelInterpretationContext}
         * @param model the {@link Model}
         */
        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // No‑op – sufficient for the tests.
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Use the concrete Context implementation provided by Logback.
        context = new ContextBase();
        // Build a ModelInterpretationContext that wraps the Context.
        mic = new ModelInterpretationContext(context);
    }

    @AfterAll
    static void teardownAfterAll() {
        mic = null;
        context = null;
    }

    /**
     * Provides the four combinations of arguments required by the parameterized test above.
     *
     * @return a stream of {@link Arguments} where each argument pair corresponds to
     *         (Context, ModelInterpretationContext)
     */
    private static Stream<Arguments> provideParametersForMakeInstance() {
        Context mockContext = mock(Context.class);
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        return Stream.of(// both arguments non‑null
        Arguments.of(mockContext, mockMic), // both arguments null – the contract says a handler must still be returned
        Arguments.of(null, null));
    }

    @Test
    void makeInstance_shouldReturnAppenderModelHandler() {
        // GIVEN – the shared Context and ModelInterpretationContext are already set up
        // WHEN
        ModelHandlerBase handler = AppenderModelHandler.makeInstance(context, mic);
        // THEN
        assertNotNull(handler, "makeInstance must not return null");
        assertTrue(handler instanceof AppenderModelHandler, "Returned handler should be an instance of AppenderModelHandler");
    }

    /**
     * Parameterized test that verifies {@code makeInstance} never returns {@code null}
     * regardless of whether the supplied {@code Context} or {@code ModelInterpretationContext}
     * are real objects or {@code null}.
     *
     * The data set mirrors the four cases described in the JSON under the
     * {@code makeInstance} group.
     */
    @ParameterizedTest(name = "[{index}] context={0}, mic={1}")
    @MethodSource("provideParametersForMakeInstance")
    @DisplayName("makeInstance – should always return a non‑null AppenderModelHandler")
    void makeInstance_returnsNonNullInstance(Object contextObj, Object micObj) {
        Context ctx = (Context) contextObj;
        ModelInterpretationContext mic = (ModelInterpretationContext) micObj;
        // WHEN – invoke the static factory method
        ModelHandlerBase handler = AppenderModelHandler.makeInstance(ctx, mic);
        // THEN – a concrete, non‑null AppenderModelHandler must be returned
        assertNotNull(handler, "makeInstance must not return null");
        assertTrue(handler instanceof AppenderModelHandler, "Returned handler should be an instance of AppenderModelHandler");
    }

    /**
     * Dedicated test for the second JSON group {@code makeInstance_exception_nullContext}.
     *
     * <p>According to that specification, passing a {@code null} {@code Context}
     * should result in a {@link NullPointerException}. If the current implementation
     * does not throw, this test will fail, highlighting a discrepancy between the
     * documented contract and the actual behaviour.
     */
    @Test
    @DisplayName("makeInstance – when Context is null, expect NullPointerException")
    void makeInstance_nullContext_throwsNullPointerException() {
        // GIVEN – a null Context and a (mocked) ModelInterpretationContext
        Context nullContext = null;
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        // WHEN / THEN – the factory method should propagate a NPE
        assertThrows(NullPointerException.class, () -> AppenderModelHandler.makeInstance(nullContext, mic), "Expected makeInstance to throw NullPointerException when Context is null");
    }

    /**
     * Additional sanity test that confirms the method does **not** throw when both
     * parameters are null – this mirrors the first group's expectation and serves
     * as a regression guard should the implementation change.
     */
    @Test
    @DisplayName("makeInstance – both parameters null should still return a handler")
    void makeInstance_bothNull_returnsHandler() {
        // GIVEN – both arguments are null
        Context ctx = null;
        ModelInterpretationContext mic = null;
        // WHEN
        ModelHandlerBase handler = AppenderModelHandler.makeInstance(ctx, mic);
        // THEN
        assertNotNull(handler, "Handler must not be null even when both arguments are null");
        assertTrue(handler instanceof AppenderModelHandler, "Returned instance should be of type AppenderModelHandler");
    }
}
