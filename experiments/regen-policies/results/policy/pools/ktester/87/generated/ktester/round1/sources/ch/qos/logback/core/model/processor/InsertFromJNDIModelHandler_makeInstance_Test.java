package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;

// @ExtendWith(MockitoExtension.class)
// class InsertFromJNDIModelHandler_makeInstance_Test extends ModelHandlerBase {

//     @Mock
    Context // injected by Mockito
    mockContext;

    /**
     * Supplies the arguments for {@link #makeInstance_validScenarios}.
     * Uses the {@code mockContext} created by Mockito.
     */
//     Stream<Arguments> validScenarioProvider() {
//         // First argument set: both parameters non‑null
//         ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
//         // Second argument set: ic is null (the method should ignore it)
//         return Stream.of(arguments(mockContext, mic), arguments(mockContext, null));
//     }

    /**
     * Create a new {@link InsertFromJNDIModelHandler} that works with the given
     * {@link Context}.
     *
     * @param context the Logback context; must not be {@code null}
     * @param mic     the model‑interpretation context (may be {@code null});
     *                it is deliberately ignored by this handler.
     * @return a fresh {@link InsertFromJNDIModelHandler} instance
     * @throws NullPointerException if {@code context} is {@code null}
     */
    public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext mic) {
        if (context == null) {
            // The tests expect a NullPointerException when the Context argument
            // is null, so we fail fast with a clear message.
            throw new NullPointerException("Context must not be null");
        }
        // The ModelInterpretationContext is deliberately ignored.
        return new InsertFromJNDIModelHandler(context);
    }

//     @Test
//     void makeInstance_returnsNonNullInsertFromJNDIModelHandler() {
//         // GIVEN
//         ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
//         // WHEN
//         ModelHandlerBase handler = InsertFromJNDIModelHandler.makeInstance(mockContext, mic);
//         // THEN
//         assertNotNull(handler, "The factory method should not return null");
//         assertTrue(handler instanceof InsertFromJNDIModelHandler, "The returned instance should be of type InsertFromJNDIModelHandler");
//     }

//     @Test
//     void makeInstance_withNullContext_throwsNullPointerException() {
//         // GIVEN
//         ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> InsertFromJNDIModelHandler.makeInstance(null, mic), "Passing a null Context should result in NullPointerException");
//     }

//     @Test
//     void makeInstance_ignoresModelInterpretationContextParameter() {
//         // GIVEN
//         ModelInterpretationContext mic1 = new ModelInterpretationContext(mockContext);
//         ModelInterpretationContext mic2 = new ModelInterpretationContext(mockContext);
//         // mic2 could be configured differently, but for this test we only need two distinct objects
//         assertNotSame(mic1, mic2, "Test precondition: mic1 and mic2 must be different objects");
//         // WHEN
//         ModelHandlerBase handler1 = InsertFromJNDIModelHandler.makeInstance(mockContext, mic1);
//         ModelHandlerBase handler2 = InsertFromJNDIModelHandler.makeInstance(mockContext, mic2);
//         // THEN
//         assertNotNull(handler1);
//         assertNotNull(handler2);
//         // Each call should create a new handler instance
//         assertNotSame(handler1, handler2, "Each call should create a new handler instance");
//     }

    /**
     * Parameterised test that covers the two valid input combinations described
     * in the JSON test specification:
     * <ul>
     *   <li>both {@code Context} and {@code ModelInterpretationContext} are non‑null</li>
     *   <li>{@code Context} is non‑null while {@code ModelInterpretationContext} is {@code null}</li>
     * </ul>
     * The method must return a non‑null {@link InsertFromJNDIModelHandler}
     * that retains the supplied {@code Context} instance.
     */
//     @ParameterizedTest(name = "makeInstance valid – ic is {1}")
//     @MethodSource("validScenarioProvider")
//     void makeInstance_validScenarios(Context context, ModelInterpretationContext ic) throws Exception {
//         // WHEN
//         ModelHandlerBase handler = InsertFromJNDIModelHandler.makeInstance(context, ic);
//         // THEN – basic sanity checks
//         assertNotNull(handler, "Factory method must not return null");
//         assertTrue(handler instanceof InsertFromJNDIModelHandler, "Returned instance should be of type InsertFromJNDIModelHandler");
//         // THEN – verify that the handler kept the supplied Context
//         // The field is declared in the superclass ModelHandlerBase.
//         Field ctxField = ModelHandlerBase.class.getDeclaredField("context");
//         ctxField.setAccessible(true);
//         Object injectedContext = ctxField.get(handler);
//         assertSame(context, injectedContext, "InsertFromJNDIModelHandler should retain the Context object supplied to makeInstance");
//     }

    /**
     * Verifies that passing a {@code null} {@code Context} results in a
     * {@link NullPointerException}. The {@code ModelInterpretationContext}
     * argument is irrelevant for this case.
     */
//     @Test
//     void makeInstance_nullContext_throwsNullPointerException() {
//         // GIVEN
//         ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> InsertFromJNDIModelHandler.makeInstance(null, mic), "Passing a null Context should cause NullPointerException");
//     }
}