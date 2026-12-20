package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayDeque;
import java.util.Deque;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BaseModelAction_begin_Test {

    @Mock
    private SaxEventInterpretationContext mockContext;

    @Mock
    private Attributes mockAttributes;

    @Mock
    private Model mockModel;

    @Mock
    private Model mockParentModel;

//     private TestAction actionWithPreconditions;

//     private TestAction actionWithoutPreconditions;

    /**
     * Functional interface to allow custom line‑number logic per test.
     * The provider is kept only for compatibility with the existing test
     * constructor; it is **not** used to override any behaviour because
     * {@code Action#getLineNumber} is static and cannot be overridden.
     */
    @FunctionalInterface
    interface LineNumberProvider {

        int getLineNumber(SaxEventInterpretationContext ctx) throws Exception;
    }

    /**
     * Functional interface to allow custom line‑number logic per test.
     * The provider is kept only for compatibility with the existing test
     * constructor; it is **not** used to override any behaviour because
     * {@code Action#getLineNumber} is static and cannot be overridden.
     */
    @FunctionalInterface
//     interface LineNumberProvider {

        int getLineNumber(SaxEventInterpretationContext ctx) throws Exception;
    }

    /**
     * Functional interface to allow custom line‑number logic per test.
     */
    @FunctionalInterface
//     interface LineNumberProvider {

        int getLineNumber(SaxEventInterpretationContext ctx) throws Exception;
    }

    /**
     * Functional interface to allow custom line‑number logic per test.
     */
    @FunctionalInterface
//     interface LineNumberProvider {

        int getLineNumber(SaxEventInterpretationContext ctx) throws Exception;
    }

    /**
     * Functional interface to allow custom line‑number logic per test.
     */
    @FunctionalInterface
