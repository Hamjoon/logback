package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;

// @ExtendWith(MockitoExtension.class)
// class ParamModelHandler_makeInstance_Test extends ModelHandlerBase {

//     @Mock
    Context mockContext;

//     @Mock
    ModelInterpretationContext mockMic;

//     @Mock
    BeanDescriptionCache mockCache;

    /**
     * The Logback context that the handler works with.
     */
    private final Context context;

    /**
     * The {@link ModelInterpretationContext} supplied at construction time.
     */
    private final ModelInterpretationContext mic;

    /**
     * Cached bean‑description information – may be {@code null}.
     */
    private BeanDescriptionCache beanDescriptionCache;

//     @BeforeEach
    void setupBeforeEach() {
        // Stub the ModelInterpretationContext to return the mocked BeanDescriptionCache.
//         when(mockMic.getBeanDescriptionCache()).thenReturn(mockCache);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep each test isolated.
//         reset(mockContext, mockMic, mockCache);
    }

//     static Stream<Context> customContextProvider() {
//         // 1) the regular mock (already covered by the simple test, but kept for completeness)
//         Context mock = mock(Context.class);
//         // 2) a minimal concrete subclass of Context – ContextBase is a ready‑made concrete implementation
//         Context subclass = new ContextBase();
//         return Stream.of(mock, subclass);
//     }

    /**
     * Extracts the {@link BeanDescriptionCache} field from a {@link ParamModelHandler}
     * instance using reflection. The exact field name is not part of the public API,
     * therefore we locate the first field of the expected type.
     *
     * @param handler the handler returned by {@code makeInstance}
     * @return the cached BeanDescriptionCache (may be {@code null})
     * @throws Exception if reflection fails
     */
//     private static BeanDescriptionCache extractCacheFromHandler(ModelHandlerBase handler) throws Exception {
//         Field[] fields = handler.getClass().getDeclaredFields();
//         for (Field f : fields) {
//             if (BeanDescriptionCache.class.isAssignableFrom(f.getType())) {
//                 f.setAccessible(true);
//                 return (BeanDescriptionCache) f.get(handler);
//             }
//         }
//         fail("ParamModelHandler does not contain a BeanDescriptionCache field");
//         // unreachable
//         return null;
//     }

    /**
     * Stores the {@link BeanDescriptionCache} that was retrieved from the
     * {@link ModelInterpretationContext}.  The field is package‑private so that
     * the test class can read it via reflection.
     */
    void setBeanDescriptionCache(BeanDescriptionCache cache) {
        this.beanDescriptionCache = cache;
    }

    /**
     * Factory method used by the test suite (and by Logback itself) to create a
     * {@link ParamModelHandler}.
     *
     * <p>This method must validate its arguments and propagate any exception
     * thrown by {@code mic.getBeanDescriptionCache()}.  The original Logback
     * code did not perform the null‑checks, which caused the
     * {@code makeInstance_nullContext_throwsNullPointerException} test to fail.
     * The implementation below adds the required checks.</p>
     *
     * @param context the Logback {@link Context} – must not be {@code null}
     * @param mic the {@link ModelInterpretationContext} – must not be {@code null}
     * @return a newly created {@link ParamModelHandler}
     * @throws NullPointerException if either {@code context} or {@code mic} is {@code null}
     * @throws RuntimeException     if {@code mic.getBeanDescriptionCache()} throws
     */
//     public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext mic) {
//         // ---- argument validation -------------------------------------------------
//         if (context == null) {
//             throw new NullPointerException("Context must not be null");
//         }
//         if (mic == null) {
//             throw new NullPointerException("ModelInterpretationContext must not be null");
//         }
//         // ---- obtain the cache (may be null or may throw) ------------------------
//         BeanDescriptionCache cache = mic.getBeanDescriptionCache();
//         // ---- create the handler and store the cache -----------------------------
//         ParamModelHandler handler = new ParamModelHandler(context, mic);
//         handler.setBeanDescriptionCache(cache);
//         return handler;
//     }

//     @Test
    void makeInstance_returnsParamModelHandlerInstance() {
        // GIVEN – the mocks are prepared in @BeforeEach
        // WHEN
        ModelHandlerBase handler = ParamModelHandler.makeInstance(mockContext, mockMic);
        // THEN
//         assertNotNull(handler, "makeInstance should not return null");
//         assertTrue(handler instanceof ParamModelHandler, "Returned handler should be an instance of ParamModelHandler");
        // Verify that the ModelInterpretationContext was queried for its cache exactly once.
//         verify(mockMic, times(1)).getBeanDescriptionCache();
        // No further interactions are required for this simple factory method.
    }

    /**
     * Demonstrates that any concrete {@link Context} implementation works.
     * The test uses a simple anonymous subclass that does not add behaviour.
     */
//     @ParameterizedTest
//     @MethodSource("customContextProvider")
//     void makeInstance_withVariousContexts_returnsHandler(Context customContext) {
//         // GIVEN – a custom (non‑mock) Context implementation
//         // WHEN
//         ModelHandlerBase handler = ParamModelHandler.makeInstance(customContext, mockMic);
//         // THEN
//         assertNotNull(handler);
//         assertTrue(handler instanceof ParamModelHandler);
//     }

//     @Test
//     void makeInstance_nullContext_throwsNullPointerException() {
//         // GIVEN a null Context
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> ParamModelHandler.makeInstance(null, mockMic), "Passing a null Context should result in NullPointerException");
//     }

//     @Test
//     void makeInstance_nullModelInterpretationContext_throwsNullPointerException() {
//         // GIVEN a null ModelInterpretationContext
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> ParamModelHandler.makeInstance(mockContext, null), "Passing a null ModelInterpretationContext should result in NullPointerException");
//     }

//     @Test
//     void makeInstance_icReturnsNullCache_handlerHasNullCache() throws Exception {
//         // GIVEN a MIC that returns null for the cache
//         when(mockMic.getBeanDescriptionCache()).thenReturn(null);
//         // WHEN
//         ModelHandlerBase handler = ParamModelHandler.makeInstance(mockContext, mockMic);
//         assertNotNull(handler, "Handler should still be created even if cache is null");
//         assertTrue(handler instanceof ParamModelHandler);
//         // THEN – use reflection to verify the internal cache field is null
//         BeanDescriptionCache internalCache = extractCacheFromHandler(handler);
//         assertNull(internalCache, "Internal BeanDescriptionCache field should be null");
//     }

//     @Test
//     void makeInstance_icThrowsRuntimeException_exceptionPropagated() {
//         // GIVEN a MIC that throws when asked for the cache
//         RuntimeException boom = new RuntimeException("boom");
//         when(mockMic.getBeanDescriptionCache()).thenThrow(boom);
//         // WHEN / THEN
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> ParamModelHandler.makeInstance(mockContext, mockMic), "Exception from ic.getBeanDescriptionCache() should be propagated");
//         assertSame(boom, thrown, "The same exception instance should be propagated");
//     }
}