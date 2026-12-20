package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Stack;
import ch.qos.logback.core.status.Status;
import java.util.Map;
import ch.qos.logback.core.Context;
// import ch.qos.logback.core.joran.spi.InterpretationContext;
// import ch.qos.logback.core.util.Variables;

@ExtendWith(MockitoExtension.class)
class BaseModelAction_begin_Test {

    // -------------------------------------------------------------------------
    @Mock
    SaxEventInterpretationContext context;

    @Mock
    Attributes attributes;

    @Mock
    Model // the model that will be built by the action
    model;

    @Mock
    Model // a model already present on the context stack
    parentModel;

    // concrete subclass of BaseModelAction used for testing
    TestAction action;

    /**
     * Minimal concrete implementation of {@link BaseModelAction} used only for
     * exercising the {@code begin} method.
     */
    private class TestAction extends BaseModelAction {

        private final boolean preconditionsSatisfied;

        private final Model modelToReturn;

        // static holder for the line number that the hidden static method will return
        private static int lineNumberForTest;

        // static flag used to simulate an exception from the hidden static method
        private static boolean lineNumberShouldThrow = false;

        /**
         * constructor used by most tests – default line number 123
         */
        TestAction(boolean preconditionsSatisfied) {
            this(preconditionsSatisfied, 123, BaseModelAction_begin_Test.this.model);
        }

        /**
         * full constructor used by tests that need to control line number or model
         */
        TestAction(boolean preconditionsSatisfied, int lineNumber, Model modelToReturn) {
            this.preconditionsSatisfied = preconditionsSatisfied;
            this.modelToReturn = modelToReturn;
            lineNumberForTest = lineNumber;
        }

        /**
         * Helper used by the {@code begin_GetLineNumberThrows_RuntimeExceptionPropagates}
         * test to trigger an exception from the hidden static method.
         */
        void setLineNumberShouldThrow(boolean flag) {
            lineNumberShouldThrow = flag;
        }

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
            // Controlled by the test via constructor argument
            return preconditionsSatisfied;
        }

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext, String name, Attributes attributes) {
            // Return the model supplied by the test class (may be null for some tests)
            return modelToReturn;
        }

        @Override
        public void body(SaxEventInterpretationContext ec, String body) throws ActionException {
            // No body processing needed for these tests
        }

        @Override
        public void end(SaxEventInterpretationContext saxEventInterpretationContext, String name) throws ActionException {
            // No end processing needed for these tests
        }

        /**
         * {@code Action#getLineNumber} is static in the Logback version that is on the
         * class‑path, therefore it cannot be overridden. We hide the static method.
         * The hidden static method uses the static fields defined above.
         */
