package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ActionException;
import org.junit.Test;
import org.mockito.ArgumentMatchers;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SaxEventInterpreter_callBeginAction_13_SBTest {

    @Test
    public void testCallBeginAction() throws Exception {
        // -----------------------------------------------------------------
        // Common test fixtures
        // -----------------------------------------------------------------
        ContextAwareImpl cai = mock(ContextAwareImpl.class);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(cai);
        Attributes attrs = mock(Attributes.class);

        // -----------------------------------------------------------------
        // 1. applicableAction == null  →  method returns silently
        // -----------------------------------------------------------------
        interpreter.callBeginAction(null, "nullTag", attrs);
        // No interaction with the ContextAwareImpl should have happened
        verifyNoMoreInteractions(cai);

        // reset mock for the next scenario
        reset(cai);

        // -----------------------------------------------------------------
        // 2. Action throws ActionException → error is reported via cai.addError
        // -----------------------------------------------------------------
        Action actionWithActionException = mock(Action.class);
        ActionException actionExc = new ActionException("simulated ActionException");
        doThrow(actionExc)
                .when(actionWithActionException)
                .begin(ArgumentMatchers.any(), eq("badTag"), eq(attrs));

        interpreter.callBeginAction(actionWithActionException, "badTag", attrs);
        verify(cai).addError(eq("ActionException in Action for tag [badTag]"), eq(actionExc));

        // reset mock for the next scenario
        reset(cai);

        // -----------------------------------------------------------------
        // 3. Action throws RuntimeException → error is reported via cai.addError
        // -----------------------------------------------------------------
        Action actionWithRuntimeException = mock(Action.class);
        RuntimeException runtimeExc = new RuntimeException("simulated RuntimeException");
        doThrow(runtimeExc)
                .when(actionWithRuntimeException)
                .begin(ArgumentMatchers.any(), eq("runTag"), eq(attrs));

        interpreter.callBeginAction(actionWithRuntimeException, "runTag", attrs);
        verify(cai).addError(eq("RuntimeException in Action for tag [runTag]"), eq(runtimeExc));

        // reset mock for the next scenario
        reset(cai);

        // -----------------------------------------------------------------
        // 4. Normal action (no exception) → begin is invoked, no error logged
        // -----------------------------------------------------------------
        Action normalAction = mock(Action.class);
        interpreter.callBeginAction(normalAction, "goodTag", attrs);
        verify(normalAction).begin(ArgumentMatchers.any(), eq("goodTag"), eq(attrs));
        verifyNoMoreInteractions(cai);
    }
}
