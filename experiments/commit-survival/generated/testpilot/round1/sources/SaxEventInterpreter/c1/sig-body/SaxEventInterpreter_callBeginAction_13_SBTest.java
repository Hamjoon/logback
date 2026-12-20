package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.ActionException;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class SaxEventInterpreter_callBeginAction_13_SBTest {

    @Test
    public void testCallBeginAction() throws Exception {
        // -----------------------------------------------------------------
        // Set up a minimal SaxEventInterpreter with a dummy context
        // -----------------------------------------------------------------
        Context context = new ContextBase();
        InterpretationContext ic = new InterpretationContext(context, "test");
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ic);

        // Replace the private 'cai' field with a Mockito mock so we can verify error logging
        ContextAwareImpl mockCai = mock(ContextAwareImpl.class);
        Field caiField = SaxEventInterpreter.class.getDeclaredField("cai");
        caiField.setAccessible(true);
        caiField.set(interpreter, mockCai);

        // Mock Attributes – its content is irrelevant for this test
        Attributes attrs = mock(Attributes.class);

        // -----------------------------------------------------------------
        // 1) applicableAction == null  →  method should return silently
        // -----------------------------------------------------------------
        interpreter.callBeginAction(null, "nullTag", attrs);
        // No interaction with the mocked ContextAwareImpl
        verifyNoInteractions(mockCai);

        // -----------------------------------------------------------------
        // 2) Action throws ActionException → should be caught and logged
        // -----------------------------------------------------------------
        Action actionWithActionException = mock(Action.class);
        ActionException ae = new ActionException("simulated ActionException");
        doThrow(ae).when(actionWithActionException).begin(any(), eq("actionExcTag"), any());

        // reset mock to clear previous verification state
        reset(mockCai);
        interpreter.callBeginAction(actionWithActionException, "actionExcTag", attrs);
        // Verify that addError was called with the expected message and exception
        verify(mockCai, times(1)).addError(
                contains("ActionException in Action for tag [actionExcTag]"),
                same(ae));

        // -----------------------------------------------------------------
        // 3) Action throws RuntimeException → should be caught and logged
        // -----------------------------------------------------------------
        Action actionWithRuntimeException = mock(Action.class);
        RuntimeException re = new RuntimeException("simulated RuntimeException");
        doThrow(re).when(actionWithRuntimeException).begin(any(), eq("runtimeExcTag"), any());

        reset(mockCai);
        interpreter.callBeginAction(actionWithRuntimeException, "runtimeExcTag", attrs);
        verify(mockCai, times(1)).addError(
                contains("RuntimeException in Action for tag [runtimeExcTag]"),
                same(re));
    }
}
