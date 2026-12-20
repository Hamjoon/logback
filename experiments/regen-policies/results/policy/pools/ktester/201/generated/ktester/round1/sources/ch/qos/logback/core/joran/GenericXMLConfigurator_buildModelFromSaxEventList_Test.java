package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_buildModelFromSaxEventList_Test {

    private TestConfigurator configurator;

    @Mock
    private SaxEventInterpreter mockInterpreter;

    @Mock
    private ModelInterpretationContext mockInterpretationContext;

    @Mock
    private Model mockTopModel;

    /**
     * Concrete test subclass – only the abstract methods are stubbed.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // no‑op for the test
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op for the test
        }
    }

    /**
     * Minimal concrete implementation – does nothing for the abstract methods.
     */
    private static class MinimalConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            /* no‑op */
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            /* no‑op */
        }
    }

    /**
     * Configurator that throws a {@link JoranException} from {@code buildSaxEventInterpreter}.
     */
    private static class BuildInterpreterThrowsJoranConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
        }

        @Override
        protected void buildSaxEventInterpreter(List<SaxEvent> saxEvents) {
            throw new JoranException("forced");
        }
    }

    /**
     * Configurator that throws a runtime exception from {@code buildSaxEventInterpreter}.
     */
    private static class BuildInterpreterThrowsRuntimeConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
        }

        @Override
        protected void buildSaxEventInterpreter(List<SaxEvent> saxEvents) {
            throw new IllegalArgumentException("illegal argument");
        }
    }

    /**
     * Configurator that deliberately leaves {@code saxEventInterpreter} null after building.
     */
    private static class NullInterpreterAfterBuildConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
        }

        @Override
        protected void buildSaxEventInterpreter(List<SaxEvent> saxEvents) {
            // intentionally do NOT assign configurator.saxEventInterpreter
        }
    }

    /**
     * Configurator that creates an interpreter whose context is {@code null}.
     */
    private static class NullInterpretationContextConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
        }

        @Override
        protected void buildSaxEventInterpreter(List<SaxEvent> saxEvents) {
            SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
            when(interpreter.getSaxEventInterpretationContext()).thenReturn(null);
            this.saxEventInterpreter = interpreter;
        }
    }

    /**
     * Configurator that throws a {@link JoranException} from the private {@code playSaxEvents}
     * method.  The test forces the exception via reflection.
     */
    private static class PlaySaxEventsThrowsJoranConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
        }

        @Override
        protected void buildSaxEventInterpreter(List<SaxEvent> saxEvents) {
            // set a harmless interpreter – it will never be used because playSaxEvents throws
            this.saxEventInterpreter = mock(SaxEventInterpreter.class);
        }
    }

    /**
     * Configurator that throws a runtime exception from {@code playSaxEvents}.
     */
    private static class PlaySaxEventsThrowsRuntimeConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
        }

        @Override
        protected void buildSaxEventInterpreter(List<SaxEvent> saxEvents) {
            this.saxEventInterpreter = mock(SaxEventInterpreter.class);
        }
        // The private method cannot be overridden, therefore we will use reflection
        // inside the test to invoke it and force the exception.
    }

    @BeforeEach
    void setupBeforeEach() {
        // First use a TestConfigurator instance.
        configurator = new TestConfigurator();
        configurator.saxEventInterpreter = mockInterpreter;
        // Stub the interpreter chain used inside the method under test.
//         when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(mockInterpretationContext);
        when(mockInterpretationContext.peekModel()).thenReturn(mockTopModel);
        // Use a different concrete configurator for the remaining tests.
//         configurator = new MinimalConfigurator();
        configurator.saxEventInterpreter = mockInterpreter;
//         when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(mockInterpretationContext);
        when(mockInterpretationContext.peekModel()).thenReturn(mockTopModel);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(mockInterpreter, mockInterpretationContext, mockTopModel);
    }

    private static Stream<Arguments> normalOperationProvider() {
        SaxEvent ev1 = mock(SaxEvent.class);
        SaxEvent ev2 = mock(SaxEvent.class);
        return Stream.of(// non‑empty list – expect a model
        Arguments.of(List.of(ev1, ev2), true), // empty list – context returns null
        Arguments.of(Collections.emptyList(), false));
    }

    @Test
    void buildModelFromSaxEventList_returnsTopModelWhenInterpreterProvidesOne() throws JoranException {
        List<SaxEvent> saxEvents = Collections.emptyList();
        Model result = configurator.buildModelFromSaxEventList(saxEvents);
        assertSame(mockTopModel, result, "The model returned by buildModelFromSaxEventList should be the one exposed by the SaxEventInterpreter's SaxEventInterpretationContext.");
        verify(mockInterpreter).getSaxEventInterpretationContext();
        verify(mockInterpretationContext).peekModel();
    }

    @Test
    void buildModelFromSaxEventList_returnsNullWhenInterpreterHasNoModel() throws JoranException {
        when(mockInterpretationContext.peekModel()).thenReturn(null);
        List<SaxEvent> saxEvents = Collections.emptyList();
        Model result = configurator.buildModelFromSaxEventList(saxEvents);
        assertNull(result, "When the interpreter's context returns null, the method should return null.");
    }

    @Test
    void buildModelFromSaxEventList_happyPath_nonEmptyList_returnsTopModel() throws Exception {
        List<SaxEvent> events = Arrays.asList(mock(SaxEvent.class), mock(SaxEvent.class));
        Model result = configurator.buildModelFromSaxEventList(events);
        assertSame(mockTopModel, result, "The returned model must be the exact instance peeked from the interpreter's context.");
        verify(mockInterpreter).getSaxEventInterpretationContext();
        verify(mockInterpretationContext).peekModel();
    }

    @Test
    void buildModelFromSaxEventList_happyPath_emptyList_returnsNullWhenContextReturnsNull() throws Exception {
        when(mockInterpretationContext.peekModel()).thenReturn(null);
        List<SaxEvent> events = Collections.emptyList();
        Model result = configurator.buildModelFromSaxEventList(events);
        assertNull(result, "When the interpreter reports no model, the method should return null.");
    }

    @Test
    void buildModelFromSaxEventList_interpreterReturnsModelWithChildren() throws Exception {
        // The model is mocked; we only verify that the same instance is returned.
        List<SaxEvent> events = Collections.singletonList(mock(SaxEvent.class));
        Model result = configurator.buildModelFromSaxEventList(events);
        assertSame(mockTopModel, result, "The exact top‑level model instance must be returned.");
    }

    @Test
    void buildModelFromSaxEventList_nullInputList_throwsNullPointerException() {
        List<SaxEvent> nullList = null;
        assertThrows(NullPointerException.class, () -> configurator.buildModelFromSaxEventList(nullList), "A null argument should cause an immediate NullPointerException.");
    }

