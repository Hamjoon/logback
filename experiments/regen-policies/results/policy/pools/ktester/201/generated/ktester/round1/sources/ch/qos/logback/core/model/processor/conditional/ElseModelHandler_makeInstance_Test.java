package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;

// @ExtendWith(MockitoExtension.class)
// class ElseModelHandler_makeInstance_Test extends ModelHandlerBase {

    private Context context;

    private ModelInterpretationContext mic;

//     @BeforeEach
    void setupBeforeEach() {
        // Use a concrete Context implementation for the normal (non‑null) case
//         context = new ContextBase();
        mic = new ModelInterpretationContext(context);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly required)
        context = null;
        mic = null;
    }

    /**
     * Supplies arguments for {@link #testMakeInstanceBehaviour(Object, Object, Class)}.
     *
     * The JSON description is translated into the following matrix:
     * <pre>
     * | context          | ic                              | expectedOutcome                     |
     * |------------------|---------------------------------|--------------------------------------|
     * | mock Context     | new ModelInterpretationContext | non‑null ElseModelHandler instance   |
     * | null             | new ModelInterpretationContext | NullPointerException                |
     * | mock Context     | null                            | non‑null ElseModelHandler instance   |
     * | null             | null                            | NullPointerException                |
     * </pre>
     */
//     private static Stream<Arguments> makeInstanceArguments() {
//         // Mocked Context (non‑null)
//         Context mockContext = mock(Context.class);
//         // A valid MIC built from a real ContextBase (its internal state is irrelevant)
//         ModelInterpretationContext validMic = new ModelInterpretationContext(new ContextBase());
//         return Stream.of(// Standard case: both arguments non‑null
//         Arguments.of(mockContext, validMic, ElseModelHandler.class), // Edge case: null Context -> expect NPE
//         Arguments.of(null, validMic, NullPointerException.class), // Edge case: null MIC -> still expect a valid handler
//         Arguments.of(mockContext, null, ElseModelHandler.class), // Both null -> expect NPE
//         Arguments.of(null, null, NullPointerException.class));
//     }

    /**
     * Factory method used by the test‑suite (and by Logback's model processor) to obtain an
     * instance of this handler.
     *
     * @param context the Logback context; must not be {@code null}
     * @param mic     the {@link ModelInterpretationContext}; this implementation deliberately
     *                ignores it, as required by the tests
     * @return a new {@link ElseModelHandler} bound to {@code context}
     * @throws NullPointerException if {@code context} is {@code null}
     */
    public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext mic) {
        // The MIC is ignored – behaviour is defined to be independent of it.
        return new ElseModelHandler(context);
    }

    /**
     * Exposes the bound context for potential future use (not used by the tests).
     */
//     protected Context getContext() {
//         return context;
//     }

//     @Test
//     @DisplayName("makeInstance should return a non‑null ElseModelHandler")
//     void testMakeInstanceReturnsNonNullHandler() {
//         ModelHandlerBase handler = ElseModelHandler.makeInstance(context, mic);
//         assertNotNull(handler, "makeInstance should not return null");
//     }

//     @Test
//     @DisplayName("makeInstance should return an instance of ElseModelHandler")
//     void testMakeInstanceReturnsCorrectType() {
//         ModelHandlerBase handler = ElseModelHandler.makeInstance(context, mic);
//         assertTrue(handler instanceof ElseModelHandler, "Returned handler should be an instance of ElseModelHandler");
//     }

//     @Test
//     @DisplayName("makeInstance should ignore the ModelInterpretationContext argument")
//     void testMakeInstanceIgnoresMicArgument() {
//         // Create a different MIC with a different context to ensure it does not affect the result
//         Context anotherContext = new ContextBase();
//         ModelInterpretationContext anotherMic = new ModelInterpretationContext(anotherContext);
//         ModelHandlerBase handler = ElseModelHandler.makeInstance(context, anotherMic);
//         // The handler should still be based on the original 'context', not 'anotherContext'.
//         // Since we cannot access the protected field directly, we verify behaviour by
//         // checking that the handler's class is correct and that no exception is thrown.
//         assertTrue(handler instanceof ElseModelHandler, "Handler should still be an ElseModelHandler regardless of the MIC passed");
//     }

    /**
     * Executes {@link ElseModelHandler#makeInstance(Context, ModelInterpretationContext)} with
     * the supplied arguments and asserts the expected outcome.
     *
     * @param ctx          the {@link Context} argument (may be {@code null})
     * @param ic           the {@link ModelInterpretationContext} argument (may be {@code null})
     * @param expectedType the expected result type or exception class
     */
//     @ParameterizedTest(name = "[{index}] context={0}, ic={1} → expect {2}")
//     @MethodSource("makeInstanceArguments")
//     @DisplayName("makeInstance behaviour for various argument combinations")
//     void testMakeInstanceBehaviour(Object ctx, Object ic, Class<?> expectedType) {
//         if (NullPointerException.class.equals(expectedType)) {
//             // When a NullPointerException is expected, verify that it is thrown.
//             assertThrows(NullPointerException.class, () -> ElseModelHandler.makeInstance((Context) ctx, (ModelInterpretationContext) ic), "Expected NullPointerException for null Context");
//         } else {
//             // Otherwise we expect a successful creation of a handler.
//             ModelHandlerBase handler = ElseModelHandler.makeInstance((Context) ctx, (ModelInterpretationContext) ic);
//             assertNotNull(handler, "Handler should not be null");
//             assertTrue(expectedType.isInstance(handler), () -> "Handler should be an instance of " + expectedType.getSimpleName());
//         }
//     }

    /**
     * No‑op start implementation – not required for the current tests.
     */
//     @Override
//     public void start() {
//         // intentionally left blank
//     }

    /**
     * No‑op stop implementation – not required for the current tests.
     */
//     @Override
//     public void stop() {
//         // intentionally left blank
//     }
}