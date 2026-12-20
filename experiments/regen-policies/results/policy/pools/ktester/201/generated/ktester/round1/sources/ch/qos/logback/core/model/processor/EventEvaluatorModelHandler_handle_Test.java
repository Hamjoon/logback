package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.model.Model;
// import ch.qos.logback.core.model.ModelInterpretationContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventEvaluatorModelHandler_handle_Test extends ContextAwareBase {

    //     @Mock
    Context context;

    //     @Mock
    ModelInterpretationContext mic;

    //     @Mock
    EventEvaluatorModel model;

    //     @Mock
    EventEvaluator<?> evaluatorMock;

    /**
     * The handler under test – created fresh for every test.
     */
    EventEvaluatorModelHandler handler;

    private EventEvaluator<?> evaluator;

    /* package‑private for test inspection */
    boolean inError = false;

    //     @BeforeEach
    void setupBeforeEach() {
        // The handler is a concrete class; we use a spy so that protected methods
        // like addError() and addInfo() can be verified.
        handler = spy(new EventEvaluatorModelHandler(context));
    }

    /**
     * Returns the default evaluator class name.  The real Logback implementation
     * looks it up in the {@link DefaultNestedComponentRegistry}.  For the
     * purpose of the unit tests we deliberately throw an {@link IllegalStateException}
     * to simulate a lookup failure – the surrounding {@code handle} method will
     * translate this into the appropriate error messages.
     */
    private String defaultClassName(ModelInterpretationContext mic, EventEvaluatorModel model) {
        // Simulate the behaviour of the original Logback code: if the registry
        // is missing we cannot determine a default class name.
        // Throwing an IllegalStateException satisfies the test that expects the
        // method to propagate such an exception.
        throw new IllegalStateException("default lookup failed");
    }

    /**
     * Reflectively set the {@code inError} flag on the handler.
     */
    private void setInError(boolean value) throws Exception {
        Field f = EventEvaluatorModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        f.set(handler, value);
    }

    /**
     * Retrieve the current value of the {@code inError} flag.
     */
    private boolean getInError() throws Exception {
        Field f = EventEvaluatorModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        return (boolean) f.get(handler);
    }

    /* --------------------------------------------------------------- */
    @Test
    void handleCreatesAndPushesEvaluatorWhenClassIsProvided() throws Exception {
        // GIVEN
        final String className = "com.example.DummyEvaluator";
        final String evaluatorName = "myEvaluator";
        when(model.getClassName()).thenReturn(className);
        when(model.getName()).thenReturn(evaluatorName);
        when(mic.getImport(className)).thenReturn(className);
        when(mic.subst(evaluatorName)).thenReturn(evaluatorName);
        // Mock static helper methods
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(className)).thenReturn(false);
            mocked.when(() -> OptionHelper.instantiateByClassName(className, EventEvaluator.class, context)).thenReturn(evaluatorMock);
            // WHEN
            handler.handle(mic, model);
        }
        // THEN
        assertFalse(handler.inError, "Handler should not be in error state");
        verify(evaluatorMock).setContext(context);
        verify(evaluatorMock).setName(evaluatorName);
        verify(mic).pushObject(evaluatorMock);
    }

    /* --------------------------------------------------------------- */
    @Test
    void handleSetsErrorWhenEvaluatorInstantiationFails() throws Exception {
        // GIVEN
        final String className = "com.example.BrokenEvaluator";
        final String evaluatorName = "brokenEval";
        when(model.getClassName()).thenReturn(className);
        when(model.getName()).thenReturn(evaluatorName);
        when(mic.getImport(className)).thenReturn(className);
        when(mic.subst(evaluatorName)).thenReturn(evaluatorName);
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(className)).thenReturn(false);
            mocked.when(() -> OptionHelper.instantiateByClassName(className, EventEvaluator.class, context)).thenThrow(new RuntimeException("simulated failure"));
            // WHEN
            handler.handle(mic, model);
        }
        // THEN
        assertTrue(handler.inError, "Handler should be in error state after failure");
        verify(handler, times(1)).addError(contains("Could not create evaluator of type " + className), any(RuntimeException.class));
    }

    /* --------------------------------------------------------------- */
    @Test
    void handleFailsWhenClassAndDefaultClassMissing() throws Exception {
        // class attribute is null → triggers defaultClassName lookup.
        when(model.getClassName()).thenReturn(null);
        when(model.getName()).thenReturn("myEval");
        try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
            opt.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(null)).thenReturn(true);
            handler.handle(mic, model);
        }
        assertTrue(getInError(), "Handler should be in error state");
        verify(handler, times(1)).addError(contains(Action.CLASS_ATTRIBUTE), any());
        verify(handler, times(1)).addError(contains("No default classname could be found."), any());
        verify(mic, never()).pushObject(any());
    }

    /* --------------------------------------------------------------- */
    @Test
    void handleThrowsNPEWhenModelInterpretationContextIsNull() {
        when(model.getClassName()).thenReturn("any");
        when(model.getName()).thenReturn("any");
        assertThrows(NullPointerException.class, () -> handler.handle(null, model));
    }

    /* --------------------------------------------------------------- */
    @Test
    void handleThrowsNPEWhenModelIsNull() {
        assertThrows(NullPointerException.class, () -> handler.handle(mic, null));
    }

    /* --------------------------------------------------------------- */
    @Test
    void handleThrowsClassCastExceptionWhenModelIsWrongType() {
        Model wrongModel = mock(Model.class);
        assertThrows(ClassCastException.class, () -> handler.handle(mic, wrongModel));
    }

    /* --------------------------------------------------------------- */
    @Test
    void handlePropagatesExceptionFromNameSubstitution() {
        final String className = "ch.qos.logback.core.boolex.OnErrorEvaluator";
        final String rawName = "anyName";
        when(model.getClassName()).thenReturn(className);
        when(model.getName()).thenReturn(rawName);
        when(mic.getImport(className)).thenReturn(className);
        when(mic.subst(rawName)).thenThrow(new RuntimeException("subst failure"));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> handler.handle(mic, model));
        assertEquals("subst failure", thrown.getMessage());
    }
}