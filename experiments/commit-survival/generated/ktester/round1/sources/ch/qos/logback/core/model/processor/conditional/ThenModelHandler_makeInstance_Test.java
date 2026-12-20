package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;

// @ExtendWith(MockitoExtension.class)
// class ThenModelHandler_makeInstance_Test extends ModelHandlerBase {

//     @Mock
    Context // Mockito will provide a mock Context instance
    mockContext;

    private ModelInterpretationContext mic;

    private final Context context;

//     @BeforeEach
    void setupBeforeEach() {
        // The constructor of ModelInterpretationContext only stores the reference,
        // therefore the mock Context is sufficient for the tests.
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Factory method used by the tests.
     *
     * <p>The method validates the {@code Context} argument (throwing a
     * {@link NullPointerException} if it is {@code null}) and returns a new
     * {@code ThenModelHandler} instance. The {@code ModelInterpretationContext}
     * argument is deliberately ignored, matching the expectations of the test
     * suite.
     *
     * @param context the Logback context; must not be {@code null}
     * @param mic     a {@code ModelInterpretationContext} (ignored)
     * @return a new {@code ThenModelHandler} instance
     * @throws NullPointerException if {@code context} is {@code null}
     */
    public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext mic) {
        if (context == null) {
            throw new NullPointerException("Context must not be null");
        }
        // The ModelInterpretationContext is not required for creation.
        return new ThenModelHandler(context);
    }

//     @Test
//     void makeInstance_returnsThenModelHandlerInstance() {
//         // WHEN: the static factory method is invoked
//         ModelHandlerBase handler = ThenModelHandler.makeInstance(mockContext, mic);
//         // THEN: a non‑null instance of ThenModelHandler is returned
//         assertNotNull(handler, "makeInstance should not return null");
//         assertTrue(handler instanceof ThenModelHandler, "makeInstance should return an instance of ThenModelHandler");
//     }

//     @Test
//     void makeInstance_ignoresModelInterpretationContextParameter() {
//         // GIVEN: a different ModelInterpretationContext (null is also acceptable)
//         ModelInterpretationContext anotherMic = null;
//         // WHEN: the static factory method is invoked with a null MIC
//         ModelHandlerBase handler = ThenModelHandler.makeInstance(mockContext, anotherMic);
//         // THEN: the method still returns a valid ThenModelHandler instance
//         assertNotNull(handler, "Handler should be created even when MIC is null");
//         assertTrue(handler instanceof ThenModelHandler, "Returned handler must be of type ThenModelHandler");
//     }

//     @Test
//     void makeInstance_withNullContext_throwsNullPointerException() {
//         // GIVEN: a null Context reference
//         Context nullContext = null;
//         // WHEN / THEN: invoking makeInstance with a null Context should throw NPE
//         assertThrows(NullPointerException.class, () -> ThenModelHandler.makeInstance(nullContext, mic), "makeInstance should throw NullPointerException when Context is null");
//     }

    /**
     * Case: both {@code Context} and {@code ModelInterpretationContext} are {@code null}.
     * Expected: {@link NullPointerException} (the null {@code Context} is checked before the
     * second argument is considered).
     */
//     @Test
//     void makeInstance_bothNull_throwsNullPointerException() {
//         // GIVEN
//         Context nullContext = null;
//         ModelInterpretationContext nullMic = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> ThenModelHandler.makeInstance(nullContext, nullMic), "makeInstance should throw NullPointerException when both arguments are null");
//     }

//     @Override
//     public void setInterpretationContext(ModelInterpretationContext mic) {
//         // No operation needed for the test scenario.
//     }

//     @Override
//     public void handle(Object o) {
//         // No operation needed for the test scenario.
//     }

    @Override
    public void setContext(Context context) {
        // No operation needed for the test scenario.
    }

//     @Override
//     public void start() {
//         // No operation needed for the test scenario.
//     }

//     @Override
//     public void stop() {
//         // No operation needed for the test scenario.
//     }
}