//         protected static int getLineNumber(SaxEventInterpretationContext ctx) {
//             if (lineNumberShouldThrow) {
//                 throw new RuntimeException("line number error");
//             }
//             return lineNumberForTest;
//         }
    }

    /**
     * Simple concrete implementation of {@link SaxEventInterpretationContext}
     * that keeps a real model stack. Only the methods required by the tests
     * are implemented; the rest are no‑ops.
     */
    private static class RealContext extends SaxEventInterpretationContext {

        private final Deque<Model> stack = new ArrayDeque<>();

        RealContext() {
            // SaxEventInterpretationContext expects a Context and a SaxEventInterpreter.
            // For the purpose of these tests we can safely pass {@code null}.
            super(null, null);
        }

        @Override
        public boolean isModelStackEmpty() {
            return stack.isEmpty();
        }

        @Override
        public Model peekModel() {
            return stack.peek();
        }

        @Override
        public void pushModel(Model model) {
            stack.push(model);
        }

        // -----------------------------------------------------------------
        // The remaining methods are not needed for the tests – they are
        // implemented as empty stubs just to satisfy the superclass.
        public void addError(String msg) {
        }

        public void addError(String msg, Throwable ex) {
        }

        public void addError(String msg, int lineNumber) {
        }

        public void addError(String msg, int lineNumber, Throwable ex) {
        }

        public void addInfo(String msg) {
        }

        public void addInfo(String msg, int lineNumber) {
        }

        public void addInfo(String msg, int lineNumber, Throwable ex) {
        }

        public void addStatus(Status status) {
        }

        public void addWarn(String msg) {
        }

        public void addWarn(String msg, int lineNumber) {
        }

        public void addWarn(String msg, int lineNumber, Throwable ex) {
        }

        public void addError(Status status) {
        }

        public void addInfo(Status status) {
        }

        public void addWarn(Status status) {
        }

        public void addModel(Model model) {
        }

//         public void setInterpretationContext(InterpretationContext ic) {
//         }

//         public InterpretationContext getInterpretationContext() {
//             return null;
//         }

        public void setObject(String key, Object value) {
        }

        public Object getObject(String key) {
            return null;
        }

        public void setProperty(String key, String value) {
        }

        public String getProperty(String key) {
            return null;
        }

//         public void setVariables(Variables vars) {
//         }

//         public Variables getVariables() {
//             return null;
//         }

        public void setContext(Context context) {
        }

        public Context getContext() {
            return null;
        }

        public void setModelStack(Stack<Model> modelStack) {
        }

        public Stack<Model> getModelStack() {
            return null;
        }

        public void setObjectMap(Map<String, Object> objectMap) {
        }

        public Map<String, Object> getObjectMap() {
            return null;
        }

        public void setAppendedModel(Model model) {
        }

        public Model getAppendedModel() {
            return null;
        }

//         public void setInterpretationContextStack(Stack<InterpretationContext> stack) {
//         }

//         public Stack<InterpretationContext> getInterpretationContextStack() {
//             return null;
//         }

        public void setProperty(String key, String value, boolean overwrite) {
        }

        public void setModel(Model model) {
        }

        public Model getModel() {
            return null;
        }

        public void pushObject(String key, Object value) {
        }

        public Object popObject(String key) {
            return null;
        }

        public void pushModelStack(Model model) {
        }

        public Model popModelStack() {
            return null;
        }

        public void setModelStackSize(int size) {
        }

        public int getModelStackSize() {
            return 0;
        }

        public void setModelStackEmpty(boolean empty) {
        }

        /**
         * Helper used by the tests to inspect the internal stack size.
         */
        int stackSize() {
            return stack.size();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default the action will consider pre‑conditions valid.
        // Individual test methods can replace the instance with a different
        // pre‑condition flag if required.
        action = new TestAction(true);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock interactions to keep tests independent.
        reset(context, attributes, model, parentModel);
    }

    @Test
    void begin_WhenPreconditionsValid_AndStackEmpty_ShouldPushCurrentModel() throws ActionException {
        // GIVEN
        when(context.isModelStackEmpty()).thenReturn(true);
        // WHEN
        action.begin(context, "testTag", attributes);
        // THEN
        assertFalse(action.inError, "inError must be false when pre‑conditions are satisfied");
        assertNull(action.parentModel, "parentModel should be null when the stack is empty");
        assertSame(model, action.currentModel, "currentModel must be the model returned by buildCurrentModel");
        // verify that the model is correctly initialised
        verify(model).setTag("testTag");
        verify(model).setLineNumber(123);
        // verify that the model is pushed onto the context
        verify(context).pushModel(model);
        // no peekModel call because the stack is empty
        verify(context, never()).peekModel();
    }

    @Test
    void begin_WhenPreconditionsValid_AndStackNotEmpty_ShouldSetParentModel() throws ActionException {
        // GIVEN
        when(context.isModelStackEmpty()).thenReturn(false);
        when(context.peekModel()).thenReturn(parentModel);
        // WHEN
        action.begin(context, "anotherTag", attributes);
        // THEN
        assertFalse(action.inError, "inError must be false when pre‑conditions are satisfied");
        assertSame(parentModel, action.parentModel, "parentModel must be the model on top of the stack");
        assertSame(model, action.currentModel, "currentModel must be the model returned by buildCurrentModel");
        verify(model).setTag("anotherTag");
        verify(model).setLineNumber(123);
        verify(context).pushModel(model);
        verify(context).peekModel();
    }

    @Test
    void begin_WhenPreconditionsInvalid_ShouldSetErrorAndDoNothingElse() throws ActionException {
        // GIVEN
        // Create an action that reports pre‑conditions as invalid
        action = new TestAction(false);
        // WHEN
        action.begin(context, "ignoredTag", attributes);
        // THEN
        assertTrue(action.inError, "inError must be true when pre‑conditions fail");
        assertNull(action.parentModel, "parentModel must remain null when pre‑conditions fail");
        assertNull(action.currentModel, "currentModel must remain null when pre‑conditions fail");
        // No interaction with the context or model should have happened
        verifyNoInteractions(context, model);
    }

    @Test
    void begin_LineNumberPropagation_NegativeValue() throws ActionException {
        // GIVEN
        TestAction custom = new TestAction(true, -1, model);
        when(context.isModelStackEmpty()).thenReturn(true);
        // WHEN
        custom.begin(context, "element", attributes);
        // THEN
        assertFalse(custom.inError);
        assertNull(custom.parentModel);
        assertSame(model, custom.currentModel);
        verify(model).setTag("element");
        verify(model).setLineNumber(-1);
        verify(context).pushModel(model);
    }

    @Test
    void begin_ValidPreconditionsThrows_RuntimeExceptionPropagates() {
        // GIVEN
        TestAction throwing = new TestAction(true, 0, model) {

            @Override
            protected boolean validPreconditions(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
                throw new RuntimeException("precondition failure");
            }
        };
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> throwing.begin(context, "any", attributes));
        assertEquals("precondition failure", ex.getMessage());
        // state must stay untouched
        assertFalse(throwing.inError);
        assertNull(throwing.parentModel);
        assertNull(throwing.currentModel);
        verifyNoInteractions(context, model);
    }

    @Test
    void begin_BuildCurrentModelThrows_RuntimeExceptionPropagates() {
        // GIVEN
        TestAction throwing = new TestAction(true, 0, model) {

            @Override
            protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext, String name, Attributes attributes) {
                throw new RuntimeException("model creation failed");
            }
        };
        when(context.isModelStackEmpty()).thenReturn(true);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> throwing.begin(context, "element", attributes));
        assertEquals("model creation failed", ex.getMessage());
        // No state should be set
        assertFalse(throwing.inError);
        assertNull(throwing.parentModel);
        assertNull(throwing.currentModel);
        // only this call happened
        verify(context).isModelStackEmpty();
    }

    @Test
    void begin_BuildCurrentModelReturnsNull_NullPointerException() {
        // GIVEN
        TestAction nullModelAction = new TestAction(true, 0, null);
        when(context.isModelStackEmpty()).thenReturn(true);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> nullModelAction.begin(context, "nullModel", attributes));
        // No state change
        assertFalse(nullModelAction.inError);
        assertNull(nullModelAction.parentModel);
        assertNull(nullModelAction.currentModel);
    }

    @Test
    void begin_NullNameParameter_Allowed() throws ActionException {
        // GIVEN
        when(context.isModelStackEmpty()).thenReturn(true);
        // WHEN
        action.begin(context, null, attributes);
        // THEN
        assertFalse(action.inError);
        assertNull(action.parentModel);
        assertSame(model, action.currentModel);
        verify(model).setTag(null);
        verify(model).setLineNumber(123);
        verify(context).pushModel(model);
    }

    @Test
    void begin_NullAttributesParameter_Allowed() throws ActionException {
        // GIVEN
        when(context.isModelStackEmpty()).thenReturn(true);
        // WHEN
        action.begin(context, "element", null);
        // THEN
        assertFalse(action.inError);
        assertNull(action.parentModel);
        assertSame(model, action.currentModel);
        verify(model).setTag("element");
        verify(model).setLineNumber(123);
        verify(context).pushModel(model);
    }

    @Test
    void begin_PeekModelReturnsNull_ParentModelRemainsNull() throws ActionException {
        // GIVEN
        when(context.isModelStackEmpty()).thenReturn(false);
        when(context.peekModel()).thenReturn(null);
        // WHEN
        action.begin(context, "child", attributes);
        // THEN
        assertFalse(action.inError);
        assertNull(action.parentModel);
        assertSame(model, action.currentModel);
        verify(context).peekModel();
        verify(model).setTag("child");
        verify(model).setLineNumber(123);
        verify(context).pushModel(model);
    }

    @Test
    void begin_MultipleSequentialCalls_RealStackBehaviour() throws ActionException {
        // Use a simple concrete implementation of the context that keeps a real stack.
        RealContext realContext = new RealContext();
        // first call
        TestAction first = new TestAction(true, 10, mock(Model.class));
        Model firstModel = mock(Model.class);
        // set the model that will be returned
        first.currentModel = firstModel;
        first.begin(realContext, "first", attributes);
        assertFalse(first.inError);
        assertNull(first.parentModel);
        assertSame(firstModel, first.currentModel);
        assertEquals(1, realContext.stackSize());
        // second call – now the stack contains the first model
        TestAction second = new TestAction(true, 20, mock(Model.class));
        Model secondModel = mock(Model.class);
        second.currentModel = secondModel;
        // make the context behave as if the stack is not empty and the top is firstModel
        when(realContext.isModelStackEmpty()).thenReturn(false);
        when(realContext.peekModel()).thenReturn(firstModel);
        second.begin(realContext, "second", attributes);
        assertFalse(second.inError);
        assertSame(firstModel, second.parentModel);
        assertSame(secondModel, second.currentModel);
        assertEquals(2, realContext.stackSize());
    }

    @Test
    void begin_IsModelStackEmptyThrows_RuntimeExceptionPropagates() {
        // GIVEN
        when(context.isModelStackEmpty()).thenThrow(new RuntimeException("boom"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> action.begin(context, "elem", attributes));
        assertEquals("boom", ex.getMessage());
        // No state changes
        assertFalse(action.inError);
        assertNull(action.parentModel);
        assertNull(action.currentModel);
    }

    @Test
    void begin_PeekModelThrows_RuntimeExceptionPropagates() {
        // GIVEN
        when(context.isModelStackEmpty()).thenReturn(false);
        when(context.peekModel()).thenThrow(new RuntimeException("peek failure"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> action.begin(context, "child", attributes));
        assertEquals("peek failure", ex.getMessage());
        // State before the exception: parentModel not set, currentModel not set
        assertFalse(action.inError);
        assertNull(action.parentModel);
        assertNull(action.currentModel);
        verify(context).isModelStackEmpty();
        verify(context).peekModel();
    }

    @Test
    void begin_GetLineNumberThrows_RuntimeExceptionPropagates() {
        // GIVEN
        TestAction custom = new TestAction(true, 0, model);
        custom.setLineNumberShouldThrow(true);
        when(context.isModelStackEmpty()).thenReturn(true);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> custom.begin(context, "elem", attributes));
        assertEquals("line number error", ex.getMessage());
        // The tag has already been set before the line‑number call
        verify(model).setTag("elem");
        verify(model, never()).setLineNumber(anyInt());
        verify(context, never()).pushModel(any());
        assertFalse(custom.inError);
        assertNull(custom.parentModel);
        assertSame(model, custom.currentModel);
    }

    @Test
    void begin_PushModelThrows_RuntimeExceptionPropagates() {
        // GIVEN
        when(context.isModelStackEmpty()).thenReturn(true);
        doThrow(new RuntimeException("push failure")).when(context).pushModel(model);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> action.begin(context, "elem", attributes));
        assertEquals("push failure", ex.getMessage());
        // Tag and line number should have been set before the push
        verify(model).setTag("elem");
        verify(model).setLineNumber(123);
        // State after exception
        assertFalse(action.inError);
        assertNull(action.parentModel);
        assertSame(model, action.currentModel);
    }

    @Test
    void begin_NullContext_ThrowsNullPointerException() {
        // GIVEN a null context
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> action.begin(null, "elem", attributes));
        // No interaction with mocks
        verifyNoInteractions(context, model);
    }

    @Test
    void begin_ModelSetTagThrows_RuntimeExceptionPropagates() {
        // GIVEN
        doThrow(new RuntimeException("setTag failure")).when(model).setTag(anyString());
        when(context.isModelStackEmpty()).thenReturn(true);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> action.begin(context, "elem", attributes));
        assertEquals("setTag failure", ex.getMessage());
        // No further interactions after the exception
        verify(model).setTag("elem");
        verify(model, never()).setLineNumber(anyInt());
        verify(context, never()).pushModel(any());
        assertFalse(action.inError);
        assertNull(action.parentModel);
        assertNull(action.currentModel);
    }

    @Test
    void begin_ModelSetLineNumberThrows_RuntimeExceptionPropagates() {
        // GIVEN
        doThrow(new RuntimeException("setLineNumber failure")).when(model).setLineNumber(anyInt());
        when(context.isModelStackEmpty()).thenReturn(true);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> action.begin(context, "elem", attributes));
        assertEquals("setLineNumber failure", ex.getMessage());
        // Tag should have been set, line number throws
        verify(model).setTag("elem");
        verify(model).setLineNumber(123);
        verify(context, never()).pushModel(any());
        assertFalse(action.inError);
        assertNull(action.parentModel);
        assertSame(model, action.currentModel);
    }
}