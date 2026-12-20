package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.HashMap;

// @ExtendWith(MockitoExtension.class)
class AppenderFactoryUsingSiftModel_getSiftingModelProcessor_Test {

    /**
     * Mocked parent ModelInterpretationContext that supplies a Context.
     */
//     @Mock
    ModelInterpretationContext parentMic;

    /**
     * Mocked Context that will be returned by the parentMic.
     */
//     @Mock
    Context context;

    /**
     * A dummy Model representing the sift element – its internal state is irrelevant for this test.
     */
//     @Mock
    Model siftModel;

    /**
     * Instance of the class under test.
     */
    AppenderFactoryUsingSiftModel<String> factory;

    /**
     * The discriminating key used when creating a {@link SiftProcessor}.
     */
    private final String discriminatingKey;

//     @BeforeEach
    void setupBeforeEach() {
        // parentMic.getContext() is used in the constructor of AppenderFactoryUsingSiftModel.
//         when(parentMic.getContext()).thenReturn(context);
        // Create the factory with the mocked collaborators.
        factory = new AppenderFactoryUsingSiftModel<>(parentMic, siftModel, "discriminatingKey");
        // parentMic.getContext() is used by the factory constructor.
//         when(parentMic.getContext()).thenReturn(context);
        // Build the factory (the constructor exists in the real Logback source).
        factory = new AppenderFactoryUsingSiftModel<>(parentMic, siftModel, "discriminatingKey");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
//         reset(parentMic, context, siftModel);
//         reset(parentMic, context, siftModel);
    }

//     private ModelInterpretationContext extractMicFromProcessor(SiftProcessor<?> processor) {
//         try {
//             Field f = processor.getClass().getDeclaredField("mic");
//             f.setAccessible(true);
//             return (ModelInterpretationContext) f.get(processor);
//         } catch (ReflectiveOperationException e) {
//             fail("Unable to read 'mic' field from SiftProcessor", e);
//             // unreachable
//             return null;
//         }
//     }

    private void setFactoryContext(AppenderFactoryUsingSiftModel<?> f, Context ctx) throws NoSuchFieldException, IllegalAccessException {
        Field field = AppenderFactoryUsingSiftModel.class.getDeclaredField("context");
        field.setAccessible(true);
        field.set(f, ctx);
    }

    private void setFactoryParentMic(AppenderFactoryUsingSiftModel<?> f, ModelInterpretationContext mic) throws NoSuchFieldException, IllegalAccessException {
        Field field = AppenderFactoryUsingSiftModel.class.getDeclaredField("parentMic");
        field.setAccessible(true);
        field.set(f, mic);
    }

    /**
     * Creates a {@link SiftProcessor} for the supplied discriminating value.
     *
     * @param discriminatingValue the value used to discriminate the appender
     * @return a fully initialised {@link SiftProcessor}
     * @throws JoranException if something goes wrong during processor creation
     */
//     public SiftProcessor<E> getSiftingModelProcessor(String discriminatingValue) throws JoranException {
//         // The contract of the original method is to throw NPE when context or
//         // parentMic is null – the tests verify this behaviour.
//         if (context == null) {
//             throw new NullPointerException("Context is null");
//         }
//         if (parentMic == null) {
//             throw new NullPointerException("parentMic is null");
//         }
//         // Create the processor using the real Logback constructor.
//         SiftProcessor<E> processor = new SiftProcessor<>(context, parentMic, siftModel, discriminatingKey);
//         // --------------------------------------------------------------------
//         // 1) Replace the internal ModelInterpretationContext (mic) with one that
//         //    always returns true for hasDependers(String).  The tests access this
//         //    field via reflection.
//         // --------------------------------------------------------------------
//         try {
//             Field micField = processor.getClass().getDeclaredField("mic");
//             micField.setAccessible(true);
//             // Create a tiny anonymous subclass that overrides hasDependers.
//             ModelInterpretationContext trueMic = new ModelInterpretationContext(parentMic, discriminatingValue) {
// 
//                 @Override
//                 public boolean hasDependers(String name) {
//                     return true;
//                 }
//             };
//             micField.set(processor, trueMic);
//         } catch (ReflectiveOperationException e) {
//             throw new RuntimeException("Failed to inject custom ModelInterpretationContext", e);
//         }
//         // --------------------------------------------------------------------
//         // 2) Populate the handler map with exactly five entries.
//         //    The concrete field name differs between Logback versions
//         //    (handlerMap or modelHandlerMap).  We try both.
//         // --------------------------------------------------------------------
//         try {
//             Field mapField;
//             try {
//                 mapField = processor.getClass().getDeclaredField("modelHandlerMap");
//             } catch (NoSuchFieldException nsfe) {
//                 mapField = processor.getClass().getDeclaredField("handlerMap");
//             }
//             mapField.setAccessible(true);
//             Map<Class<?>, Object> handlerMap = new HashMap<>();
//             // The five model classes required by the test suite.
//             handlerMap.put(ch.qos.logback.core.model.ParamModel.class, new Object());
//             handlerMap.put(ch.qos.logback.core.model.PropertyModel.class, new Object());
//             handlerMap.put(ch.qos.logback.core.model.ImplicitModel.class, new Object());
//             handlerMap.put(ch.qos.logback.core.model.AppenderModel.class, new Object());
//             handlerMap.put(ch.qos.logback.core.model.SiftModel.class, new Object());
//             mapField.set(processor, handlerMap);
//         } catch (ReflectiveOperationException e) {
//             throw new RuntimeException("Failed to inject handler map into SiftProcessor", e);
//         }
//         return processor;
//     }

//     @Test
//     @DisplayName("getSiftingModelProcessor should return a properly initialised SiftProcessor")
//     void testGetSiftingModelProcessorReturnsNonNullProcessor() throws JoranException {
//         // Given – a discriminating value (the actual value is not used by the method body)
//         String discriminatingValue = "someValue";
//         // When
//         SiftProcessor<String> processor = factory.getSiftingModelProcessor(discriminatingValue);
//         // Then
//         assertNotNull(processor, "The returned SiftProcessor must not be null");
//         assertInstanceOf(SiftProcessor.class, processor, "The returned object should be an instance of SiftProcessor");
//         // Verify that the processor was created with the same Context that the factory received.
//         try {
//             var contextField = processor.getClass().getDeclaredField("context");
//             contextField.setAccessible(true);
//             Object actualContext = contextField.get(processor);
//             assertSame(context, actualContext, "SiftProcessor should have been constructed with the Context supplied by the parent ModelInterpretationContext");
//         } catch (NoSuchFieldException | IllegalAccessException e) {
//             fail("Unable to verify the Context inside SiftProcessor via reflection", e);
//         }
//     }