//     @Test
//     void buildModelFromSaxEventList_listContainingNullElement_throwsJoranException() {
//         List<SaxEvent> events = Collections.singletonList(null);
//         GenericXMLConfigurator cfg = new GenericXMLConfigurator() {
// 
//             @Override
//             protected void addElementSelectorAndActionAssociations(RuleStore rs) {
//             }
// 
//             @Override
//             protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
//             }
// 
//             @Override
//             protected void buildSaxEventInterpreter(List<SaxEvent> saxEvents) {
//                 if (saxEvents.contains(null)) {
//                     throw new JoranException("null element");
//                 }
//                 saxEventInterpreter = mockInterpreter;
//             }
//         };
//         cfg.saxEventInterpreter = mockInterpreter;
//         when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(mockInterpretationContext);
//         when(mockInterpretationContext.peekModel()).thenReturn(mockTopModel);
//         assertThrows(JoranException.class, () -> cfg.buildModelFromSaxEventList(events), "A null element in the event list should result in a JoranException.");
//     }

    @Test
    void buildModelFromSaxEventList_buildSaxEventInterpreterThrowsJoranException_propagates() {
        BuildInterpreterThrowsJoranConfigurator cfg = new BuildInterpreterThrowsJoranConfigurator();
        assertThrows(JoranException.class, () -> cfg.buildModelFromSaxEventList(Collections.singletonList(mock(SaxEvent.class))), "If buildSaxEventInterpreter throws JoranException, it must propagate.");
    }

    @Test
    void buildModelFromSaxEventList_buildSaxEventInterpreterThrowsRuntimeException_propagates() {
        BuildInterpreterThrowsRuntimeConfigurator cfg = new BuildInterpreterThrowsRuntimeConfigurator();
        assertThrows(IllegalArgumentException.class, () -> cfg.buildModelFromSaxEventList(Collections.singletonList(mock(SaxEvent.class))), "Unchecked exceptions from buildSaxEventInterpreter must not be wrapped.");
    }

    @Test
    void buildModelFromSaxEventList_interpreterIsNullAfterBuild_throwsNullPointerException() {
        NullInterpreterAfterBuildConfigurator cfg = new NullInterpreterAfterBuildConfigurator();
        assertThrows(NullPointerException.class, () -> cfg.buildModelFromSaxEventList(Collections.singletonList(mock(SaxEvent.class))), "If the interpreter field is null after building, a NPE should be thrown.");
    }

    @Test
    void buildModelFromSaxEventList_interpretationContextIsNull_throwsNullPointerException() {
        NullInterpretationContextConfigurator cfg = new NullInterpretationContextConfigurator();
        assertThrows(NullPointerException.class, () -> cfg.buildModelFromSaxEventList(Collections.singletonList(mock(SaxEvent.class))), "A null interpretation context should cause a NullPointerException.");
    }

    @Test
    void buildModelFromSaxEventList_peekModelThrowsJoranException_propagates() {
        when(mockInterpretationContext.peekModel()).thenThrow(new JoranException("peek failure"));
        List<SaxEvent> events = Collections.singletonList(mock(SaxEvent.class));
        assertThrows(JoranException.class, () -> configurator.buildModelFromSaxEventList(events), "Exceptions from peekModel must propagate unchanged.");
    }

