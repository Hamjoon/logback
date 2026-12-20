package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Stack;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.*;
import ch.qos.logback.core.model.processor.ModelHandlerException;
// added
import ch.qos.logback.core.spi.ContextAwareBase;

@ExtendWith(MockitoExtension.class)
class EventEvaluatorModelHandler_handle_Test {

    private static ContextBase context;

    private ModelInterpretationContext mic;

    private EventEvaluatorModelHandler handler;

    /**
     * Simple, well‑behaving evaluator – used for the happy‑path tests.
     */
    public static class MyEvaluator extends ContextAwareBase implements ch.qos.logback.core.boolex.EventEvaluator<Object>, LifeCycle {

        private boolean started = false;

        private String name;

        @Override
        public void setContext(ch.qos.logback.core.Context context) {
            // delegate to ContextAwareBase implementation
            super.setContext(context);
        }

        @Override
        public ch.qos.logback.core.Context getContext() {
            return super.getContext();
        }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public boolean evaluate(Object event) {
            return false;
        }
    }

    /**
     * Evaluator whose {@code setContext} throws a RuntimeException.
     */
    public static class BadContextEvaluator extends ContextAwareBase implements ch.qos.logback.core.boolex.EventEvaluator<Object>, LifeCycle {

        @Override
        public void setContext(ch.qos.logback.core.Context context) {
            throw new RuntimeException("setContext failed");
        }

        @Override
        public ch.qos.logback.core.Context getContext() {
            return null;
        }

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        @Override
        public void setName(String name) {
        }

        @Override
        public String getName() {
            return null;
        }

        @Override
        public boolean evaluate(Object event) {
            return false;
        }
    }

    /**
     * Evaluator whose {@code setName} throws a RuntimeException.
     */
    public static class BadNameEvaluator extends ContextAwareBase implements ch.qos.logback.core.boolex.EventEvaluator<Object>, LifeCycle {

        @Override
        public void setContext(ch.qos.logback.core.Context context) {
        }

        @Override
        public ch.qos.logback.core.Context getContext() {
            return null;
        }

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        @Override
        public void setName(String name) {
            throw new RuntimeException("setName failed");
        }

        @Override
        public String getName() {
            return null;
        }

        @Override
        public boolean evaluate(Object event) {
            return false;
        }
    }

    /**
     * A plain class that does NOT implement EventEvaluator – used to trigger a ClassCastException.
     */
    public static class NotAnEvaluator {
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a concrete Context implementation
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        mic = new ModelInterpretationContext(context);
        handler = new EventEvaluatorModelHandler(context);
    }

    private boolean getInErrorFlag(EventEvaluatorModelHandler h) throws Exception {
        Field f = EventEvaluatorModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        return (boolean) f.get(h);
    }

    private Stack<Object> getObjectStack(ModelInterpretationContext ic) throws Exception {
        Field f = ModelInterpretationContext.class.getDeclaredField("objectStack");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Object> stack = (Stack<Object>) f.get(ic);
        return stack;
    }