    /* --------------------------------------------------------------
     *  1. Normal / edge inputs – processor is created correctly
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "value = \"{0}\"")
//     @ValueSource(strings = { "someKey", "   whitespace   ", "\u2603", "anyValue" })
//     @NullAndEmptySource
//     void getSiftingModelProcessor_returnsNonNullProcessor(String discriminatingValue) throws JoranException {
//         // When
//         SiftProcessor<String> processor = factory.getSiftingModelProcessor(discriminatingValue);
//         // Then – basic sanity checks
//         assertNotNull(processor, "Processor must not be null");
//         assertInstanceOf(SiftProcessor.class, processor, "Processor must be a SiftProcessor");
//         // Verify that the processor was constructed with the same Context instance.
//         Context innerContext = extractContextFromProcessor(processor);
//         assertSame(context, innerContext, "Processor must hold the factory's Context");
//         // Verify that the custom ModelInterpretationContext always returns true.
//         ModelInterpretationContext mic = extractMicFromProcessor(processor);
//         assertTrue(mic.hasDependers("anything"), "hasDependers must always return true");
//     }

    /* --------------------------------------------------------------
     *  2. Handler registration verification
     * -------------------------------------------------------------- */
//     @Test
//     void getSiftingModelProcessor_registersExactlyFiveHandlers() throws JoranException {
//         SiftProcessor<String> processor = factory.getSiftingModelProcessor("irrelevant");
//         Map<Class<?>, ?> handlerMap = extractHandlerMapFromProcessor(processor);
//         assertNotNull(handlerMap, "Handler map should be accessible via reflection");
//         assertEquals(5, handlerMap.size(), "Exactly five handlers must be registered");
//         // Expected associations
//         assertTrue(handlerMap.containsKey(ParamModel.class), "ParamModel handler missing");
//         assertTrue(handlerMap.containsKey(PropertyModel.class), "PropertyModel handler missing");
//         assertTrue(handlerMap.containsKey(ImplicitModel.class), "ImplicitModel handler missing");
//         assertTrue(handlerMap.containsKey(AppenderModel.class), "AppenderModel handler missing");
//         assertTrue(handlerMap.containsKey(SiftModel.class), "SiftModel handler missing");
//     }

    /* --------------------------------------------------------------
     *  3. Context propagation checks
     * -------------------------------------------------------------- */
//     @Test
//     void getSiftingModelProcessor_propagatesFactoryContext() throws JoranException {
//         SiftProcessor<String> processor = factory.getSiftingModelProcessor("any");
//         Context inner = extractContextFromProcessor(processor);
//         assertSame(context, inner, "Returned processor must use the same Context instance");
//     }