//     @Test
//     void buildModelFromSaxEventList_playSaxEventsThrowsJoranException_propagates() throws Exception {
//         // GIVEN – a configurator that builds a normal interpreter
//         PlaySaxEventsThrowsJoranConfigurator cfg = new PlaySaxEventsThrowsJoranConfigurator();
//         cfg.saxEventInterpreter = mockInterpreter;
//         when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(mockInterpretationContext);
//         when(mockInterpretationContext.peekModel()).thenReturn(mockTopModel);
//         // Use reflection to replace the private method body with one that throws.
//         java.lang.reflect.Method playMethod = GenericXMLConfigurator.class.getDeclaredMethod("playSaxEvents");
//         playMethod.setAccessible(true);
//         // Directly invoke the private method and expect the forced exception.
//         assertThrows(JoranException.class, () -> playMethod.invoke(cfg), "playSaxEvents should propagate the forced JoranException.");
//     }

//     @Test
//     void buildModelFromSaxEventList_playSaxEventsThrowsRuntimeException_propagates() throws Exception {
//         // GIVEN – a configurator with a normal interpreter
//         PlaySaxEventsThrowsRuntimeConfigurator cfg = new PlaySaxEventsThrowsRuntimeConfigurator();
//         cfg.saxEventInterpreter = mockInterpreter;
//         when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(mockInterpretationContext);
//         when(mockInterpretationContext.peekModel()).thenReturn(mockTopModel);
//         // Use reflection to invoke the private method and force a runtime exception.
//         java.lang.reflect.Method playMethod = GenericXMLConfigurator.class.getDeclaredMethod("playSaxEvents");
//         playMethod.setAccessible(true);
//         // Simulate a failure by making a method on the interpreter throw.
//         when(mockInterpreter.toString()).thenThrow(new IllegalStateException("forced runtime"));
//         assertThrows(IllegalStateException.class, () -> playMethod.invoke(cfg), "A runtime exception thrown during playSaxEvents must propagate unchanged.");
//     }

    @ParameterizedTest
    @MethodSource("normalOperationProvider")
    void buildModelFromSaxEventList_parameterisedNormalOperation(List<SaxEvent> events, boolean expectModel) throws Exception {
        if (!expectModel) {
            when(mockInterpretationContext.peekModel()).thenReturn(null);
        }
        Model result = configurator.buildModelFromSaxEventList(events);
        if (expectModel) {
            assertSame(mockTopModel, result);
        } else {
            assertNull(result);
        }
    }

