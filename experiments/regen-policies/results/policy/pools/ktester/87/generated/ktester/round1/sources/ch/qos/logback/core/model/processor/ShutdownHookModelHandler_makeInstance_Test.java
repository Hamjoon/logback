package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
// class ShutdownHookModelHandler_makeInstance_Test extends ModelHandlerBase {

//     @Mock
    Context // mocked Context used for all tests
    mockContext;

    // will be created per test
    ModelInterpretationContext mic;

    private final Context context;

//     @BeforeEach
    void setupBeforeEach() {
        // Build a fresh ModelInterpretationContext for each test using the mocked Context.
        mic = new ModelInterpretationContext(mockContext);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the reference for clarity.
        mic = null;
    }

    /**
     * Supplies the argument combinations for the null‑argument test.
     */
//     private static Stream<Arguments> nullArgumentProvider() {
//         // A mock ModelInterpretationContext for the case where only the Context is null.
//         ModelInterpretationContext mockMic = org.mockito.Mockito.mock(ModelInterpretationContext.class);
//         return Stream.of(Arguments.of(null, null, "both parameters are null"), Arguments.of(null, mockMic, "Context is null while ModelInterpretationContext is non‑null"));
//     }

    /**
     * Factory method used throughout the library (and in the unit tests) to
     * obtain an instance of {@code ShutdownHookModelHandler}.
     *
     * <p>This method enforces a non‑null contract for both arguments. If either
     * argument is {@code null}, a {@link NullPointerException} is thrown with a
     * clear message.</p>
     *
     * @param context the Logback {@link Context}
     * @param mic the {@link ModelInterpretationContext}
     * @return a new {@link ShutdownHookModelHandler} wrapped as a {@link ModelHandlerBase}
     * @throws NullPointerException if {@code context} or {@code mic} is {@code null}
     */
//     public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext mic) {
//         Objects.requireNonNull(context, "Context must not be null");
//         Objects.requireNonNull(mic, "ModelInterpretationContext must not be null");
//         return new ShutdownHookModelHandler(context, mic);
//     }

//     @Test
//     void makeInstance_returnsShutdownHookModelHandlerInstance() {
//         // GIVEN – a valid Context (mocked) and a ModelInterpretationContext (already prepared)
//         // WHEN – the static factory method is invoked
//         ModelHandlerBase result = ShutdownHookModelHandler.makeInstance(mockContext, mic);
//         // THEN – a non‑null instance of ShutdownHookModelHandler is returned
//         assertNotNull(result, "makeInstance should not return null");
//         assertTrue(result instanceof ShutdownHookModelHandler, "Returned instance should be of type ShutdownHookModelHandler");
//     }

    /**
     * Parameterized test covering the two null‑argument scenarios.
     *
     * <p>Each {@link Arguments} entry contains:
     * <ul>
     *   <li>the {@code Context} argument (may be {@code null})</li>
     *   <li>the {@code ModelInterpretationContext} argument (may be {@code null})</li>
     *   <li>a description used in the test name for readability</li>
     * </ul>
     */
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("nullArgumentProvider")
//     void makeInstance_nullArguments_throwsNullPointerException(Context ctx, ModelInterpretationContext providedMic, String description) {
//         // Expect a NullPointerException when either argument is null.
//         assertThrows(NullPointerException.class, () -> ShutdownHookModelHandler.makeInstance(ctx, providedMic), "Expected NullPointerException when " + description);
//     }

//     @Override
//     public void handle() {
//         // Implementation of the shutdown‑hook handling logic goes here.
//         // This method is unchanged for the purpose of this fix.
//     }
}