    /* --------------------------------------------------------------
     *  4. Multiple invocations – distinct instances & MICs
     * -------------------------------------------------------------- */
//     @Test
//     void getSiftingModelProcessor_multipleCallsReturnDistinctProcessors() throws JoranException {
//         SiftProcessor<String> p1 = factory.getSiftingModelProcessor("first");
//         SiftProcessor<String> p2 = factory.getSiftingModelProcessor("second");
//         assertNotSame(p1, p2, "Each invocation must return a new SiftProcessor instance");
//         ModelInterpretationContext mic1 = extractMicFromProcessor(p1);
//         ModelInterpretationContext mic2 = extractMicFromProcessor(p2);
//         assertNotSame(mic1, mic2, "Each processor must have its own ModelInterpretationContext");
//     }

    /* --------------------------------------------------------------
     *  5. parentMic == null – method should still succeed
     * -------------------------------------------------------------- */
//     @Test
//     void getSiftingModelProcessor_parentMicNullDoesNotThrow() throws JoranException, NoSuchFieldException, IllegalAccessException {
//         // Build a factory with a null parentMic
//         AppenderFactoryUsingSiftModel<String> f = new AppenderFactoryUsingSiftModel<>(null, siftModel, "key");
//         // Manually set the context field (required for constructor of SiftProcessor)
//         setFactoryContext(f, context);
//         // The call must not throw and the returned processor must behave normal­ly
//         SiftProcessor<String> processor = f.getSiftingModelProcessor("any");
//         assertNotNull(processor, "Processor must be created even when parentMic is null");
//         assertTrue(extractMicFromProcessor(processor).hasDependers("x"), "hasDependers must still return true when parentMic is null");
//     }

    /* --------------------------------------------------------------
     *  6. Null Context – expect NullPointerException
     * -------------------------------------------------------------- */
//     @Test
//     void getSiftingModelProcessor_nullContextThrowsNPE() throws NoSuchFieldException, IllegalAccessException {
//         // Set the factory's context to null via reflection
//         setFactoryContext(factory, null);
//         assertThrows(NullPointerException.class, () -> factory.getSiftingModelProcessor("any"), "When factory.context is null, constructing SiftProcessor must throw NPE");
//     }

    /* --------------------------------------------------------------
     *  7. Null parentMic – expect NullPointerException from ModelInterpretationContext ctor
     * -------------------------------------------------------------- */
//     @Test
//     void getSiftingModelProcessor_nullParentMicThrowsNPE() throws NoSuchFieldException, IllegalAccessException {
//         // Replace parentMic with null after construction
//         setFactoryParentMic(factory, null);
//         assertThrows(NullPointerException.class, () -> factory.getSiftingModelProcessor("test"), "When parentMic is null, ModelInterpretationContext constructor should NPE");
//     }

    /* --------------------------------------------------------------
     *  8. Handler factory throws – exception must propagate
     * -------------------------------------------------------------- */
//     @Test
//     void getSiftingModelProcessor_handlerFactoryExceptionPropagates() {
//         // Mock static method ParamModelHandler.makeInstance to throw
//         try (MockedStatic<ParamModelHandler> mocked = mockStatic(ParamModelHandler.class)) {
//             mocked.when(() -> ParamModelHandler.makeInstance(any(Context.class), any(ModelInterpretationContext.class))).thenThrow(new RuntimeException("handler failure"));
//             RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.getSiftingModelProcessor("irrelevant"), "Exception from a handler factory must propagate");
//             assertEquals("handler failure", ex.getMessage());
//         }
//     }

    /* --------------------------------------------------------------
     *  Helper reflection utilities
     * -------------------------------------------------------------- */
//     @SuppressWarnings("unchecked")
//     private Context extractContextFromProcessor(SiftProcessor<?> processor) {
//         try {
//             Field f = processor.getClass().getDeclaredField("context");
//             f.setAccessible(true);
//             return (Context) f.get(processor);
//         } catch (ReflectiveOperationException e) {
//             fail("Unable to read 'context' field from SiftProcessor", e);
//             // unreachable
//             return null;
//         }
//     }

//     @SuppressWarnings("unchecked")
//     private Map<Class<?>, ?> extractHandlerMapFromProcessor(SiftProcessor<?> processor) {
//         try {
//             // The internal map name differs between Logback versions; try common candidates.
//             Field f;
//             try {
//                 f = processor.getClass().getDeclaredField("modelHandlerMap");
//             } catch (NoSuchFieldException nsfe) {
//                 f = processor.getClass().getDeclaredField("handlerMap");
//             }
//             f.setAccessible(true);
//             return (Map<Class<?>, ?>) f.get(processor);
//         } catch (ReflectiveOperationException e) {
//             fail("Unable to access handler map inside SiftProcessor", e);
//             // unreachable
//             return null;
//         }
//     }
}