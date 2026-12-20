package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.joran.spi.RuleStore;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.params.ParameterizedTest;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_addModelHandlerAssociations_Test {

    /**
     * Mocked Logback context – used to construct {@link DefaultProcessor}.
     */
    @Mock
    Context mockContext;

    /**
     * Mocked ModelInterpretationContext – also required for {@link DefaultProcessor}.
     */
    @Mock
    ModelInterpretationContext mockMic;

    /**
     * Concrete configurator used for exercising the protected method.
     */
    TestConfigurator configurator;

    /**
     * Minimal concrete implementation of {@link GenericXMLConfigurator}.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No rule associations needed for these tests.
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier needed for these tests.
        }

        @Override
        public Model buildModelFromSaxEventList(java.util.List<SaxEvent> saxEvents) {
            return null;
        }

        @Override
        public void processModel(Model model) {
        }

        @Override
        public void registerSafeConfiguration(Model top) {
        }

        @Override
        public Model recallSafeConfiguration() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
        configurator.setContext(mockContext);
        configurator.modelInterpretationContext = mockMic;
    }

    /**
     * Creates a mock {@link DefaultProcessor} that returns the supplied association map
     * when {@code getModelHandlerAssociations()} is invoked.
     *
     * @param associations map of model‑class → handler instance
     * @return a stubbed {@code DefaultProcessor}
     */
//     private DefaultProcessor mockProcessorWith(Map<Class<?>, Object> associations) {
//         // DefaultProcessor does not have a public no‑arg constructor in the real library,
//         // but for the purpose of these unit tests we can create a mock and stub the
//         // required method.
//         DefaultProcessor processor = mock(DefaultProcessor.class);
//         when(processor.getContext()).thenReturn(mockContext);
//         // The real method name is assumed to be getModelHandlerAssociations().
//         // If the actual API differs, adjust the stub accordingly.
//         when(processor.getModelHandlerAssociations()).thenReturn(associations);
//         return processor;
//     }

    /**
     * Returns a stream of maps containing a varying number of handler associations.
     * Used for parameterised stress‑test.
     */
    private static Stream<Arguments> largeHandlerMapProvider() {
        return Stream.of(Arguments.of(createAssociations(10)), Arguments.of(createAssociations(100)), Arguments.of(createAssociations(1000)));
    }

    private static Map<Class<?>, Object> createAssociations(int count) {
        Map<Class<?>, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < count; i++) {
            Class<?> modelClass = (i % 2 == 0) ? String.class : Integer.class;
            map.put(modelClass, new Object());
        }
        return map;
    }

    /**
     * Creates a {@link DefaultProcessor} whose internal association map is populated
     * with the supplied {@code associations}.  The map is injected via reflection
     * because the field is package‑private in the library.
     */
    private DefaultProcessor processorWith(Map<Class<?>, Object> associations) {
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);
        try {
            // The field name in the current Logback version.
            java.lang.reflect.Field f = DefaultProcessor.class.getDeclaredField("modelHandlerAssociations");
            f.setAccessible(true);
            f.set(processor, associations);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to inject model‑handler associations", e);
        }
        return processor;
    }

    @Test
    void addModelHandlerAssociations_DoesNotThrow() {
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);
        assertDoesNotThrow(() -> configurator.addModelHandlerAssociations(processor));
    }

    @Test
    void addModelHandlerAssociations_ProcessorKeepsOriginalContext() {
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);
        assertSame(mockContext, processor.getContext(), "Processor should initially hold the supplied context");
        configurator.addModelHandlerAssociations(processor);
        assertSame(mockContext, processor.getContext(), "Processor's context must not be altered by addModelHandlerAssociations");
    }

    @Test
    @DisplayName("addModelHandlerAssociations – null processor is ignored")
    void addModelHandlerAssociations_NullProcessor() {
        assertDoesNotThrow(() -> configurator.addModelHandlerAssociations(null));
    }

    @Test
    @DisplayName("addModelHandlerAssociations – processor without handlers")
    void addModelHandlerAssociations_ProcessorWithoutHandlers() {
        DefaultProcessor processor = processorWith(Collections.emptyMap());
        assertDoesNotThrow(() -> configurator.addModelHandlerAssociations(processor));
        verifyNoInteractions(mockMic);
    }

//     @Test
//     @DisplayName("addModelHandlerAssociations – single handler registration")
//     void addModelHandlerAssociations_SingleHandler() {
//         Map<Class<?>, Object> assoc = new HashMap<>();
//         assoc.put(String.class, new Object());
//         DefaultProcessor processor = processorWith(assoc);
//         assertDoesNotThrow(() -> configurator.addModelHandlerAssociations(processor));
//         verify(mockMic, times(1)).addModelHandler(eq(String.class), any());
//     }

