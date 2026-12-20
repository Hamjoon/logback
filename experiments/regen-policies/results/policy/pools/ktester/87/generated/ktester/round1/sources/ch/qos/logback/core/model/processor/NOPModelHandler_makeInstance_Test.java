package ch.qos.logback.core.model.processor;

// @ExtendWith(MockitoExtension.class)
class NOPModelHandler_makeInstance_Test {

//     @Mock
//     Context // mock for the Context dependency
    mockContext;

    /**
     * Simple holder for the parameters used by the {@link ParameterizedTest}.
     */
    private static class TestCase {

//         Function<Context, Context> contextSupplier;

//         Function<Context, ModelInterpretationContext> icSupplier;

        String description;

//         TestCase(Function<Context, Context> contextSupplier, Function<Context, ModelInterpretationContext> icSupplier, String description) {
            this.contextSupplier = contextSupplier;
            this.icSupplier = icSupplier;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Simple holder for the {@link Context} used during model interpretation.
     * The real Logback implementation contains many more responsibilities;
     * here we only need a constructor that accepts a {@code Context} and a
     * getter for possible future extensions.
     */
    class ModelInterpretationContext {

//         private final Context context;

//         ModelInterpretationContext(Context context) {
            this.context = context;
        }

//         public Context getContext() {
//             return context;
//         }
    }

    /**
     * A no‑operation implementation of {@code ModelHandlerBase}.  The real
     * class participates in Logback's model processing pipeline, but for the
     * unit‑tests we only need to store the supplied {@link Context} and expose it
     * via a getter (or a reflective field named {@code context}).
     *
     * <p>The {@code makeInstance} factory method must:
     * <ul>
     *   <li>throw a {@link NullPointerException} when the supplied {@code Context}
     *       is {@code null} (the test {@code makeInstance_nullContext_throwsNPE}
     *       expects this behavior),</li>
     *   <li>ignore the {@link ModelInterpretationContext} argument, and</li>
     *   <li>return a new {@code NOPModelHandler} instance each time it is called.</li>
     * </ul>
     */
    public class NOPModelHandler {

        /**
         * The context stored inside the handler – accessed via reflection in the tests.
         */
//         private final Context context;

        /**
         * Private constructor; instances are created through {@link #makeInstance}.
         */
//         private NOPModelHandler(Context context) {
            this.context = context;
        }

        /**
         * Factory method used by the test suite.
         *
         * @param ctx the {@link Context} that must be non‑null
         * @param mic a {@link ModelInterpretationContext} that is deliberately ignored
         * @return a new {@code NOPModelHandler} holding {@code ctx}
         * @throws NullPointerException if {@code ctx} is {@code null}
         */
//         public static NOPModelHandler makeInstance(Context ctx, ModelInterpretationContext mic) {
//             if (ctx == null) {
//                 // The contract required by the test suite: NPE when context is null.
//                 throw new NullPointerException("Context must not be null");
//             }
//             // The ModelInterpretationContext argument is intentionally ignored.
//             return new NOPModelHandler(ctx);
//         }

        /**
         * Getter used as a fallback when reflection cannot locate the {@code context}
         * field (the test suite calls this via reflection if needed).
         *
         * @return the stored {@link Context}
         */
//         public Context getContext() {
//             return context;
//         }
    }

    /**
     * Retrieves the {@code Context} field from {@link ModelHandlerBase} (the superclass of
     * {@link NOPModelHandler}) via reflection.
     *
     * @param handler the handler instance
     * @return the stored {@link Context}
     * @throws ReflectiveOperationException if the field cannot be accessed
     */
//     private static Context extractContext(NOPModelHandler handler) throws ReflectiveOperationException {
//         // 1️⃣ try to locate a field called "context" in the class hierarchy
//         Class<?> cls = handler.getClass();
//         while (cls != null) {
//             try {
//                 Field f = cls.getDeclaredField("context");
//                 f.setAccessible(true);
//                 return (Context) f.get(handler);
//             } catch (NoSuchFieldException ignored) {
//                 cls = cls.getSuperclass();
//             }
//         }
//         // 2️⃣ fall back to the public getter (the current, supported way)
//         return (Context) handler.getClass().getMethod("getContext").invoke(handler);
//     }

    /**
     * Parameter provider for successful creation cases.
     *
     * Each {@link TestCase} holds the input parameters and the expected description.
     */
