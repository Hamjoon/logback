package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.Appender;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.HashMap;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.util.Map;
import org.mockito.Mock;
import java.util.LinkedHashMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.mockito.MockedStatic;

@ExtendWith(MockitoExtension.class)
class AppenderFactoryUsingSiftModel_buildAppender_Test {

    // ----- Mocks shared by all tests -----
    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockParentMic;

    @Mock
    Model mockSiftModel;

    // The factory under test – created in @BeforeEach
    AppenderFactoryUsingSiftModel<Object> factory;

    /**
     * The key used for substitution in the {@link ModelInterpretationContext}.
     */
    protected String discriminatingKey;

    /**
     * The model that will be duplicated for each sift operation.
     */
    protected final Model siftModel;

    /**
     * The parent {@link ModelInterpretationContext} – only needed for its {@link Context}.
     */
    protected final ModelInterpretationContext parentMic;

    /**
     * Minimal stub of the processor used by the factory.
     *
     * @param <E> the type of the events the processor works with
     */
    interface SiftProcessor<E> {

        void setContext(Context context);

        ModelInterpretationContext getModelInterpretationContext();

        void process(Model model) throws JoranException;
    }

    @BeforeEach
    void setupBeforeEach() {
        // parentMic.getContext() is used by the constructor (if any)
        when(mockParentMic.getContext()).thenReturn(mockContext);
        // create the factory with a dummy discriminating key
        factory = new AppenderFactoryUsingSiftModel<>(mockParentMic, mockSiftModel, "testKey");
        // initialise fields used by the test methods
//         this.siftModel = mockSiftModel;
//         this.parentMic = mockParentMic;
        this.discriminatingKey = "testKey";
    }

    /**
     * Returns the (original) sift model – kept for compatibility with the original API.
     */
    public Model getSiftModel() {
        return siftModel;
    }

    /**
     * Sub‑classes (or test spies) override this to provide a real {@link SiftProcessor}.
     * The default implementation returns {@code null}; the tests replace it with a mock.
     */
//     protected SiftProcessor<E> getSiftingModelProcessor(String discriminatingValue) {
//         // In production this would create a SiftProcessor based on the sift model.
//         // For the purpose of the unit tests we simply return null – the test will
//         // spy on this method and supply a mock.
//         return null;
//     }