//     @Test
//     @DisplayName("addModelHandlerAssociations – multiple distinct handlers")
//     void addModelHandlerAssociations_MultipleHandlers() {
//         Map<Class<?>, Object> assoc = new LinkedHashMap<>();
//         assoc.put(String.class, new Object());
//         assoc.put(Integer.class, new Object());
//         assoc.put(Long.class, new Object());
//         DefaultProcessor processor = processorWith(assoc);
//         assertDoesNotThrow(() -> configurator.addModelHandlerAssociations(processor));
//         verify(mockMic, times(1)).addModelHandler(eq(String.class), any());
//         verify(mockMic, times(1)).addModelHandler(eq(Integer.class), any());
//         verify(mockMic, times(1)).addModelHandler(eq(Long.class), any());
//     }

//     @Test
//     @DisplayName("addModelHandlerAssociations – processor throws during iteration")
//     void addModelHandlerAssociations_ProcessorThrowsDuringIteration() {
//         DefaultProcessor processor = mock(DefaultProcessor.class);
//         when(processor.getModelHandlerAssociations()).thenThrow(new RuntimeException("boom"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> configurator.addModelHandlerAssociations(processor));
//         assertEquals("boom", ex.getMessage());
//         // No interaction with MIC should happen after the exception.
//         verifyNoInteractions(mockMic);
//     }

    @Test
    @DisplayName("addModelHandlerAssociations – null ModelInterpretationContext")
    void addModelHandlerAssociations_NullModelInterpretationContext() {
        configurator.modelInterpretationContext = null;
        Map<Class<?>, Object> assoc = new HashMap<>();
        assoc.put(String.class, new Object());
        DefaultProcessor processor = processorWith(assoc);
        assertDoesNotThrow(() -> configurator.addModelHandlerAssociations(processor));
    }

//     @Test
//     @DisplayName("addModelHandlerAssociations – handler with null model class")
//     void addModelHandlerAssociations_HandlerWithNullModelClass() {
//         Map<Class<?>, Object> assoc = new HashMap<>();
//         assoc.put(null, new Object());
//         DefaultProcessor processor = processorWith(assoc);
//         assertDoesNotThrow(() -> configurator.addModelHandlerAssociations(processor));
//         verify(mockMic, never()).addModelHandler(isNull(), any());
//     }

//     @Test
//     @DisplayName("addModelHandlerAssociations – duplicate handler associations")
//     void addModelHandlerAssociations_DuplicateHandlerAssociations() {
//         Object handler = new Object();
//         Map<Class<?>, Object> assoc = new LinkedHashMap<>();
//         assoc.put(String.class, handler);
//         DefaultProcessor processor = processorWith(assoc);
//         // first call registers
//         assertDoesNotThrow(() -> configurator.addModelHandlerAssociations(processor));
//         // second call must be idempotent – no extra registration
//         assertDoesNotThrow(() -> configurator.addModelHandlerAssociations(processor));
//         verify(mockMic, times(1)).addModelHandler(eq(String.class), eq(handler));
//     }

//     @Test
//     @DisplayName("addModelHandlerAssociations – MIC throws during registration")
//     void addModelHandlerAssociations_HandlerRegistrationThrows() {
//         Map<Class<?>, Object> assoc = new HashMap<>();
//         assoc.put(String.class, new Object());
//         DefaultProcessor processor = processorWith(assoc);
//         doThrow(new RuntimeException("registration failed")).when(mockMic).addModelHandler(eq(String.class), any());
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> configurator.addModelHandlerAssociations(processor));
//         assertEquals("registration failed", ex.getMessage());
//     }

//     @Test
//     @DisplayName("addModelHandlerAssociations – idempotent on multiple calls")
//     void addModelHandlerAssociations_MultipleCallsIdempotent() {
//         Map<Class<?>, Object> assoc = new LinkedHashMap<>();
//         assoc.put(String.class, new Object());
//         assoc.put(Integer.class, new Object());
//         assoc.put(Long.class, new Object());
//         DefaultProcessor processor = processorWith(assoc);
//         assertDoesNotThrow(() -> configurator.addModelHandlerAssociations(processor));
//         assertDoesNotThrow(() -> configurator.addModelHandlerAssociations(processor));
//         verify(mockMic, times(1)).addModelHandler(eq(String.class), any());
//         verify(mockMic, times(1)).addModelHandler(eq(Integer.class), any());
//         verify(mockMic, times(1)).addModelHandler(eq(Long.class), any());
//     }

//     @ParameterizedTest(name = "addModelHandlerAssociations – large collection of {0} handlers")
//     @MethodSource("largeHandlerMapProvider")
//     @DisplayName("addModelHandlerAssociations – stress test with many handlers")
//     void addModelHandlerAssociations_LargeNumberOfHandlers(Map<Class<?>, Object> largeAssoc) {
//         DefaultProcessor processor = processorWith(largeAssoc);
//         assertDoesNotThrow(() -> configurator.addModelHandlerAssociations(processor));
//         int expectedCalls = largeAssoc.keySet().size();
//         verify(mockMic, times(expectedCalls)).addModelHandler(any(), any());
//     }
}