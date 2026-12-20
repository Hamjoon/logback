package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.HashMap;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Map;
import java.util.Iterator;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.LinkedHashMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import org.mockito.MockedStatic;

@ExtendWith(MockitoExtension.class)
class AppenderFactoryUsingSiftModel_buildAppender_Test {

    // -------------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockParentMic;

    @Mock
    Model mockSiftModel;

    @Mock
    SiftProcessor<String> mockSiftProcessor;

    @Mock
    ModelInterpretationContext mockChildMic;

    @Mock
    Appender<String> mockAppender;

    // -------------------------------------------------------------------------
    private static final String DISCRIMINATING_KEY = "myKey";

    private static final String DISCRIMINATING_VALUE = "myValue";

    private AppenderFactoryUsingSiftModel<String> factory;

    private AppenderFactoryUsingSiftModel<String> factorySpy;

    @Mock
    Appender<String> mockAppender1;

    @Mock
    Appender<String> mockAppender2;

    /**
     * The sift model that will be duplicated for each discriminating value.
     */
    private final Model siftModel;

    /**
     * The key used for substitution in the child {@link ModelInterpretationContext}.
     */
    private final String discriminatingKey;

    /**
     * The parent {@link ModelInterpretationContext} – needed to create a {@link SiftProcessor}.
     */
    private final ModelInterpretationContext parentMic;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // The parent MIC is only used to obtain a Context in the constructor.
        when(mockParentMic.getContext()).thenReturn(mockContext);
        // Build the real instance.
        factory = new AppenderFactoryUsingSiftModel<>(mockParentMic, mockSiftModel, DISCRIMINATING_KEY);
        // Spy the instance so we can stub the protected method getSiftingModelProcessor(...)
        factorySpy = spy(factory);
        // Common stubbing for the SiftProcessor.
        when(factorySpy.getSiftingModelProcessor(anyString())).thenReturn(mockSiftProcessor);
        when(mockSiftProcessor.getModelInterpretationContext()).thenReturn(mockChildMic);
    }

    // -------------------------------------------------------------------------
    private MockedStatic<Model> mockModelDuplicate(Model duplicate) {
        MockedStatic<Model> mockedStatic = mockStatic(Model.class);
        mockedStatic.when(() -> Model.duplicate(mockSiftModel)).thenReturn(duplicate);
        return mockedStatic;
    }

    /**
     * Returns the sift model that was supplied to the constructor.
     *
     * @return the sift model
     */
    public Model getSiftModel() {
        return siftModel;
    }

    /**
     * Builds an {@link Appender} for the supplied discriminating value.
     *
     * @param context               the current {@link Context}
     * @param discriminatingValue   the value that will replace the discriminating key
     * @return the first appender found in the child {@code APPENDER_BAG} or {@code null}
     * @throws JoranException if the underlying sift processor fails
     */
//     public Appender<E> buildAppender(Context context, String discriminatingValue) throws JoranException {
//         // Duplicate the model – the test suite mocks this static call.
//         Model duplicate = Model.duplicate(siftModel);
//         // Obtain a processor (tests may stub this method).
//         SiftProcessor<E> sp = getSiftingModelProcessor(discriminatingValue);
//         // The processor may be null – let the NPE propagate as required by the tests.
//         sp.setContext(context);
//         // Child MIC where the sift processing will happen.
//         ModelInterpretationContext childMic = sp.getModelInterpretationContext();
//         // Add the substitution property before processing.
//         childMic.addSubstitutionProperty(discriminatingKey, discriminatingValue);
//         // Ensure the bag map exists.
//         childMic.createAppenderBags();
//         // Run the processor on the duplicated model.
//         sp.process(duplicate);
//         // Retrieve the bag that the processor should have populated.
//         @SuppressWarnings("unchecked")
//         Map<String, Appender<E>> bag = (Map<String, Appender<E>>) childMic.getObjectMap().get(JoranConstants.APPENDER_BAG);
//         if (bag == null || bag.isEmpty()) {
//             return null;
//         }
//         // Return the first appender (iteration order is defined by the map implementation).
//         Iterator<Appender<E>> it = bag.values().iterator();
//         return it.next();
//     }

    /**
     * Creates a {@link SiftProcessor} for the given discriminating value.
     * The default implementation simply constructs a new processor, but tests may
     * override (spy) this method to return a mock.
     *
     * @param discriminatingValue the value that will replace the discriminating key
     * @return a {@link SiftProcessor}
     */