//     @Test
//     void buildModelFromSaxEventList_playSaxEventsThrowsJoranException_propagate() throws Exception {
//         // GIVEN – a configurator that builds a normal interpreter
//         PlaySaxEventsThrowsJoranConfigurator cfg = new PlaySaxEventsThrowsJoranConfigurator();
//         cfg.saxEventInterpreter = mockInterpreter;
//         when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(mockInterpretationContext);
//         when(mockInterpretationContext.peekModel()).thenReturn(mockTopModel);
//         // Use reflection to replace the private method body with one that throws.
//         java.lang.reflect.Method playMethod = GenericXMLConfigurator.class.getDeclaredMethod("playSaxEvents");
//         playMethod.setAccessible(true);
//         // Directly invoke the private method and expect the forced exception.
//         assertThrows(JoranException.class, () -> playMethod.invoke(cfg), "playSaxEvents should propagate the forced JoranException.");
//     }

//     @Test
//     void buildModelFromSaxEventList_playSaxEventsThrowsRuntimeException_propagate() throws Exception {
//         // GIVEN – a configurator with a normal interpreter
//         PlaySaxEventsThrowsRuntimeConfigurator cfg = new PlaySaxEventsThrowsRuntimeConfigurator();
//         cfg.saxEventInterpreter = mockInterpreter;
//         when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(mockInterpretationContext);
//         when(mockInterpretationContext.peekModel()).thenReturn(mockTopModel);
//         // Use reflection to invoke the private method and force a runtime exception.
//         java.lang.reflect.Method playMethod = GenericXMLConfigurator.class.getDeclaredMethod("playSaxEvents");
//         playMethod.setAccessible(true);
//         // Simulate a failure by making a method on the interpreter throw.
//         when(mockInterpreter.toString()).thenThrow(new IllegalStateException("forced runtime"));
//         assertThrows(IllegalStateException.class, () -> playMethod.invoke(cfg), "A runtime exception thrown during playSaxEvents must propagate unchanged.");
//     }

//     @Test
//     void buildModelFromSaxEventList_playSaxEventsThrowsJoranException_propagate_viaReflection() throws Exception {
//         PlaySaxEventsThrowsJoranConfigurator cfg = new PlaySaxEventsThrowsJoranConfigurator();
//         cfg.saxEventInterpreter = mockInterpreter;
//         when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(mockInterpretationContext);
//         when(mockInterpretationContext.peekModel()).thenReturn(mockTopModel);
//         java.lang.reflect.Method playMethod = GenericXMLConfigurator.class.getDeclaredMethod("playSaxEvents");
//         playMethod.setAccessible(true);
//         // Force the private method to throw by making the interpreter's toString() throw.
//         when(mockInterpreter.toString()).thenThrow(new JoranException("forced from playSaxEvents"));
//         assertThrows(JoranException.class, () -> playMethod.invoke(cfg), "playSaxEvents should propagate the forced JoranException.");
//     }

//     @Test
//     void buildModelFromSaxEventList_playSaxEventsThrowsRuntimeException_propagate_viaReflection() throws Exception {
//         PlaySaxEventsThrowsRuntimeConfigurator cfg = new PlaySaxEventsThrowsRuntimeConfigurator();
//         cfg.saxEventInterpreter = mockInterpreter;
//         when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(mockInterpretationContext);
//         when(mockInterpretationContext.peekModel()).thenReturn(mockTopModel);
//         java.lang.reflect.Method playMethod = GenericXMLConfigurator.class.getDeclaredMethod("playSaxEvents");
//         playMethod.setAccessible(true);
//         when(mockInterpreter.toString()).thenThrow(new IllegalStateException("forced runtime"));
//         assertThrows(IllegalStateException.class, () -> playMethod.invoke(cfg), "A runtime exception thrown during playSaxEvents must propagate unchanged.");
//     }
}