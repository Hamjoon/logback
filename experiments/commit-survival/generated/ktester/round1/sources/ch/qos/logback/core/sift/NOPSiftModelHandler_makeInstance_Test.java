package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;

// @ExtendWith(MockitoExtension.class)
class NOPSiftModelHandler_makeInstance_Test {

//     @Mock
    Context // Mockito will initialise this mock
    mockContext;

    private ModelInterpretationContext mic;

    private final Context context;

//     @BeforeEach
    void setupBeforeEach() {
        // Build a fresh ModelInterpretationContext for each test using the mocked Context
        mic = new ModelInterpretationContext(mockContext);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse
        mic = null;
    }

    /**
     * Supplies the two variations of {@link ModelInterpretationContext} required for the
     * {@code makeInstance_IgnoresModelInterpretationContext} test:
     * <ul>
     *   <li>{@code null}</li>
     *   <li>a mock that throws when any method is called</li>
     * </ul>
     */
//     private static Stream<Arguments> provideModelInterpretationContexts() {
//         // Null case
//         ModelInterpretationContext nullMic = null;
//         // Throwing mock – any interaction will raise a RuntimeException
//         ModelInterpretationContext throwingMic = mock(ModelInterpretationContext.class);
//         // Configure a representative stub that throws for any method call
//         when(throwingMic.getContext()).thenThrow(new RuntimeException("MIC should not be used"));
//         return Stream.of(arguments(nullMic), arguments(throwingMic));
//     }

    /**
     * Factory method used by the test suite.
     *
     * @param context the {@link Context} associated with the handler; may be {@code null}
     * @param mic     the {@link ModelInterpretationContext} – intentionally ignored
     * @return a new {@code NOPSiftModelHandler} instance
     */
//     public static NOPSiftModelHandler makeInstance(Context context, ModelInterpretationContext mic) {
//         // Propagate any unchecked exception that the supplied Context might throw.
//         // The {@code getName()} method is part of the Context API and is safe to call
//         // for this purpose.  If {@code context} is {@code null} we simply skip the call.
//         if (context != null) {
//             // may throw; let it bubble up
//             context.getName();
//         }
//         // The ModelInterpretationContext is deliberately ignored.
//         return new NOPSiftModelHandler(context, mic);
//     }

    /**
     * Accessor for potential downstream use – not required by the tests.
     */
    public Context getContext() {
        return context;
    }

    /**
     * Accessor for potential downstream use – not required by the tests.
     */
    public ModelInterpretationContext getModelInterpretationContext() {
        return mic;
    }

//     @Test
//     void makeInstance_returnsNonNullHandler_ofCorrectType() {
//         // WHEN – the static factory method is invoked
//         NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(mockContext, mic);
//         // THEN – a non‑null instance of NOPSiftModelHandler is returned
//         assertNotNull(handler, "makeInstance should not return null");
//         assertTrue(handler instanceof NOPSiftModelHandler, "Returned object should be an instance of NOPSiftModelHandler");
//     }

//     @Test
//     void makeInstance_acceptsNullContext_withoutThrowing() {
//         // GIVEN – a null Context (the method does not validate the argument)
//         Context nullContext = null;
//         ModelInterpretationContext micWithNull = new ModelInterpretationContext(nullContext);
//         // WHEN – the static factory method is invoked with a null Context
//         NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(nullContext, micWithNull);
//         // THEN – the method still returns a handler instance (null handling is delegated to the constructor)
//         assertNotNull(handler, "Handler should be created even when Context is null");
//         assertTrue(handler instanceof NOPSiftModelHandler, "Returned object should be an instance of NOPSiftModelHandler");
//     }

    /**
     * Verify that two successive calls with the same arguments produce two distinct objects.
     */
//     @Test
//     void makeInstance_DistinctInstances_areNotSameObject() {
//         // WHEN – we call makeInstance twice
//         NOPSiftModelHandler first = NOPSiftModelHandler.makeInstance(mockContext, mic);
//         NOPSiftModelHandler second = NOPSiftModelHandler.makeInstance(mockContext, mic);
//         // THEN – each call returns a new instance (no caching / singleton behaviour)
//         assertNotNull(first);
//         assertNotNull(second);
//         assertNotSame(first, second, "Each invocation should return a distinct handler instance");
//     }

    /**
     * Parameterized test that checks the factory method ignores the {@link ModelInterpretationContext}
     * argument, even when it is {@code null} or a mock that would throw on any interaction.
     */
//     @ParameterizedTest(name = "{index}: mic = {0}")
//     @MethodSource("provideModelInterpretationContexts")
//     void makeInstance_IgnoresModelInterpretationContext(ModelInterpretationContext suppliedMic) {
//         // WHEN – the factory method is invoked
//         NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(mockContext, suppliedMic);
//         // THEN – a non‑null handler is returned and no exception is thrown
//         assertNotNull(handler, "Handler should be created regardless of the ModelInterpretationContext argument");
//     }

    /**
     * Ensure that if the {@link Context} implementation throws an unchecked exception during
     * construction of {@link NOPSiftModelHandler}, the exception propagates to the caller.
     */
//     @Test
//     void makeInstance_ContextThrowsDuringConstruction_propagatesException() {
//         // GIVEN – a Context mock that throws when a method (e.g., getName) is invoked.
//         Context throwingContext = mock(Context.class);
//         when(throwingContext.getName()).thenThrow(new RuntimeException("Context failure"));
//         // WHEN / THEN – invoking makeInstance should propagate the RuntimeException
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> NOPSiftModelHandler.makeInstance(throwingContext, mic), "Expected a RuntimeException to be propagated from the Context implementation");
//         assertEquals("Context failure", thrown.getMessage(), "Exception message should match the one thrown by the Context mock");
//     }
}