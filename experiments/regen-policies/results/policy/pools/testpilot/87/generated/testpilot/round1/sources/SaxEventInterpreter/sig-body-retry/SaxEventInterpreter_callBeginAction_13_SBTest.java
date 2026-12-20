package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link SaxEventInterpreter#callBeginAction(Action, String, Attributes)}.
 */
public class SaxEventInterpreter_callBeginAction_13_SBTest {

    @Test
    public void testCallBeginAction() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a SaxEventInterpreter instance and inject the minimal required
        // collaborators via reflection (the fields are package‑private in the
        // original class).
        // --------------------------------------------------------------------
        Context mockContext = mock(Context.class);
        RuleStore mockRuleStore = mock(RuleStore.class);
        ElementPath mockElementPath = mock(ElementPath.class);
        when(mockElementPath.duplicate()).thenReturn(mockElementPath);
        List<SaxEvent> emptyEventList = Collections.emptyList();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext, mockRuleStore, mockElementPath, emptyEventList);

        // Mock the InterpretationContext that will be passed to the Action.
        InterpretationContext mockInterpretationContext = mock(InterpretationContext.class);
        // Mock ContextAwareImpl – only addError(String, Throwable) is used.
        ContextAwareImpl mockCai = mock(ContextAwareImpl.class);

        // Inject the mocks into the interpreter (package‑private fields).
        setField(interpreter, "interpretationContext", mockInterpretationContext);
        setField(interpreter, "cai", mockCai);
        // elementPath is already supplied via constructor, but we keep the
        // same mock for consistency.
        setField(interpreter, "elementPath", mockElementPath);

        // --------------------------------------------------------------------
        // 1) Normal flow – the Action's begin method should be invoked with the
        //    exact arguments we supplied.
        // --------------------------------------------------------------------
        Action mockAction = mock(Action.class);
        Attributes mockAttrs = mock(Attributes.class);
        String tagName = "sampleTag";

        interpreter.callBeginAction(mockAction, tagName, mockAttrs);

        // Verify that begin was called once with the correct parameters.
        verify(mockAction, times(1)).begin(mockInterpretationContext, tagName, mockAttrs);
        // No error should have been reported.
        verifyNoInteractions(mockCai);

        // --------------------------------------------------------------------
        // 2) Null Action – the method must simply return without throwing.
        // --------------------------------------------------------------------
        interpreter.callBeginAction(null, "anyTag", mockAttrs);
        // Nothing to verify – just ensure no exception propagates.

        // --------------------------------------------------------------------
        // 3) Action that throws a RuntimeException – the exception must be
        //    caught internally and an error reported via the ContextAwareImpl.
        // --------------------------------------------------------------------
        Action throwingAction = mock(Action.class);
        RuntimeException runtimeEx = new RuntimeException("boom");
        doThrow(runtimeEx).when(throwingAction).begin(any(), anyString(), any());

        interpreter.callBeginAction(throwingAction, "badTag", mockAttrs);

        // The begin method was still invoked (and threw).
        verify(throwingAction, times(1)).begin(mockInterpretationContext, "badTag", mockAttrs);
        // The interpreter must have called cai.addError with the exception.
        verify(mockCai, times(1)).addError(contains("RuntimeException in Action for tag [badTag]"), eq(runtimeEx));
    }

    /**
     * Utility to set a (possibly non‑public) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
