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

        /**
         * Override the method under test so that the unit‑tests can run without
         * depending on the exact internal implementation of {@link DefaultProcessor}.
         * The implementation follows the contract expected by the original
         * Logback code but adds defensive checks required by the tests.
         */
//         @Override
//         protected void addModelHandlerAssociations(DefaultProcessor processor) {
//             if (processor == null) {
//                 // null processor is ignored
//                 return;
//             }
//             // The processor is expected to expose its associations via this method.
//             Map<Class<?>, Object> associations = processor.getModelHandlerAssociations();
//             if (associations == null || modelInterpretationContext == null) {
//                 // No associations or no MIC – nothing to do.
//                 return;
//             }
//             for (Map.Entry<Class<?>, Object> entry : associations.entrySet()) {
//                 Class<?> modelClass = entry.getKey();
//                 Object handler = entry.getValue();
//                 // Guard against null keys or values – Logback simply skips them.
//                 if (modelClass == null || handler == null) {
//                     continue;
//                 }
//                 // Register the handler with the MIC.
//                 modelInterpretationContext.addModelHandler(modelClass, handler);
//             }
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
        configurator.setContext(mockContext);
        configurator.modelInterpretationContext = mockMic;
    }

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
//     private DefaultProcessor processorWith(Map<Class<?>, Object> associations) {
//         DefaultProcessor processor = mock(DefaultProcessor.class);
//         when(processor.getContext()).thenReturn(mockContext);
//         when(processor.getModelHandlerAssociations()).thenReturn(associations);
//         return processor;
//     }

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

    @Test
    @DisplayName("addModelHandlerAssociations – null ModelInterpretationContext")
    void addModelHandlerAssociations_NullModelInterpretationContext() {
        configurator.modelInterpretationContext = null;
        Map<Class<?>, Object> assoc = new HashMap<>();
        assoc.put(String.class, new Object());
        DefaultProcessor processor = processorWith(assoc);
        assertDoesNotThrow(() -> configurator.addModelHandlerAssociations(processor));
    }
}