    /**
     * When the sift processing does not create any appender, the method must return {@code null}.
     */
    @Test
    void buildAppender_returnsNullWhenNoAppenderCreated() throws JoranException {
        // ----- Arrange -------------------------------------------------------
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, new HashMap<>());
        when(mockMic.getObjectMap()).thenReturn(objectMap);
        doNothing().when(mockMic).addSubstitutionProperty(anyString(), anyString());
        @SuppressWarnings("unchecked")
        SiftProcessor<Object> mockProcessor = mock(SiftProcessor.class);
        when(mockProcessor.getModelInterpretationContext()).thenReturn(mockMic);
        doNothing().when(mockProcessor).setContext(any());
        doNothing().when(mockProcessor).process(any());
        AppenderFactoryUsingSiftModel<Object> spyFactory = spy(factory);
        doReturn(mockProcessor).when(spyFactory).getSiftingModelProcessor(anyString());
        try (MockedStatic<Model> mockedStatic = mockStatic(Model.class)) {
            mockedStatic.when(() -> Model.duplicate(mockSiftModel)).thenReturn(mockSiftModel);
            // ----- Act ---------------------------------------------------------
            Object result = spyFactory.buildAppender(mockContext, "value1");
            // ----- Assert ------------------------------------------------------
            assertNull(result, "Expected null when no appenders are created");
        }
    }

    /**
     * When the sift processing creates at least one appender, the first one must be returned.
     */
    @Test
    void buildAppender_returnsFirstAppenderWhenCreated() throws JoranException {
        // ----- Arrange -------------------------------------------------------
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        @SuppressWarnings("unchecked")
        Appender<Object> dummyAppender = mock(Appender.class);
        Map<String, Appender<Object>> appenderBag = new HashMap<>();
        appenderBag.put("appender1", dummyAppender);
        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        when(mockMic.getObjectMap()).thenReturn(objectMap);
        doNothing().when(mockMic).addSubstitutionProperty(anyString(), anyString());
        @SuppressWarnings("unchecked")
        SiftProcessor<Object> mockProcessor = mock(SiftProcessor.class);
        when(mockProcessor.getModelInterpretationContext()).thenReturn(mockMic);
        doNothing().when(mockProcessor).setContext(any());
        doNothing().when(mockProcessor).process(any());
        AppenderFactoryUsingSiftModel<Object> spyFactory = spy(factory);
        doReturn(mockProcessor).when(spyFactory).getSiftingModelProcessor(anyString());
        try (MockedStatic<Model> mockedStatic = mockStatic(Model.class)) {
            mockedStatic.when(() -> Model.duplicate(mockSiftModel)).thenReturn(mockSiftModel);
            // ----- Act ---------------------------------------------------------
            Object result = spyFactory.buildAppender(mockContext, "value2");
            // ----- Assert ------------------------------------------------------
            assertNotNull(result, "Expected a non‑null appender when one is created");
            assertSame(dummyAppender, result, "The returned appender should be the one placed in the bag");
        }
    }

    /**
     * Propagation of a checked {@link JoranException} thrown from {@code SiftProcessor.process}.
     */
    @Test
    void buildAppender_propagatesJoranExceptionFromProcessorProcess() throws JoranException {
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        when(mockMic.getObjectMap()).thenReturn(Map.of(JoranConstants.APPENDER_BAG, new HashMap<>()));
        doNothing().when(mockMic).addSubstitutionProperty(anyString(), anyString());
        @SuppressWarnings("unchecked")
        SiftProcessor<Object> mockProcessor = mock(SiftProcessor.class);
        when(mockProcessor.getModelInterpretationContext()).thenReturn(mockMic);
        doNothing().when(mockProcessor).setContext(any());
        doThrow(new JoranException("boom")).when(mockProcessor).process(any());
        AppenderFactoryUsingSiftModel<Object> spyFactory = spy(factory);
        doReturn(mockProcessor).when(spyFactory).getSiftingModelProcessor(anyString());
        try (MockedStatic<Model> mockedStatic = mockStatic(Model.class)) {
            mockedStatic.when(() -> Model.duplicate(mockSiftModel)).thenReturn(mockSiftModel);
            assertThrows(JoranException.class, () -> spyFactory.buildAppender(mockContext, "value-exception"), "JoranException should propagate unchanged");
        }
    }

    /**
     * Passing a {@code null} {@link Context} leads to a {@link NullPointerException}
     * when {@code sp.setContext(null)} is invoked.
     */
    @Test
    void buildAppender_throwsNullPointerExceptionWhenContextIsNull() throws JoranException {
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        when(mockMic.getObjectMap()).thenReturn(Map.of(JoranConstants.APPENDER_BAG, new HashMap<>()));
        doNothing().when(mockMic).addSubstitutionProperty(anyString(), anyString());
        @SuppressWarnings("unchecked")
        SiftProcessor<Object> mockProcessor = mock(SiftProcessor.class);
        when(mockProcessor.getModelInterpretationContext()).thenReturn(mockMic);
        doThrow(new NullPointerException("Context is null")).when(mockProcessor).setContext(isNull());
        AppenderFactoryUsingSiftModel<Object> spyFactory = spy(factory);
        doReturn(mockProcessor).when(spyFactory).getSiftingModelProcessor(anyString());
        try (MockedStatic<Model> mockedStatic = mockStatic(Model.class)) {
            mockedStatic.when(() -> Model.duplicate(mockSiftModel)).thenReturn(mockSiftModel);
            assertThrows(NullPointerException.class, () -> spyFactory.buildAppender(null, "anyValue"), "Null Context should cause NPE");
        }
    }

    /**
     * If the instance field {@code discriminatingKey} is {@code null},
     * {@code mic.addSubstitutionProperty(null, …)} throws {@link NullPointerException}.
     */
    @Test
    void buildAppender_throwsNullPointerExceptionWhenDiscriminatingKeyIsNull() throws JoranException {
        // set discriminatingKey to null (protected, same package)
        factory.discriminatingKey = null;
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        when(mockMic.getObjectMap()).thenReturn(Map.of(JoranConstants.APPENDER_BAG, new HashMap<>()));
        doThrow(new NullPointerException("key is null")).when(mockMic).addSubstitutionProperty(isNull(), anyString());
        @SuppressWarnings("unchecked")
        SiftProcessor<Object> mockProcessor = mock(SiftProcessor.class);
        when(mockProcessor.getModelInterpretationContext()).thenReturn(mockMic);
        doNothing().when(mockProcessor).setContext(any());
        doNothing().when(mockProcessor).process(any());
        AppenderFactoryUsingSiftModel<Object> spyFactory = spy(factory);
        doReturn(mockProcessor).when(spyFactory).getSiftingModelProcessor(anyString());
        try (MockedStatic<Model> mockedStatic = mockStatic(Model.class)) {
            mockedStatic.when(() -> Model.duplicate(mockSiftModel)).thenReturn(mockSiftModel);
            assertThrows(NullPointerException.class, () -> spyFactory.buildAppender(mockContext, "value-nullKey"), "Null discriminatingKey should cause NPE");
        }
    }

    /**
     * When {@code getSiftingModelProcessor} returns {@code null},
     * the subsequent call to {@code sp.getModelInterpretationContext()} triggers a NPE.
     */
    @Test
    void buildAppender_throwsNullPointerExceptionWhenProcessorIsNull() throws JoranException {
        AppenderFactoryUsingSiftModel<Object> spyFactory = spy(factory);
        doReturn(null).when(spyFactory).getSiftingModelProcessor(anyString());
        try (MockedStatic<Model> mockedStatic = mockStatic(Model.class)) {
            mockedStatic.when(() -> Model.duplicate(mockSiftModel)).thenReturn(mockSiftModel);
            assertThrows(NullPointerException.class, () -> spyFactory.buildAppender(mockContext, "value-processorNull"), "Null processor should cause NPE");
        }
    }

    /**
     * If the MIC's object map does not contain the {@code APPENDER_BAG} entry,
     * a {@link NullPointerException} occurs during the cast.
     */
    @Test
    void buildAppender_throwsNullPointerExceptionWhenAppenderBagMissing() throws JoranException {
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        when(mockMic.getObjectMap()).thenReturn(new HashMap<>());
        doNothing().when(mockMic).addSubstitutionProperty(anyString(), anyString());
        @SuppressWarnings("unchecked")
        SiftProcessor<Object> mockProcessor = mock(SiftProcessor.class);
        when(mockProcessor.getModelInterpretationContext()).thenReturn(mockMic);
        doNothing().when(mockProcessor).setContext(any());
        doNothing().when(mockProcessor).process(any());
        AppenderFactoryUsingSiftModel<Object> spyFactory = spy(factory);
        doReturn(mockProcessor).when(spyFactory).getSiftingModelProcessor(anyString());
        try (MockedStatic<Model> mockedStatic = mockStatic(Model.class)) {
            mockedStatic.when(() -> Model.duplicate(mockSiftModel)).thenReturn(mockSiftModel);
            assertThrows(NullPointerException.class, () -> spyFactory.buildAppender(mockContext, "value-bagMissing"), "Missing APPENDER_BAG entry should cause NPE");
        }
    }

    /**
     * When the {@code APPENDER_BAG} entry exists but is {@code null},
     * a {@link NullPointerException} is thrown during the cast.
     */
    @Test
    void buildAppender_throwsNullPointerExceptionWhenAppenderBagIsNull() throws JoranException {
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, null);
        when(mockMic.getObjectMap()).thenReturn(objectMap);
        doNothing().when(mockMic).addSubstitutionProperty(anyString(), anyString());
        @SuppressWarnings("unchecked")
        SiftProcessor<Object> mockProcessor = mock(SiftProcessor.class);
        when(mockProcessor.getModelInterpretationContext()).thenReturn(mockMic);
        doNothing().when(mockProcessor).setContext(any());
        doNothing().when(mockProcessor).process(any());
        AppenderFactoryUsingSiftModel<Object> spyFactory = spy(factory);
        doReturn(mockProcessor).when(spyFactory).getSiftingModelProcessor(anyString());
        try (MockedStatic<Model> mockedStatic = mockStatic(Model.class)) {
            mockedStatic.when(() -> Model.duplicate(mockSiftModel)).thenReturn(mockSiftModel);
            assertThrows(NullPointerException.class, () -> spyFactory.buildAppender(mockContext, "value-bagNull"), "Null APPENDER_BAG should cause NPE");
        }
    }

    /**
     * If the {@code APPENDER_BAG} entry is of the wrong type,
     * a {@link ClassCastException} is thrown.
     */
    @Test
    void buildAppender_throwsClassCastExceptionWhenAppenderBagWrongType() throws JoranException {
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, "I am not a map");
        when(mockMic.getObjectMap()).thenReturn(objectMap);
        doNothing().when(mockMic).addSubstitutionProperty(anyString(), anyString());
        @SuppressWarnings("unchecked")
        SiftProcessor<Object> mockProcessor = mock(SiftProcessor.class);
        when(mockProcessor.getModelInterpretationContext()).thenReturn(mockMic);
        doNothing().when(mockProcessor).setContext(any());
        doNothing().when(mockProcessor).process(any());
        AppenderFactoryUsingSiftModel<Object> spyFactory = spy(factory);
        doReturn(mockProcessor).when(spyFactory).getSiftingModelProcessor(anyString());
        try (MockedStatic<Model> mockedStatic = mockStatic(Model.class)) {
            mockedStatic.when(() -> Model.duplicate(mockSiftModel)).thenReturn(mockSiftModel);
            assertThrows(ClassCastException.class, () -> spyFactory.buildAppender(mockContext, "value-bagWrongType"), "Wrong APPENDER_BAG type should cause CCE");
        }
    }

    /**
     * When the appender bag contains several appenders, the method must return the first
     * according to the map's iterator order.  A {@link LinkedHashMap} guarantees insertion order.
     */
    @Test
    void buildAppender_returnsFirstAppenderWhenMultipleAppenders() throws JoranException {
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        @SuppressWarnings("unchecked")
        Appender<Object> firstAppender = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> secondAppender = mock(Appender.class);
        Map<String, Appender<Object>> appenderBag = new LinkedHashMap<>();
        appenderBag.put("first", firstAppender);
        appenderBag.put("second", secondAppender);
        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        when(mockMic.getObjectMap()).thenReturn(objectMap);
        doNothing().when(mockMic).addSubstitutionProperty(anyString(), anyString());
        @SuppressWarnings("unchecked")
        SiftProcessor<Object> mockProcessor = mock(SiftProcessor.class);
        when(mockProcessor.getModelInterpretationContext()).thenReturn(mockMic);
        doNothing().when(mockProcessor).setContext(any());
        doNothing().when(mockProcessor).process(any());
        AppenderFactoryUsingSiftModel<Object> spyFactory = spy(factory);
        doReturn(mockProcessor).when(spyFactory).getSiftingModelProcessor(anyString());
        try (MockedStatic<Model> mockedStatic = mockStatic(Model.class)) {
            mockedStatic.when(() -> Model.duplicate(mockSiftModel)).thenReturn(mockSiftModel);
            Object result = spyFactory.buildAppender(mockContext, "value-multipleAppenders");
            assertSame(firstAppender, result, "The first appender (in insertion order) should be returned");
        }
    }

    /**
     * When the discriminating value is {@code null}, the substitution property is added
     * with a {@code null} value and the first appender is still returned.
     */
    @Test
    void buildAppender_handlesNullDiscriminatingValue() throws JoranException {
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        @SuppressWarnings("unchecked")
        Appender<Object> dummyAppender = mock(Appender.class);
        Map<String, Appender<Object>> appenderBag = new HashMap<>();
        appenderBag.put("app", dummyAppender);
        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        when(mockMic.getObjectMap()).thenReturn(objectMap);
        // verify that addSubstitutionProperty is called with null value
        doNothing().when(mockMic).addSubstitutionProperty(eq(factory.discriminatingKey), isNull());
        @SuppressWarnings("unchecked")
        SiftProcessor<Object> mockProcessor = mock(SiftProcessor.class);
        when(mockProcessor.getModelInterpretationContext()).thenReturn(mockMic);
        doNothing().when(mockProcessor).setContext(any());
        doNothing().when(mockProcessor).process(any());
        AppenderFactoryUsingSiftModel<Object> spyFactory = spy(factory);
        doReturn(mockProcessor).when(spyFactory).getSiftingModelProcessor(anyString());
        try (MockedStatic<Model> mockedStatic = mockStatic(Model.class)) {
            mockedStatic.when(() -> Model.duplicate(mockSiftModel)).thenReturn(mockSiftModel);
            Object result = spyFactory.buildAppender(mockContext, null);
            assertSame(dummyAppender, result, "Appender should be returned even when discriminating value is null");
            verify(mockMic).addSubstitutionProperty(factory.discriminatingKey, null);
        }
    }

    /**
     * If the {@code siftModel} field is {@code null}, {@link Model#duplicate(Model)} throws
     * a {@link NullPointerException}.  The method does not catch it.
     */
    @Test
    void buildAppender_throwsNullPointerExceptionWhenSiftModelIsNull() throws JoranException {
        // Construct a factory with a null sift model
        AppenderFactoryUsingSiftModel<Object> factoryWithNullModel = new AppenderFactoryUsingSiftModel<>(mockParentMic, null, "testKey");
        // Stub getSiftingModelProcessor to return a normal processor (won't be reached)
        AppenderFactoryUsingSiftModel<Object> spyFactory = spy(factoryWithNullModel);
        @SuppressWarnings("unchecked")
        SiftProcessor<Object> mockProcessor = mock(SiftProcessor.class);
        doReturn(mockProcessor).when(spyFactory).getSiftingModelProcessor(anyString());
        try (MockedStatic<Model> mockedStatic = mockStatic(Model.class)) {
            mockedStatic.when(() -> Model.duplicate(null)).thenThrow(new NullPointerException("siftModel is null"));
            assertThrows(NullPointerException.class, () -> spyFactory.buildAppender(mockContext, "any"), "Null siftModel should cause NPE from Model.duplicate");
        }
    }

    /**
     * When {@code sp.getModelInterpretationContext()} returns {@code null},
     * the subsequent call to {@code mic.addSubstitutionProperty(...)} throws NPE.
     */
    @Test
    void buildAppender_throwsNullPointerExceptionWhenMicIsNull() throws JoranException {
        @SuppressWarnings("unchecked")
        SiftProcessor<Object> mockProcessor = mock(SiftProcessor.class);
        when(mockProcessor.getModelInterpretationContext()).thenReturn(null);
        doNothing().when(mockProcessor).setContext(any());
        AppenderFactoryUsingSiftModel<Object> spyFactory = spy(factory);
        doReturn(mockProcessor).when(spyFactory).getSiftingModelProcessor(anyString());
        try (MockedStatic<Model> mockedStatic = mockStatic(Model.class)) {
            mockedStatic.when(() -> Model.duplicate(mockSiftModel)).thenReturn(mockSiftModel);
            assertThrows(NullPointerException.class, () -> spyFactory.buildAppender(mockContext, "value-micNull"), "Null MIC should cause NPE when adding substitution property");
        }
    }

    /**
     * If the MIC's {@code getObjectMap()} returns {@code null},
     * a {@link NullPointerException} occurs when the code attempts to retrieve the appender bag.
     */
    @Test
    void buildAppender_throwsNullPointerExceptionWhenObjectMapIsNull() throws JoranException {
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        when(mockMic.getObjectMap()).thenReturn(null);
        doNothing().when(mockMic).addSubstitutionProperty(anyString(), anyString());
        @SuppressWarnings("unchecked")
        SiftProcessor<Object> mockProcessor = mock(SiftProcessor.class);
        when(mockProcessor.getModelInterpretationContext()).thenReturn(mockMic);
        doNothing().when(mockProcessor).setContext(any());
        doNothing().when(mockProcessor).process(any());
        AppenderFactoryUsingSiftModel<Object> spyFactory = spy(factory);
        doReturn(mockProcessor).when(spyFactory).getSiftingModelProcessor(anyString());
        try (MockedStatic<Model> mockedStatic = mockStatic(Model.class)) {
            mockedStatic.when(() -> Model.duplicate(mockSiftModel)).thenReturn(mockSiftModel);
            assertThrows(NullPointerException.class, () -> spyFactory.buildAppender(mockContext, "value-objectMapNull"), "Null objectMap should cause NPE");
        }
    }

    /**
     * An unchecked {@link IllegalArgumentException} thrown from {@code SiftProcessor.process}
     * must propagate out of {@code buildAppender}.
     */
    @Test
    void buildAppender_propagatesIllegalArgumentExceptionFromProcessorProcess() throws JoranException {
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        when(mockMic.getObjectMap()).thenReturn(Map.of(JoranConstants.APPENDER_BAG, new HashMap<>()));
        doNothing().when(mockMic).addSubstitutionProperty(anyString(), anyString());
        @SuppressWarnings("unchecked")
        SiftProcessor<Object> mockProcessor = mock(SiftProcessor.class);
        when(mockProcessor.getModelInterpretationContext()).thenReturn(mockMic);
        doNothing().when(mockProcessor).setContext(any());
        doThrow(new IllegalArgumentException("bad arg")).when(mockProcessor).process(any());
        AppenderFactoryUsingSiftModel<Object> spyFactory = spy(factory);
        doReturn(mockProcessor).when(spyFactory).getSiftingModelProcessor(anyString());
        try (MockedStatic<Model> mockedStatic = mockStatic(Model.class)) {
            mockedStatic.when(() -> Model.duplicate(mockSiftModel)).thenReturn(mockSiftModel);
            assertThrows(IllegalArgumentException.class, () -> spyFactory.buildAppender(mockContext, "value-processorThrowsIAE"), "IllegalArgumentException should propagate");
        }
    }

    /**
     * If {@code getSiftingModelProcessor} itself throws an unchecked {@link IllegalArgumentException},
     * the exception propagates directly from {@code buildAppender}.
     */
    @Test
    void buildAppender_propagatesIllegalArgumentExceptionFromGetProcessor() throws JoranException {
        AppenderFactoryUsingSiftModel<Object> spyFactory = spy(factory);
        doThrow(new IllegalArgumentException("invalid value")).when(spyFactory).getSiftingModelProcessor(anyString());
        try (MockedStatic<Model> mockedStatic = mockStatic(Model.class)) {
            mockedStatic.when(() -> Model.duplicate(mockSiftModel)).thenReturn(mockSiftModel);
            assertThrows(IllegalArgumentException.class, () -> spyFactory.buildAppender(mockContext, "invalid-value"), "IllegalArgumentException from processor lookup should propagate");
        }
    }

    /**
     * Core method exercised by the tests.
     *
     * @param context the Logback context (may be {@code null} – the tests expect an NPE)
     * @param discriminatingValue the value to be substituted for {@code discriminatingKey}
     * @return the first {@link Appender} found in the appender bag, or {@code null}
     * @throws JoranException if the underlying {@link SiftProcessor} throws it
     */