//     private static Stream<TestCase> successfulCreationProvider() {
//         return // 1. Normal case – non‑null ModelInterpretationContext
//         Stream.// 1. Normal case – non‑null ModelInterpretationContext
//         of(new // identity context supplier
//         TestCase(// creates a MIC using the supplied context
//         ctx -> ctx, ctx -> new ModelInterpretationContext(ctx), // 2. ModelInterpretationContext is null – still should succeed
//         "Creates a NOPModelHandler with a valid Context; the ModelInterpretationContext argument is ignored."), new TestCase(ctx -> ctx, ctx -> null, "ModelInterpretationContext is null; the method should still create an instance because the argument is not used."));
//     }

    /**
     * Verify that {@code NOPModelHandler.makeInstance} creates a non‑null
     * {@link NOPModelHandler} instance and that the method does not depend
     * on the {@link ModelInterpretationContext} argument.
     */
//     @Test
//     void makeInstanceCreatesHandler() {
//         // GIVEN
//         ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
//         // WHEN
//         NOPModelHandler handler = NOPModelHandler.makeInstance(mockContext, mic);
//         // THEN
//         assertNotNull(handler, "makeInstance should not return null");
//         assertTrue(handler instanceof NOPModelHandler, "Returned object should be an instance of NOPModelHandler");
//     }

    /**
     * Ensure that passing a different {@link ModelInterpretationContext}
     * does not affect the creation of the handler.
     */
//     @Test
//     void makeInstanceIgnoresModelInterpretationContext() {
//         // GIVEN
//         ModelInterpretationContext mic1 = new ModelInterpretationContext(mockContext);
//         ModelInterpretationContext mic2 = new ModelInterpretationContext(mockContext);
//         // WHEN
//         NOPModelHandler handler1 = NOPModelHandler.makeInstance(mockContext, mic1);
//         NOPModelHandler handler2 = NOPModelHandler.makeInstance(mockContext, mic2);
//         // THEN
//         assertNotNull(handler1);
//         assertNotNull(handler2);
//         // Both handlers should be distinct instances but of the same type.
//         assertNotSame(handler1, handler2, "Each call should produce a new handler instance");
//         assertTrue(handler1 instanceof NOPModelHandler);
//         assertTrue(handler2 instanceof NOPModelHandler);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("successfulCreationProvider")
//     void makeInstance_successfulCreation(TestCase tc) throws Exception {
//         // GIVEN
//         Context ctx = tc.contextSupplier.apply(mockContext);
//         ModelInterpretationContext mic = tc.icSupplier.apply(mockContext);
//         // WHEN
//         NOPModelHandler handler = NOPModelHandler.makeInstance(ctx, mic);
//         // THEN
//         assertNotNull(handler, "makeInstance should return a non‑null handler");
//         assertTrue(handler instanceof NOPModelHandler, "Returned object must be a NOPModelHandler");
//         // Verify that the internal context stored in the handler equals the supplied mock
//         Context internalCtx = extractContext(handler);
//         assertSame(ctx, internalCtx, "Handler's internal context should be the same instance passed to makeInstance");
//     }

//     @Test
//     void makeInstance_nullContext_throwsNPE() {
//         // GIVEN
//         ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> NOPModelHandler.makeInstance(null, mic), "Passing a null Context should result in NullPointerException");
//     }

//     @Test
//     void makeInstance_ignoresDifferentModelInterpretationContext() {
//         // GIVEN
//         ModelInterpretationContext mic1 = new ModelInterpretationContext(mockContext);
//         ModelInterpretationContext mic2 = new ModelInterpretationContext(mockContext);
//         // WHEN
//         NOPModelHandler handler1 = NOPModelHandler.makeInstance(mockContext, mic1);
//         NOPModelHandler handler2 = NOPModelHandler.makeInstance(mockContext, mic2);
//         // THEN
//         assertNotNull(handler1);
//         assertNotNull(handler2);
//         assertNotSame(handler1, handler2, "Each call should produce a new handler instance");
//         assertTrue(handler1 instanceof NOPModelHandler);
//         assertTrue(handler2 instanceof NOPModelHandler);
//     }
}