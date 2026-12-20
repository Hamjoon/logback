package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.EndEvent;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Stack;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SaxEventInterpreter_endElement_7_SBTest {

    @Test
    public void testEndElement() throws Exception {
        // ------------------------------------------------------------
        // 1. Set up Logback context and interpretation context
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();
        InterpretationContext ic = new InterpretationContext(context, "test-ic");
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ic);

        // ------------------------------------------------------------
        // 2. Create a mock Action and push it onto the interpreter's
        //    private actionStack via reflection
        // ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Stack<Action> actionStack = (Stack<Action>) getPrivateField(interpreter, "actionStack");
        Action mockAction = mock(Action.class);
        // make the mock return a NOPAction for begin/end if needed (not required here)
        actionStack.push(mockAction);

        // ------------------------------------------------------------
        // 3. Build an EndEvent (locator can be null for this test)
        // ------------------------------------------------------------
        EndEvent endEvent = new EndEvent(null, "someNs", "someLocal", "someQName");

        // ------------------------------------------------------------
        // 4. Invoke the method under test
        // ------------------------------------------------------------
        interpreter.endElement(endEvent);

        // ------------------------------------------------------------
        // 5. Verify that the mock Action's end method was called exactly
        //    once with the same InterpretationContext instance
        // ------------------------------------------------------------
        verify(mockAction, times(1)).end(ic);

        // ------------------------------------------------------------
        // 6. Verify that the actionStack is now empty (the action was popped)
        // ------------------------------------------------------------
        assertTrue("actionStack should be empty after endElement", actionStack.isEmpty());
    }

    /**
     * Utility method to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