//     interface LineNumberProvider {

        int getLineNumber(SaxEventInterpretationContext ctx) throws Exception;
    }

    /**
     * Concrete implementation of the abstract {@link BaseModelAction} used for testing.
     */
    private static class TestAction extends BaseModelAction {

        /**
         * Controls the return value of {@link #validPreconditions(...)}.
         */
        private final boolean preconditionsOk;

        /**
         * Model that will be returned by {@link #buildCurrentModel(...)}.
         */
        private final Model modelToBuild;

        /**
         * Captured Attributes passed to {@link #buildCurrentModel(...)} (used in one test).
         */
        private Attributes capturedAttributes;

        /**
         * Optional provider – kept only for compatibility with the original test signature.
         */
        @SuppressWarnings("unused")
        private final LineNumberProvider lineNumberProvider;

        TestAction(boolean preconditionsOk, Model modelToBuild) {
            // default line number = 42
            this(preconditionsOk, modelToBuild, ctx -> 42);
        }

        TestAction(boolean preconditionsOk, Model modelToBuild, LineNumberProvider lineNumberProvider) {
            this.preconditionsOk = preconditionsOk;
            this.modelToBuild = modelToBuild;
            this.lineNumberProvider = lineNumberProvider;
        }

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
            return preconditionsOk;
        }

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext, String name, Attributes attributes) {
            this.capturedAttributes = attributes;
            return modelToBuild;
        }

        @Override
        public void body(SaxEventInterpretationContext ec, String body) throws ActionException {
            // not needed for this test
        }

        @Override
        public void end(SaxEventInterpretationContext saxEventInterpretationContext, String name) throws ActionException {
            // not needed for this test
        }

        /**
         * Helper for tests to retrieve the captured Attributes.
         */
        Attributes getCapturedAttributes() {
            return capturedAttributes;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default the context reports an empty model stack.
        when(mockContext.isModelStackEmpty()).thenReturn(true);
        // Create two actions: one where pre‑conditions succeed, another where they fail.
        actionWithPreconditions = new TestAction(true, mockModel);
        actionWithoutPreconditions = new TestAction(false, mockModel);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep each test isolated.
        clearInvocations(mockContext, mockModel, mockParentModel);
    }

    @Test
    void begin_whenPreconditionsFail_setsInErrorAndLeavesModelsUntouched() throws ActionException {
        // GIVEN – preconditions are forced to fail via the TestAction instance
        // WHEN
        actionWithoutPreconditions.begin(mockContext, "someTag", mockAttributes);
        // THEN
        assertTrue(actionWithoutPreconditions.inError, "inError should be true when preconditions fail");
        assertNull(actionWithoutPreconditions.currentModel, "currentModel must remain null on failure");
        assertNull(actionWithoutPreconditions.parentModel, "parentModel must remain null on failure");
        // No interaction with the model or the context stack should have occurred.
        verifyNoInteractions(mockModel, mockContext);
    }

    @Test
    void begin_whenPreconditionsPass_initialisesModelAndUpdatesContext() throws ActionException {
        // GIVEN – a non‑empty model stack so a parent model exists
        when(mockContext.isModelStackEmpty()).thenReturn(false);
        when(mockContext.peekModel()).thenReturn(mockParentModel);
        // WHEN
        actionWithPreconditions.begin(mockContext, "testTag", mockAttributes);
        // THEN
        assertFalse(actionWithPreconditions.inError, "inError must be false when preconditions succeed");
        assertSame(mockModel, actionWithPreconditions.currentModel, "currentModel should be the model built by the action");
        assertSame(mockParentModel, actionWithPreconditions.parentModel, "parentModel should be the model on top of the stack");
        // Verify that the model received the correct tag and line number.
        verify(mockModel).setTag("testTag");
        verify(mockModel).setLineNumber(42);
        // Verify that the model was pushed onto the context stack.
        verify(mockContext).pushModel(mockModel);
    }

    @Test
    void begin_withValidPreconditions_andEmptyModelStack_initialisesModelWithoutParent() throws ActionException {
        // GIVEN – stack is empty (default behaviour)
        // WHEN
        actionWithPreconditions.begin(mockContext, "logger", mockAttributes);
        // THEN
        assertFalse(actionWithPreconditions.inError);
        assertNull(actionWithPreconditions.parentModel, "parentModel must stay null when stack is empty");
        assertSame(mockModel, actionWithPreconditions.currentModel);
        verify(mockModel).setTag("logger");
        verify(mockModel).setLineNumber(42);
        verify(mockContext).pushModel(mockModel);
    }

    @Test
    void begin_forwardsAttributesToBuildCurrentModel() throws ActionException {
        // GIVEN – a distinct Attributes instance
        Attributes customAttrs = mock(Attributes.class);
        TestAction action = new TestAction(true, mockModel);
        // WHEN
        action.begin(mockContext, "encoder", customAttrs);
        // THEN
        assertSame(customAttrs, action.getCapturedAttributes(), "Attributes passed to begin must be forwarded unchanged to buildCurrentModel");
        verify(mockModel).setTag("encoder");
        verify(mockModel).setLineNumber(42);
        verify(mockContext).pushModel(mockModel);
    }

    @Test
    void begin_usesLineNumberProvidedByContext() throws ActionException {
        // GIVEN – Action.getLineNumber(context) will return a specific line number
        try (MockedStatic<Action> mocked = mockStatic(Action.class)) {
            mocked.when(() -> Action.getLineNumber(mockContext)).thenReturn(123);
            TestAction action = new TestAction(true, mockModel);
            // WHEN
            action.begin(mockContext, "root", mockAttributes);
            // THEN
            assertFalse(action.inError);
            verify(mockModel).setLineNumber(123);
            verify(mockModel).setTag("root");
            verify(mockContext).pushModel(mockModel);
        }
    }

    @Test
    void begin_multipleConsecutiveCalls_updatesParentModelAccordingly() throws ActionException {
        // GIVEN – use a real stack implementation to mimic context behaviour
        Deque<Model> modelStack = new ArrayDeque<>();
        SaxEventInterpretationContext realContext = mock(SaxEventInterpretationContext.class);
        when(realContext.isModelStackEmpty()).thenAnswer(inv -> modelStack.isEmpty());
        when(realContext.peekModel()).thenAnswer(inv -> modelStack.peek());
        doAnswer(inv -> {
            Model m = inv.getArgument(0);
            modelStack.push(m);
            return null;
        }).when(realContext).pushModel(any(Model.class));
        // First call – creates firstModel
        Model firstModel = mock(Model.class);
        TestAction firstAction = new TestAction(true, firstModel);
        firstAction.begin(realContext, "first", mockAttributes);
        // Verify first call state
        assertFalse(firstAction.inError);
        assertNull(firstAction.parentModel);
        assertSame(firstModel, firstAction.currentModel);
        verify(firstModel).setTag("first");
        verify(firstModel).setLineNumber(42);
        verify(realContext).pushModel(firstModel);
        // Second call – should see firstModel as parent
        Model secondModel = mock(Model.class);
        TestAction secondAction = new TestAction(true, secondModel);
        secondAction.begin(realContext, "second", mockAttributes);
        // Verify second call state
        assertFalse(secondAction.inError);
        assertSame(firstModel, secondAction.parentModel, "parentModel should be the model pushed by the first call");
        assertSame(secondModel, secondAction.currentModel);
        verify(secondModel).setTag("second");
        verify(secondModel).setLineNumber(42);
        verify(realContext).pushModel(secondModel);
        // Final stack order: top = secondModel, then firstModel
        assertEquals(secondModel, modelStack.peek());
        modelStack.pop();
        assertEquals(firstModel, modelStack.peek());
    }

    @Test
    void begin_nullTagName_throwsNullPointerException() {
        // GIVEN – configure the mock model to throw NPE when setTag(null) is called
        doThrow(new NullPointerException("tag is null")).when(mockModel).setTag(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> actionWithPreconditions.begin(mockContext, null, mockAttributes), "Calling begin with a null tag name should result in NullPointerException");
    }

    @Test
    void begin_buildCurrentModelReturnsNull_throwsNullPointerException() {
        // GIVEN – an action that returns null from buildCurrentModel
        TestAction action = new TestAction(true, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> action.begin(mockContext, "someTag", mockAttributes), "If buildCurrentModel returns null, a NullPointerException should be thrown when accessing the model");
    }

    @Test
    void begin_buildCurrentModelThrowsActionException_propagatesException() {
        // GIVEN – an action whose buildCurrentModel throws ActionException
        TestAction action = new TestAction(true, null) {

            @Override
            protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext, String name, Attributes attributes) {
                throw new ActionException("building failed");
            }
        };
        // WHEN / THEN
        ActionException ex = assertThrows(ActionException.class, () -> action.begin(mockContext, "faultyTag", mockAttributes), "ActionException from buildCurrentModel must propagate");
        assertEquals("building failed", ex.getMessage());
    }

    @Test
    void begin_contextIsModelStackEmptyThrowsRuntimeException_propagates() {
        // GIVEN – make isModelStackEmpty throw
        when(mockContext.isModelStackEmpty()).thenThrow(new RuntimeException("stack check failed"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> actionWithPreconditions.begin(mockContext, "tag", mockAttributes));
        assertEquals("stack check failed", ex.getMessage());
    }

    @Test
    void begin_contextPeekModelThrowsRuntimeException_propagates() {
        // GIVEN – non‑empty stack but peekModel throws
        when(mockContext.isModelStackEmpty()).thenReturn(false);
        when(mockContext.peekModel()).thenThrow(new RuntimeException("peek failed"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> actionWithPreconditions.begin(mockContext, "tag", mockAttributes));
        assertEquals("peek failed", ex.getMessage());
    }

    @Test
    void begin_getLineNumberThrowsNumberFormatException_propagates() {
        // GIVEN – an action whose line‑number provider throws NumberFormatException
        TestAction action = new TestAction(true, mockModel, ctx -> {
            throw new NumberFormatException("bad line number");
        });
        // WHEN / THEN
        NumberFormatException ex = assertThrows(NumberFormatException.class, () -> action.begin(mockContext, "tag", mockAttributes));
        assertEquals("bad line number", ex.getMessage());
    }

    @Test
    void begin_contextPushModelThrowsRuntimeException_propagates() {
        // GIVEN – pushModel throws
        doThrow(new RuntimeException("push failed")).when(mockContext).pushModel(any(Model.class));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> actionWithPreconditions.begin(mockContext, "tag", mockAttributes));
        assertEquals("push failed", ex.getMessage());
    }
}