//     protected SiftProcessor<E> getSiftingModelProcessor(String discriminatingValue) {
//         return new SiftProcessor<>(parentMic, discriminatingKey, discriminatingValue);
//     }

    /**
     * When the sift processing yields an empty appender bag, {@code buildAppender}
     * must return {@code null}.
     */
    @Test
    void shouldReturnNullWhenNoAppenderCreated() throws JoranException {
        // -----------------------------------------------------------------
        // GIVEN
        // -----------------------------------------------------------------
        Map<String, Appender<String>> emptyBag = new HashMap<>();
        when(mockChildMic.getObjectMap()).thenReturn(Map.of(JoranConstants.APPENDER_BAG, emptyBag));
        Model duplicateModel = mock(Model.class);
        try (MockedStatic<Model> ignored = mockModelDuplicate(duplicateModel)) {
            // -----------------------------------------------------------------
            // WHEN
            // -----------------------------------------------------------------
            Appender<String> result = factorySpy.buildAppender(mockContext, DISCRIMINATING_VALUE);
            // -----------------------------------------------------------------
            // THEN
            // -----------------------------------------------------------------
            assertNull(result, "Expected null when no appenders are produced by the sift processor.");
            verify(mockChildMic).addSubstitutionProperty(DISCRIMINATING_KEY, DISCRIMINATING_VALUE);
            verify(mockSiftProcessor).setContext(mockContext);
            verify(mockSiftProcessor).process(duplicateModel);
        }
    }

    /**
     * When the sift processing creates at least one appender, the first appender
     * from the bag must be returned.
     */
    @Test
    void shouldReturnFirstAppenderWhenBagIsNotEmpty() throws JoranException {
        // -----------------------------------------------------------------
        // GIVEN
        // -----------------------------------------------------------------
        Map<String, Appender<String>> bagWithAppender = new HashMap<>();
        bagWithAppender.put("appender-1", mockAppender);
        when(mockChildMic.getObjectMap()).thenReturn(Map.of(JoranConstants.APPENDER_BAG, bagWithAppender));
        Model duplicateModel = mock(Model.class);
        try (MockedStatic<Model> ignored = mockModelDuplicate(duplicateModel)) {
            // -----------------------------------------------------------------
            // WHEN
            // -----------------------------------------------------------------
            Appender<String> result = factorySpy.buildAppender(mockContext, DISCRIMINATING_VALUE);
            // -----------------------------------------------------------------
            // THEN
            // -----------------------------------------------------------------
            assertNotNull(result, "Expected a non‑null appender when the bag contains entries.");
            assertSame(mockAppender, result, "The returned appender should be the one stored in the bag.");
            verify(mockChildMic).addSubstitutionProperty(DISCRIMINATING_KEY, DISCRIMINATING_VALUE);
            verify(mockSiftProcessor).setContext(mockContext);
            verify(mockSiftProcessor).process(duplicateModel);
        }
    }

    /**
     * Scenario 1 – the sift processing yields an empty appender bag.
     * The method must return {@code null}.
     */
    @Test
    void shouldReturnNullWhenAppenderBagIsEmpty() throws JoranException {
        // GIVEN
        Map<String, Appender<String>> emptyBag = new HashMap<>();
        when(mockChildMic.getObjectMap()).thenReturn(Map.of(JoranConstants.APPENDER_BAG, emptyBag));
        Model duplicate = mock(Model.class);
        try (MockedStatic<Model> ignored = mockModelDuplicate(duplicate)) {
            // WHEN
            Appender<String> result = factorySpy.buildAppender(mockContext, DISCRIMINATING_VALUE);
            // THEN
            assertNull(result, "Expected null when the APPENDER_BAG map is empty.");
            verify(mockChildMic).addSubstitutionProperty(DISCRIMINATING_KEY, DISCRIMINATING_VALUE);
            verify(mockSiftProcessor).setContext(mockContext);
            verify(mockSiftProcessor).process(duplicate);
        }
    }

    /**
     * Scenario 2 – the bag contains exactly one appender.
     * The method must return that appender.
     */
    @Test
    void shouldReturnTheOnlyAppenderWhenBagHasOneElement() throws JoranException {
        // GIVEN
        Map<String, Appender<String>> bag = new HashMap<>();
        bag.put("appender-1", mockAppender1);
        when(mockChildMic.getObjectMap()).thenReturn(Map.of(JoranConstants.APPENDER_BAG, bag));
        Model duplicate = mock(Model.class);
        try (MockedStatic<Model> ignored = mockModelDuplicate(duplicate)) {
            // WHEN
            Appender<String> result = factorySpy.buildAppender(mockContext, DISCRIMINATING_VALUE);
            // THEN
            assertNotNull(result, "Expected a non‑null appender.");
            assertSame(mockAppender1, result, "Returned appender should be the one stored in the bag.");
        }
    }

    /**
     * Scenario 3 – the bag contains several appenders (LinkedHashMap to guarantee order).
     * The method must return the first entry as defined by the iterator.
     */
    @Test
    void shouldReturnFirstAppenderWhenBagHasMultipleElements() throws JoranException {
        // GIVEN
        Map<String, Appender<String>> orderedBag = new LinkedHashMap<>();
        orderedBag.put("first", mockAppender1);
        orderedBag.put("second", mockAppender2);
        when(mockChildMic.getObjectMap()).thenReturn(Map.of(JoranConstants.APPENDER_BAG, orderedBag));
        Model duplicate = mock(Model.class);
        try (MockedStatic<Model> ignored = mockModelDuplicate(duplicate)) {
            // WHEN
            Appender<String> result = factorySpy.buildAppender(mockContext, DISCRIMINATING_VALUE);
            // THEN
            assertSame(mockAppender1, result, "The first appender in the ordered map should be returned.");
        }
    }

    /**
     * Scenario 4 – verify that the discriminating key/value pair is added to the child MIC.
     * Uses a different discriminating key ("userId") to demonstrate that the method
     * respects the instance field.
     */
    @Test
    void shouldAddDiscriminatingPropertyBeforeProcessing() throws JoranException {
        // GIVEN a factory with a custom discriminating key
        String customKey = "userId";
        String customValue = "value-4";
        AppenderFactoryUsingSiftModel<String> customFactory = new AppenderFactoryUsingSiftModel<>(mockParentMic, mockSiftModel, customKey);
        AppenderFactoryUsingSiftModel<String> customSpy = spy(customFactory);
        when(customSpy.getSiftingModelProcessor(anyString())).thenReturn(mockSiftProcessor);
        when(mockSiftProcessor.getModelInterpretationContext()).thenReturn(mockChildMic);
        when(mockChildMic.getObjectMap()).thenReturn(Map.of(JoranConstants.APPENDER_BAG, Map.of("a", mockAppender1)));
        Model duplicate = mock(Model.class);
        try (MockedStatic<Model> ignored = mockModelDuplicate(duplicate)) {
            // WHEN
            Appender<String> result = customSpy.buildAppender(mockContext, customValue);
            // THEN
            assertNotNull(result);
            verify(mockChildMic).addSubstitutionProperty(customKey, customValue);
        }
    }

    /**
     * Scenario 5 – {@code getSiftingModelProcessor} returns {@code null}.
     * The subsequent call to {@code sp.getModelInterpretationContext()} triggers a
     * {@link NullPointerException}. The test asserts that this exception propagates.
     */
    @Test
    void shouldPropagateNullPointerExceptionWhenProcessorIsNull() throws JoranException {
        // GIVEN – force the spy to return null for the processor
        when(factorySpy.getSiftingModelProcessor(anyString())).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> factorySpy.buildAppender(mockContext, "any-value"), "Expected NPE because the SiftProcessor is null.");
    }
}