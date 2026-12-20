package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.mockito.InOrder;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.*;
import org.mockito.*;
import java.util.Arrays;
import java.util.Collections;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import java.util.List;
// ---------- static imports for Mockito and JUnit assertions ----------
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_buildModelFromSaxEventList_Test {

    /**
     * Concrete configurator used for the tests.
     */
    private TestConfigurator configurator;

    /**
     * Mocked interpreter that will be injected by the configurator.
     */
    @Mock
    private SaxEventInterpreter mockInterpreter;

    /**
     * Mocked interpretation context returned by the interpreter.
     */
    @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

    /**
     * Mocked model that the interpretation context will return.
     */
    @Mock
    private Model mockTopModel;

    /**
     * Sample SAX events used as input.
     */
    private List<SaxEvent> saxEventList;

    /**
     * Two dummy SaxEvent objects used in many tests.
     */
    private SaxEvent event1;

    private SaxEvent event2;

    /**
     * Minimal concrete subclass of {@link GenericXMLConfigurator} used only for
     * testing.  All abstract methods are given empty implementations because the
     * behaviour under test does not depend on them.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        private final SaxEventInterpreter injectedInterpreter;

        TestConfigurator(SaxEventInterpreter interpreter) {
            this.injectedInterpreter = interpreter;
        }

        @Override
        protected void buildSaxEventInterpreter(List<SaxEvent> saxEvents) {
            this.saxEventInterpreter = injectedInterpreter;
        }

        // ----------------------------------------------------------------- //
        // Abstract methods – no‑op implementations for the purpose of the test.
        // ----------------------------------------------------------------- //
        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No rule store manipulation needed for this unit test.
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier needed for this unit test.
        }
    }

    /**
     * Configurator whose {@code buildSaxEventInterpreter} throws a checked
     * {@link JoranException}.  The exception is thrown via a sneaky‑throw
     * technique because the base method does not declare a checked exception.
     */
    private static class ExceptionThrowingBuildConfigurator extends GenericXMLConfigurator {

        private final JoranException toThrow;

        ExceptionThrowingBuildConfigurator(JoranException toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        protected void buildSaxEventInterpreter(List<SaxEvent> saxEvents) {
            // sneaky‑throw the checked exception without declaring it
            sneakyThrow(toThrow);
        }

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // no‑op
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op
        }

        @SuppressWarnings("unchecked")
        private static <T extends Throwable> void sneakyThrow(Throwable t) throws T {
            // rely on type erasure
            throw (T) t;
        }
    }

    /**
     * Configurator that deliberately leaves {@code saxEventInterpreter} null
     * after {@code buildSaxEventInterpreter}. Used to trigger NPE when
     * {@code playSaxEvents} accesses the interpreter.
     */
    private static class NullInterpreterConfigurator extends GenericXMLConfigurator {

        @Override
        protected void buildSaxEventInterpreter(List<SaxEvent> saxEvents) {
            // Do NOT assign saxEventInterpreter – it stays null.
        }

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // no‑op
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a tiny list of dummy SaxEvent objects.
        SaxEvent e1 = mock(SaxEvent.class);
        SaxEvent e2 = mock(SaxEvent.class);
        saxEventList = Arrays.asList(e1, e2);
        // Configure the interpreter mock:
        // 1. It must return a mock interpretation context.
        when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(mockInterpretationContext);
        // 2. The context must return the mock top model.
        when(mockInterpretationContext.peekModel()).thenReturn(mockTopModel);
        // 3. Any call to interpret a SaxEvent should be a no‑op.
//         doNothing().when(mockInterpreter).interpret(any(SaxEvent.class));
        // Instantiate the concrete test configurator, injecting the mock interpreter.
        configurator = new TestConfigurator(mockInterpreter);
        // Re‑assign the fields used by the tests.
        event1 = mock(SaxEvent.class);
        event2 = mock(SaxEvent.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that there are no unexpected interactions.
        verifyNoMoreInteractions(mockInterpreter, mockInterpretationContext, mockTopModel);
    }

    /**
     * Returns the interpretation context that will be used by the configurator.
     * In the real implementation this creates and returns a
     * {@link SaxEventInterpretationContext}.  Here we simply return {@code null};
     * the test injects a mock that returns a proper context.
     */
    public SaxEventInterpretationContext getSaxEventInterpretationContext() {
        return null;
    }

    /**
     * Interprets a single {@link SaxEvent}.  The real implementation would
     * dispatch the event to the appropriate action.  For the unit‑tests the
     * method body is irrelevant because the method is mocked.
     *
     * @param event the SAX event to interpret
     * @throws JoranException never thrown by this stub
     */
    public void interpret(SaxEvent event) throws JoranException {
        // No‑op – behaviour is supplied by the Mockito mock in the test.
    }

//     @Test
//     void buildModelFromSaxEventList_returnsTopModel() throws Exception {
//         List<SaxEvent> list = Arrays.asList(event1, event2);
//         TestConfigurator configurator = new TestConfigurator(mockInterpreter);
//         Model result = configurator.buildModelFromSaxEventList(list);
//         assertSame(mockTopModel, result, "Returned model must be the one from peekModel()");
//         InOrder inOrder = inOrder(mockInterpreter, mockInterpretationContext);
//         inOrder.verify(mockInterpreter).getSaxEventInterpretationContext();
//         inOrder.verify(mockInterpretationContext).peekModel();
//         verify(mockInterpreter).interpret(event1);
//         verify(mockInterpreter).interpret(event2);
//     }

//     @Test
//     void buildModelFromSaxEventList_emptyList_returnsPeekModel() throws Exception {
//         List<SaxEvent> empty = Collections.emptyList();
//         when(mockInterpretationContext.peekModel()).thenReturn(null);
//         TestConfigurator configurator = new TestConfigurator(mockInterpreter);
//         Model result = configurator.buildModelFromSaxEventList(empty);
//         assertNull(result, "Empty event list should yield whatever peekModel() returns (null)");
//         verify(mockInterpreter, never()).interpret(any(SaxEvent.class));
//     }

    @Test
    void buildModelFromSaxEventList_nullList_throwsNullPointerException() {
        TestConfigurator configurator = new TestConfigurator(mockInterpreter);
        assertThrows(NullPointerException.class, () -> configurator.buildModelFromSaxEventList(null), "Passing null should result in NPE");
    }

//     @Test
//     void buildModelFromSaxEventList_playSaxEventsThrowsJoranException_propagates() throws Exception {
//         List<SaxEvent> list = Collections.singletonList(event1);
//         doThrow(new JoranException("interpret failure")).when(mockInterpreter).interpret(event1);
//         TestConfigurator configurator = new TestConfigurator(mockInterpreter);
//         JoranException ex = assertThrows(JoranException.class, () -> configurator.buildModelFromSaxEventList(list), "JoranException from interpret should propagate");
//         assertEquals("interpret failure", ex.getMessage());
//     }

    @Test
    void buildModelFromSaxEventList_multipleModels_topIsReturned() throws Exception {
        List<SaxEvent> list = Arrays.asList(event1, event2);
        Model second = mock(Model.class);
        when(mockInterpretationContext.peekModel()).thenReturn(second);
        TestConfigurator configurator = new TestConfigurator(mockInterpreter);
        Model result = configurator.buildModelFromSaxEventList(list);
        assertSame(second, result, "The model on top of the stack (second) must be returned");
    }

    @Test
    void buildModelFromSaxEventList_buildSaxEventInterpreterThrowsJoranException_propagates() {
        JoranException je = new JoranException("build failure");
        ExceptionThrowingBuildConfigurator configurator = new ExceptionThrowingBuildConfigurator(je);
        List<SaxEvent> list = Collections.singletonList(event1);
        JoranException thrown = assertThrows(JoranException.class, () -> configurator.buildModelFromSaxEventList(list), "Exception from buildSaxEventInterpreter must propagate");
        assertSame(je, thrown);
    }

    @Test
    void buildModelFromSaxEventList_nullElementInList_throwsNullPointerException() {
        List<SaxEvent> list = Collections.singletonList(null);
        TestConfigurator configurator = new TestConfigurator(mockInterpreter);
        assertThrows(NullPointerException.class, () -> configurator.buildModelFromSaxEventList(list), "Null element should cause NPE during interpretation");
    }

//     @Test
//     void buildModelFromSaxEventList_unmodifiableList_behavesCorrectly() throws Exception {
//         List<SaxEvent> list = Collections.unmodifiableList(Arrays.asList(event1, event2));
//         TestConfigurator configurator = new TestConfigurator(mockInterpreter);
//         Model result = configurator.buildModelFromSaxEventList(list);
//         assertSame(mockTopModel, result);
//         verify(mockInterpreter).interpret(event1);
//         verify(mockInterpreter).interpret(event2);
//     }

//     @Test
//     void buildModelFromSaxEventList_singleEvent_returnsModel() throws Exception {
//         List<SaxEvent> list = Collections.singletonList(event1);
//         TestConfigurator configurator = new TestConfigurator(mockInterpreter);
//         Model result = configurator.buildModelFromSaxEventList(list);
//         assertSame(mockTopModel, result);
//         verify(mockInterpreter).interpret(event1);
//     }

    @Test
    void buildModelFromSaxEventList_peekModelReturnsNull_returnsNull() throws Exception {
        List<SaxEvent> list = Arrays.asList(event1, event2);
        when(mockInterpretationContext.peekModel()).thenReturn(null);
        TestConfigurator configurator = new TestConfigurator(mockInterpreter);
        Model result = configurator.buildModelFromSaxEventList(list);
        assertNull(result, "If peekModel() returns null the method should return null");
    }

//     @Test
//     void buildModelFromSaxEventList_methodCallOrder_verifiedWithInOrder() throws Exception {
//         List<SaxEvent> list = Arrays.asList(event1, event2, event1);
//         TestConfigurator configurator = new TestConfigurator(mockInterpreter);
//         configurator.buildModelFromSaxEventList(list);
//         // Spy on the configurator to verify ordering.
//         GenericXMLConfigurator spy = spy(configurator);
//         clearInvocations(spy, mockInterpreter);
//         spy.buildModelFromSaxEventList(list);
//         InOrder order = inOrder(spy, mockInterpreter);
//         order.verify(spy).buildSaxEventInterpreter(list);
//         order.verify(mockInterpreter).interpret(event1);
//         order.verify(mockInterpreter).interpret(event2);
//         order.verify(mockInterpreter).interpret(event1);
//         verifyNoMoreInteractions(spy, mockInterpreter);
//     }

    @Test
    void buildModelFromSaxEventList_peekModelThrowsRuntimeException_propagates() {
        List<SaxEvent> list = Arrays.asList(event1, event2);
        when(mockInterpretationContext.peekModel()).thenThrow(new RuntimeException("peek failure"));
        TestConfigurator configurator = new TestConfigurator(mockInterpreter);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> configurator.buildModelFromSaxEventList(list), "RuntimeException from peekModel must propagate");
        assertEquals("peek failure", ex.getMessage());
    }

    @Test
    void buildModelFromSaxEventList_buildSaxEventInterpreterThrowsUncheckedException_propagates() {
        IllegalStateException ise = new IllegalStateException("illegal state");
        ExceptionThrowingBuildConfigurator configurator = new ExceptionThrowingBuildConfigurator(new JoranException("wrapper")) {

            @Override
            protected void buildSaxEventInterpreter(List<SaxEvent> saxEvents) {
                throw ise;
            }
        };
        List<SaxEvent> list = Collections.singletonList(event1);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> configurator.buildModelFromSaxEventList(list), "Unchecked exception from buildSaxEventInterpreter must propagate");
        assertSame(ise, thrown);
    }