    /**
     * Verifies that when a valid class name is supplied in the model,
     * the handler instantiates the evaluator, sets its name and context,
     * pushes it onto the ModelInterpretationContext stack and does not
     * flag an error.
     */
    @Test
    void handle_WithValidClassName_CreatesAndPushesEvaluator() throws Exception {
        // arrange -------------------------------------------------------------
        @SuppressWarnings("unchecked")
        EventEvaluatorModel model = mock(EventEvaluatorModel.class);
        when(model.getClassName()).thenReturn(MyEvaluator.class.getName());
        when(model.getName()).thenReturn("myEvaluator");
        // act -----------------------------------------------------------------
        handler.handle(mic, model);
        // assert --------------------------------------------------------------
        // 1) the handler must not be in error state
        Field errorField = EventEvaluatorModelHandler.class.getDeclaredField("inError");
        errorField.setAccessible(true);
        boolean inError = (boolean) errorField.get(handler);
        assertFalse(inError, "Handler should not be in error state");
        // 2) the evaluator must be on top of the MIC's object stack
        Field stackField = ModelInterpretationContext.class.getDeclaredField("objectStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Object> stack = (Stack<Object>) stackField.get(mic);
        assertFalse(stack.isEmpty(), "Object stack should contain the evaluator");
        Object top = stack.peek();
        assertTrue(top instanceof MyEvaluator, "Top of stack should be MyEvaluator instance");
        // 3) evaluator's name must be set correctly
        MyEvaluator evaluator = (MyEvaluator) top;
        assertEquals("myEvaluator", evaluator.getName(), "Evaluator name should be set from model");
        assertSame(context, evaluator.getContext(), "Evaluator context should be the same as the handler's context");
    }

    /**
     * Verifies that when the <code>class</code> attribute is missing and the
     * handler cannot determine a default class name, it records an error and
     * does not push anything onto the stack.
     */
    @Test
    void handle_WithMissingClassNameAndNoDefault_RecordsError() throws Exception {
        // arrange -------------------------------------------------------------
        @SuppressWarnings("unchecked")
        EventEvaluatorModel model = mock(EventEvaluatorModel.class);
        // missing class attribute
        when(model.getClassName()).thenReturn(null);
        when(model.getName()).thenReturn("anyName");
        // Create a subclass that forces defaultClassName to return null
        EventEvaluatorModelHandler handlerWithNoDefault = new EventEvaluatorModelHandler(context) {

            // make the method visible for the test by overriding it
            String defaultClassName(ModelInterpretationContext mic, EventEvaluatorModel m) {
                // simulate no default class name available
                return null;
            }
        };
        // act -----------------------------------------------------------------
        handlerWithNoDefault.handle(mic, model);
        // assert --------------------------------------------------------------
        // 1) handler must be in error state
        Field errorField = EventEvaluatorModelHandler.class.getDeclaredField("inError");
        errorField.setAccessible(true);
        boolean inError = (boolean) errorField.get(handlerWithNoDefault);
        assertTrue(inError, "Handler should be in error state when no class name is available");
        // 2) object stack must remain empty
        Field stackField = ModelInterpretationContext.class.getDeclaredField("objectStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Object> stack = (Stack<Object>) stackField.get(mic);
        assertTrue(stack.isEmpty(), "Object stack should stay empty on error");
    }

    @Test
    void handle_missingClass_noDefault() throws Exception {
        // arrange -------------------------------------------------------------
        EventEvaluatorModel model = mock(EventEvaluatorModel.class);
        when(model.getClassName()).thenReturn(null);
        when(model.getName()).thenReturn("myEval");
        // handler that forces defaultClassName() to return null
        EventEvaluatorModelHandler h = spy(new EventEvaluatorModelHandler(context) {

            String defaultClassName(ModelInterpretationContext mic, EventEvaluatorModel m) {
                return null;
            }
        });
        // act -----------------------------------------------------------------
        h.handle(mic, model);
        // assert ---------------------------------------------------------------
        assertTrue(getInErrorFlag(h), "Handler must be in error state");
        assertTrue(getObjectStack(mic).isEmpty(), "Object stack must stay empty");
        // verify that addError was called twice with the expected fragments
        verify(h, times(2)).addError(argThat(msg -> msg.contains("Mandatory \"class\" attribute missing") || msg.contains("No default classname could be found")));
    }

    @Test
    void handle_missingClass_withDefault_success() throws Exception {
        // arrange -------------------------------------------------------------
        EventEvaluatorModel model = mock(EventEvaluatorModel.class);
        // empty triggers default handling
        when(model.getClassName()).thenReturn("");
        when(model.getName()).thenReturn("myEval");
        // handler that supplies a valid default class name (MyEvaluator)
        EventEvaluatorModelHandler h = spy(new EventEvaluatorModelHandler(context) {

            String defaultClassName(ModelInterpretationContext mic, EventEvaluatorModel m) {
                return MyEvaluator.class.getName();
            }
        });
        // act -----------------------------------------------------------------
        h.handle(mic, model);
        // assert ---------------------------------------------------------------
        assertFalse(getInErrorFlag(h), "Handler should not be in error state");
        Stack<Object> stack = getObjectStack(mic);
        assertFalse(stack.isEmpty(), "Stack must contain the created evaluator");
        assertTrue(stack.peek() instanceof MyEvaluator, "Top of stack must be MyEvaluator");
        // verify addInfo was called with the default‑class message
        verify(h).addInfo(argThat(msg -> msg.contains("Assuming default evaluator class")));
    }

    @Test
    void handle_classProvided_success() throws Exception {
        // arrange -------------------------------------------------------------
        EventEvaluatorModel model = mock(EventEvaluatorModel.class);
        when(model.getClassName()).thenReturn(MyEvaluator.class.getName());
        when(model.getName()).thenReturn("${evalName}");
        ModelInterpretationContext ic = mock(ModelInterpretationContext.class);
        when(ic.subst("${evalName}")).thenReturn("resolvedEval");
        when(ic.getImport(MyEvaluator.class.getName())).thenReturn(MyEvaluator.class.getName());
        // pushObject must behave like the real implementation – we delegate to a real MIC
        ModelInterpretationContext realMic = new ModelInterpretationContext(context);
        doAnswer(invocation -> {
            realMic.pushObject(invocation.getArgument(0));
            return null;
        }).when(ic).pushObject(any());
        EventEvaluatorModelHandler h = spy(new EventEvaluatorModelHandler(context));
        // act -----------------------------------------------------------------
        h.handle(ic, model);
        // assert ---------------------------------------------------------------
        assertFalse(getInErrorFlag(h), "Handler should not be in error");
        // verify that the evaluator was pushed with the substituted name
        verify(ic).pushObject(argThat(o -> o instanceof MyEvaluator));
        // we cannot directly inspect the stack of the mock, so we rely on the spy verification
        // and on the fact that no error/info was logged
        verify(h, never()).addError(anyString());
        verify(h, never()).addInfo(anyString());
    }

    @Test
    void handle_classProvided_instantiationFailure() throws Exception {
        // arrange -------------------------------------------------------------
        EventEvaluatorModel model = mock(EventEvaluatorModel.class);
        when(model.getClassName()).thenReturn("non.existent.BadEval");
        when(model.getName()).thenReturn("badEval");
        // intercon simply returns the same string for import
        ModelInterpretationContext ic = mock(ModelInterpretationContext.class);
        when(ic.getImport("non.existent.BadEval")).thenReturn("non.existent.BadEval");
        EventEvaluatorModelHandler h = spy(new EventEvaluatorModelHandler(context));
        // act -----------------------------------------------------------------
        h.handle(ic, model);
        // assert ---------------------------------------------------------------
        assertTrue(getInErrorFlag(h), "Handler must be in error due to instantiation failure");
        verify(h).addError(argThat(msg -> msg.contains("Could not create evaluator of type non.existent.BadEval")));
        // ensure no pushObject was attempted
        verify(ic, never()).pushObject(any());
    }

    @Test
    void handle_importReturnsNull_error() throws Exception {
        // arrange -------------------------------------------------------------
        EventEvaluatorModel model = mock(EventEvaluatorModel.class);
        when(model.getClassName()).thenReturn(MyEvaluator.class.getName());
        when(model.getName()).thenReturn("myEval");
        ModelInterpretationContext ic = mock(ModelInterpretationContext.class);
        // import returns null
        when(ic.getImport(MyEvaluator.class.getName())).thenReturn(null);
        EventEvaluatorModelHandler h = spy(new EventEvaluatorModelHandler(context));
        // act -----------------------------------------------------------------
        h.handle(ic, model);
        // assert ---------------------------------------------------------------
        assertTrue(getInErrorFlag(h), "Handler should be in error because className becomes null");
        verify(h).addError(argThat(msg -> msg.contains("Could not create evaluator of type null")));
        verify(ic, never()).pushObject(any());
    }

    @Test
    void handle_substException_propagates() throws Exception {
        // arrange -------------------------------------------------------------
        EventEvaluatorModel model = mock(EventEvaluatorModel.class);
        when(model.getClassName()).thenReturn(MyEvaluator.class.getName());
        when(model.getName()).thenReturn("${badVar}");
        ModelInterpretationContext ic = mock(ModelInterpretationContext.class);
        when(ic.subst("${badVar}")).thenThrow(new RuntimeException("subst failed"));
        when(ic.getImport(MyEvaluator.class.getName())).thenReturn(MyEvaluator.class.getName());
        EventEvaluatorModelHandler h = new EventEvaluatorModelHandler(context);
        // act & assert ---------------------------------------------------------
        RuntimeException ex = assertThrows(RuntimeException.class, () -> h.handle(ic, model), "RuntimeException from subst should propagate");
        assertEquals("subst failed", ex.getMessage());
        // inError flag must stay false because the exception occurs before the try‑block
        assertFalse(getInErrorFlag(h), "inError should remain false when subst throws");
    }

    @Test
    void handle_setContextException() throws Exception {
        // arrange -------------------------------------------------------------
        EventEvaluatorModel model = mock(EventEvaluatorModel.class);
        when(model.getClassName()).thenReturn(BadContextEvaluator.class.getName());
        when(model.getName()).thenReturn("myEval");
        ModelInterpretationContext ic = mock(ModelInterpretationContext.class);
        when(ic.getImport(BadContextEvaluator.class.getName())).thenReturn(BadContextEvaluator.class.getName());
        EventEvaluatorModelHandler h = spy(new EventEvaluatorModelHandler(context));
        // act -----------------------------------------------------------------
        h.handle(ic, model);
        // assert ---------------------------------------------------------------
        assertTrue(getInErrorFlag(h), "Handler should be in error because setContext threw");
        verify(h).addError(argThat(msg -> msg.contains("Could not create evaluator of type " + BadContextEvaluator.class.getName())));
        verify(ic, never()).pushObject(any());
    }

    @Test
    void handle_setNameException() throws Exception {
        // arrange -------------------------------------------------------------
        EventEvaluatorModel model = mock(EventEvaluatorModel.class);
        when(model.getClassName()).thenReturn(BadNameEvaluator.class.getName());
        when(model.getName()).thenReturn("myEval");
        ModelInterpretationContext ic = mock(ModelInterpretationContext.class);
        when(ic.getImport(BadNameEvaluator.class.getName())).thenReturn(BadNameEvaluator.class.getName());
        EventEvaluatorModelHandler h = spy(new EventEvaluatorModelHandler(context));
        // act -----------------------------------------------------------------
        h.handle(ic, model);
        // assert ---------------------------------------------------------------
        assertTrue(getInErrorFlag(h), "Handler should be in error because setName threw");
        verify(h).addError(argThat(msg -> msg.contains("Could not create evaluator of type " + BadNameEvaluator.class.getName())));
        verify(ic, never()).pushObject(any());
    }

    @Test
    void handle_pushObjectException() throws Exception {
        // arrange -------------------------------------------------------------
        EventEvaluatorModel model = mock(EventEvaluatorModel.class);
        when(model.getClassName()).thenReturn(MyEvaluator.class.getName());
        when(model.getName()).thenReturn("myEval");
        ModelInterpretationContext ic = mock(ModelInterpretationContext.class);
        when(ic.getImport(MyEvaluator.class.getName())).thenReturn(MyEvaluator.class.getName());
        // make pushObject throw after evaluator is configured
        doThrow(new RuntimeException("pushObject failed")).when(ic).pushObject(any());
        EventEvaluatorModelHandler h = spy(new EventEvaluatorModelHandler(context));
        // act -----------------------------------------------------------------
        h.handle(ic, model);
        // assert ---------------------------------------------------------------
        assertTrue(getInErrorFlag(h), "Handler must be in error after pushObject exception");
        verify(h).addError(argThat(msg -> msg.contains("Could not create evaluator of type " + MyEvaluator.class.getName())));
    }

    @Test
    void handle_defaultClassNameException_propagates() throws Exception {
        // arrange -------------------------------------------------------------
        EventEvaluatorModel model = mock(EventEvaluatorModel.class);
        when(model.getClassName()).thenReturn(null);
        when(model.getName()).thenReturn("myEval");
        EventEvaluatorModelHandler h = new EventEvaluatorModelHandler(context) {

            String defaultClassName(ModelInterpretationContext mic, EventEvaluatorModel m) {
                throw new RuntimeException("defaultClassName failed");
            }
        };
        // act & assert ---------------------------------------------------------
        RuntimeException ex = assertThrows(RuntimeException.class, () -> h.handle(mic, model), "Exception from defaultClassName should propagate");
        assertEquals("defaultClassName failed", ex.getMessage());
        // inError flag stays false because the exception bypasses the catch block
        assertFalse(getInErrorFlag(h), "inError should remain false when defaultClassName throws");
    }

    @Test
    void handle_instantiateReturnsWrongType() throws Exception {
        // arrange -------------------------------------------------------------
        EventEvaluatorModel model = mock(EventEvaluatorModel.class);
        when(model.getClassName()).thenReturn(NotAnEvaluator.class.getName());
        when(model.getName()).thenReturn("myEval");
        ModelInterpretationContext ic = mock(ModelInterpretationContext.class);
        when(ic.getImport(NotAnEvaluator.class.getName())).thenReturn(NotAnEvaluator.class.getName());
        EventEvaluatorModelHandler h = spy(new EventEvaluatorModelHandler(context));
        // act -----------------------------------------------------------------
        h.handle(ic, model);
        // assert ---------------------------------------------------------------
        assertTrue(getInErrorFlag(h), "Handler must be in error because of ClassCastException");
        verify(h).addError(argThat(msg -> msg.contains("Could not create evaluator of type " + NotAnEvaluator.class.getName())));
        verify(ic, never()).pushObject(any());
    }

    @Test
    void handle_interconGetImportThrows_propagates() throws Exception {
        // arrange -------------------------------------------------------------
        EventEvaluatorModel model = mock(EventEvaluatorModel.class);
        when(model.getClassName()).thenReturn("com.example.SomeEval");
        when(model.getName()).thenReturn("myEval");
        ModelInterpretationContext ic = mock(ModelInterpretationContext.class);
        when(ic.getImport("com.example.SomeEval")).thenThrow(new RuntimeException("import failed"));
        EventEvaluatorModelHandler h = new EventEvaluatorModelHandler(context);
        // act & assert ---------------------------------------------------------
        RuntimeException ex = assertThrows(RuntimeException.class, () -> h.handle(ic, model), "Exception from getImport should propagate");
        assertEquals("import failed", ex.getMessage());
        assertFalse(getInErrorFlag(h), "inError should remain false when getImport throws");
    }
}