//     @SuppressWarnings("unchecked")
//     public Appender<E> buildAppender(Context context, String discriminatingValue) throws JoranException {
//         // 1. duplicate the model (this is where the static mock in the tests is applied)
//         Model duplicatedModel = Model.duplicate(this.siftModel);
//         // 2. obtain a processor (tests stub this method)
//         SiftProcessor<Object> sp = getSiftingModelProcessor(discriminatingValue);
//         // 3. set the context – may throw NPE if context is null (as verified by a test)
//         sp.setContext(context);
//         // 4. obtain the ModelInterpretationContext from the processor
//         ModelInterpretationContext mic = sp.getModelInterpretationContext();
//         // 5. add the substitution property – NPE is expected if discriminatingKey is null
//         mic.addSubstitutionProperty(this.discriminatingKey, discriminatingValue);
//         // 6. run the processor – may throw JoranException or other unchecked exceptions
//         sp.process(duplicatedModel);
//         // 7. retrieve the object map from the MIC
//         Map<String, Object> objectMap = mic.getObjectMap();
//         // 8. locate the appender bag – the tests expect NPEs for various error conditions
//         Object bagObject = objectMap.get(JoranConstants.APPENDER_BAG);
//         // The cast will produce ClassCastException if the type is wrong,
//         // and NullPointerException if the bag is missing or null.
//         Map<String, Appender<Object>> appenderBag = (Map<String, Appender<Object>>) bagObject;
//         // 9. return the first appender if any, otherwise null
//         for (Appender<Object> appender : appenderBag.values()) {
//             // first entry according to map iteration order
//             return appender;
//         }
//         return null;
//     }
}