//     @Test
//     void buildModelFromSaxEventList_playSaxEventsThrowsUncheckedException_propagates() throws Exception {
//         List<SaxEvent> list = Arrays.asList(event1, event2);
//         doThrow(new NullPointerException("null event")).when(mockInterpreter).interpret(any(SaxEvent.class));
//         TestConfigurator configurator = new TestConfigurator(mockInterpreter);
//         NullPointerException ex = assertThrows(NullPointerException.class, () -> configurator.buildModelFromSaxEventList(list), "Unchecked exception from interpret (playSaxEvents) must propagate");
//         assertEquals("null event", ex.getMessage());
//     }

    @Test
    void buildModelFromSaxEventList_nullInterpreterAfterBuild_throwsNullPointerException() {
        NullInterpreterConfigurator configurator = new NullInterpreterConfigurator();
        List<SaxEvent> list = Arrays.asList(event1, event2);
        assertThrows(NullPointerException.class, () -> configurator.buildModelFromSaxEventList(list), "If buildSaxEventInterpreter leaves saxEventInterpreter null, NPE is expected");
    }

    @Test
    void buildModelFromSaxEventList_nullInterpretationContext_throwsNullPointerException() {
        List<SaxEvent> list = Arrays.asList(event1, event2);
        when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(null);
        TestConfigurator configurator = new TestConfigurator(mockInterpreter);
        assertThrows(NullPointerException.class, () -> configurator.buildModelFromSaxEventList(list), "Null interpretation context should cause NPE when peekModel is invoked");
    }
}