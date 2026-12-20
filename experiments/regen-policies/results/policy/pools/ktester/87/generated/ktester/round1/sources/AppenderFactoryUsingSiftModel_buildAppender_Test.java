package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.mockito.InOrder;
import java.lang.reflect.Field;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class AppenderFactoryUsingSiftModel_buildAppender_Test {

    // ----- collaborators ----------------------------------------------------
    private Context mockContext;

    private ModelInterpretationContext mockParentMic;

    private Model mockSiftModel;

    // mic returned by SiftProcessor
    private ModelInterpretationContext mockMic;

    // generic type not relevant for test
    private SiftProcessor<Object> mockSiftProcessor;

    private AppenderFactoryUsingSiftModel<Object> factory;

    private static final String DISCRIMINATING_KEY = "myKey";

    // ----- static mocking for Model.duplicate -------------------------------
    private MockedStatic<Model> modelStaticMock;

    @BeforeEach
    void setupBeforeEach() {
        // Mocks for the constructor arguments
        mockContext = mock(Context.class);
        mockParentMic = mock(ModelInterpretationContext.class);
        when(mockParentMic.getContext()).thenReturn(mockContext);
        mockSiftModel = mock(Model.class);
        mockMic = mock(ModelInterpretationContext.class);
        mockSiftProcessor = mock(SiftProcessor.class);
        // Spy the factory so we can stub the protected getSiftingModelProcessor method
        factory = spy(new AppenderFactoryUsingSiftModel<>(mockParentMic, mockSiftModel, DISCRIMINATING_KEY));
        // Stub the factory to return our mock processor
        doReturn(mockSiftProcessor).when(factory).getSiftingModelProcessor(anyString());
        // Stub processor behaviour
        when(mockSiftProcessor.getModelInterpretationContext()).thenReturn(mockMic);
        doNothing().when(mockSiftProcessor).setContext(any(Context.class));
        doNothing().when(mockSiftProcessor).process(any(Model.class));
        // Mock the static Model.duplicate(...) call – it returns a dummy Model instance
        modelStaticMock = Mockito.mockStatic(Model.class);
        Model dummyDuplicate = mock(Model.class);
        modelStaticMock.when(() -> Model.duplicate(mockSiftModel)).thenReturn(dummyDuplicate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock
        if (modelStaticMock != null) {
            modelStaticMock.close();
        }
        // Reset interactions to avoid cross‑test contamination
        reset(mockContext, mockParentMic, mockSiftModel, mockMic, mockSiftProcessor, factory);
    }

    @Test
    void buildAppender_returnsAppenderWhenBagIsNotEmpty() throws JoranException {
        // ----- GIVEN -------------------------------------------------------
        // Prepare an appender bag containing a single mock appender
        Appender<Object> mockAppender = mock(Appender.class);
        Map<String, Appender<Object>> appenderBag = new HashMap<>();
        appenderBag.put("someKey", mockAppender);
        // mic.getObjectMap() must return a map that contains the APPENDER_BAG entry
        Map<String, Object> micObjectMap = new HashMap<>();
        micObjectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        when(mockMic.getObjectMap()).thenReturn(micObjectMap);
        // ----- WHEN --------------------------------------------------------
        Appender<Object> result = factory.buildAppender(mockContext, "value1");
        // ----- THEN --------------------------------------------------------
        assertNotNull(result, "Appender should be returned when the bag is non‑empty");
        assertSame(mockAppender, result, "Returned appender must be the one stored in the bag");
        // Verify that the processor was invoked with the right arguments
        verify(mockSiftProcessor).setContext(mockContext);
        verify(mockSiftProcessor).process(any(Model.class));
        verify(mockMic).addSubstitutionProperty(DISCRIMINATING_KEY, "value1");
    }

    @Test
    void buildAppender_returnsNullWhenBagIsEmpty() throws JoranException {
        // ----- GIVEN -------------------------------------------------------
        // Empty appender bag
        Map<String, Appender<Object>> emptyBag = new HashMap<>();
        Map<String, Object> micObjectMap = new HashMap<>();
        micObjectMap.put(JoranConstants.APPENDER_BAG, emptyBag);
        when(mockMic.getObjectMap()).thenReturn(micObjectMap);
        // ----- WHEN --------------------------------------------------------
        Appender<Object> result = factory.buildAppender(mockContext, "value2");
        // ----- THEN --------------------------------------------------------
        assertNull(result, "Appender should be null when the bag is empty");
        verify(mockSiftProcessor).setContext(mockContext);
        verify(mockSiftProcessor).process(any(Model.class));
        verify(mockMic).addSubstitutionProperty(DISCRIMINATING_KEY, "value2");
    }

    @Test
    void buildAppender_multipleAppendersReturnsFirst() throws JoranException {
        // ----- GIVEN -------------------------------------------------------
        Appender<Object> mockAppenderA = mock(Appender.class);
        Appender<Object> mockAppenderB = mock(Appender.class);
        // LinkedHashMap preserves insertion order → first entry will be returned
        Map<String, Appender<Object>> appenderBag = new LinkedHashMap<>();
        appenderBag.put("A", mockAppenderA);
        appenderBag.put("B", mockAppenderB);
        Map<String, Object> micObjectMap = new HashMap<>();
        micObjectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        when(mockMic.getObjectMap()).thenReturn(micObjectMap);
        // ----- WHEN --------------------------------------------------------
        Appender<Object> result = factory.buildAppender(mockContext, "multi");
        // ----- THEN --------------------------------------------------------
        assertNotNull(result);
        assertSame(mockAppenderA, result, "When multiple appenders exist, the first one should be returned");
    }

    @Test
    void buildAppender_addsSubstitutionPropertyBeforeProcessing() throws JoranException {
        // ----- GIVEN -------------------------------------------------------
        // Prepare a non‑empty bag to avoid early return
        Appender<Object> mockAppender = mock(Appender.class);
        Map<String, Appender<Object>> appenderBag = new HashMap<>();
        appenderBag.put("k", mockAppender);
        Map<String, Object> micObjectMap = new HashMap<>();
        micObjectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        when(mockMic.getObjectMap()).thenReturn(micObjectMap);
        // Use InOrder to verify call ordering
        InOrder inOrder = inOrder(mockMic, mockSiftProcessor);
        // ----- WHEN --------------------------------------------------------
        factory.buildAppender(mockContext, "key123");
        // ----- THEN --------------------------------------------------------
        inOrder.verify(mockMic).addSubstitutionProperty(DISCRIMINATING_KEY, "key123");
        inOrder.verify(mockSiftProcessor).process(any(Model.class));
    }

    @Test
    void buildAppender_nullDiscriminatingValue_throwsNullPointerException() {
        // ----- GIVEN -------------------------------------------------------
        // Force getSiftingModelProcessor to throw NPE when argument is null
        doThrow(new NullPointerException("discriminatingValue is null")).when(factory).getSiftingModelProcessor(isNull());
        // ----- WHEN & THEN ------------------------------------------------
        assertThrows(NullPointerException.class, () -> factory.buildAppender(mockContext, null), "Passing null discriminatingValue should result in NullPointerException");
    }

    @Test
    void buildAppender_nullContext_throwsNullPointerException() {
        // ----- GIVEN -------------------------------------------------------
        // make setContext throw NPE when a null context is supplied
        doThrow(new NullPointerException("context is null")).when(mockSiftProcessor).setContext(isNull());
        // ----- WHEN & THEN ------------------------------------------------
        assertThrows(NullPointerException.class, () -> factory.buildAppender(null, "any"), "Passing null context should propagate NullPointerException from SiftProcessor");
    }

    @Test
    void buildAppender_siftProcessorIsNull_throwsNullPointerException() {
        // ----- GIVEN -------------------------------------------------------
        doReturn(null).when(factory).getSiftingModelProcessor(anyString());
        // ----- WHEN & THEN ------------------------------------------------
        assertThrows(NullPointerException.class, () -> factory.buildAppender(mockContext, "valid"), "If getSiftingModelProcessor returns null, a NullPointerException is expected");
    }

    @Test
    void buildAppender_modelInterpretationContextIsNull_throwsNullPointerException() {
        // ----- GIVEN -------------------------------------------------------
        when(mockSiftProcessor.getModelInterpretationContext()).thenReturn(null);
        // ----- WHEN & THEN ------------------------------------------------
        assertThrows(NullPointerException.class, () -> factory.buildAppender(mockContext, "valid"), "A null ModelInterpretationContext should cause NPE when used");
    }

    @Test
    void buildAppender_siftModelIsNull_throwsNullPointerException() {
        // ----- GIVEN -------------------------------------------------------
        // Create a fresh factory with a null siftModel
        AppenderFactoryUsingSiftModel<Object> factoryWithNullModel = spy(new AppenderFactoryUsingSiftModel<>(mockParentMic, null, DISCRIMINATING_KEY));
        doReturn(mockSiftProcessor).when(factoryWithNullModel).getSiftingModelProcessor(anyString());
        when(mockSiftProcessor.getModelInterpretationContext()).thenReturn(mockMic);
        // Adjust static mock to throw NPE when duplicate(null) is called
        modelStaticMock.when(() -> Model.duplicate(null)).thenThrow(new NullPointerException("siftModel is null"));
        // ----- WHEN & THEN ------------------------------------------------
        assertThrows(NullPointerException.class, () -> factoryWithNullModel.buildAppender(mockContext, "valid"), "Calling Model.duplicate with a null siftModel should throw NullPointerException");
    }

    @Test
    void buildAppender_objectMapIsNull_throwsNullPointerException() {
        // ----- GIVEN -------------------------------------------------------
        when(mockMic.getObjectMap()).thenReturn(null);
        // ----- WHEN & THEN ------------------------------------------------
        assertThrows(NullPointerException.class, () -> factory.buildAppender(mockContext, "valid"), "If ModelInterpretationContext.getObjectMap() returns null, NPE is expected");
    }

    @Test
    void buildAppender_appenderBagMissing_throwsNullPointerException() {
        // ----- GIVEN -------------------------------------------------------
        // Object map exists but does NOT contain APPENDER_BAG entry (null value)
        Map<String, Object> micObjectMap = new HashMap<>();
        micObjectMap.put("someOtherKey", new Object());
        when(mockMic.getObjectMap()).thenReturn(micObjectMap);
        // ----- WHEN & THEN ------------------------------------------------
        assertThrows(NullPointerException.class, () -> factory.buildAppender(mockContext, "valid"), "Missing APPENDER_BAG entry should lead to NullPointerException");
    }

    @Test
    void buildAppender_processThrowsJoranException_propagates() throws JoranException {
        // ----- GIVEN -------------------------------------------------------
        JoranException je = new JoranException("process failure");
        doThrow(je).when(mockSiftProcessor).process(any(Model.class));
        // ----- WHEN & THEN ------------------------------------------------
        JoranException thrown = assertThrows(JoranException.class, () -> factory.buildAppender(mockContext, "valid"), "JoranException from process should be propagated");
        assertSame(je, thrown);
    }

    @Test
    void buildAppender_discriminatingKeyIsNull_throwsNullPointerException() throws Exception {
        // ----- GIVEN -------------------------------------------------------
        // Use reflection to set the private field discriminatingKey to null
        Field keyField = AppenderFactoryUsingSiftModel.class.getDeclaredField("discriminatingKey");
        keyField.setAccessible(true);
        keyField.set(factory, null);
        // mic.addSubstitutionProperty should throw NPE when key is null
        doThrow(new NullPointerException("key is null")).when(mockMic).addSubstitutionProperty(isNull(), anyString());
        // ----- WHEN & THEN ------------------------------------------------
        assertThrows(NullPointerException.class, () -> factory.buildAppender(mockContext, "valid"), "Null discriminatingKey should cause NullPointerException inside addSubstitutionProperty");
    }
}
