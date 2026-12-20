package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.mockito.Mockito.*;

public class SaxEventInterpreter_characters_6_SBTest {

    @Test
    public void testCharacters() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a real SaxEventInterpreter (or a subclass if the class is
        //    abstract – in Logback it is concrete) and spy on it so we can
        //    verify the protected callBodyAction method.
        // -----------------------------------------------------------------
        SaxEventInterpreter interpreter = Mockito.spy(new SaxEventInterpreter());

        // -----------------------------------------------------------------
        // 2. Prepare the internal action stack: push a mock Action that will be
        //    the "applicableAction" used by the characters() method.
        // -----------------------------------------------------------------
        Action mockAction = mock(Action.class);
        // The interpreter keeps a Stack<Action> called "actionStack".
        Field stackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Action> actionStack = (Stack<Action>) stackField.get(interpreter);
        actionStack.push(mockAction);

        // -----------------------------------------------------------------
        // 3. Create a BodyEvent with surrounding whitespace.  The BodyEvent
        //    class has a public field named "locator" that the method reads,
        //    but the value is irrelevant for this test – we set it to null.
        // -----------------------------------------------------------------
        BodyEvent bodyEvent = mock(BodyEvent.class);
        when(bodyEvent.getText()).thenReturn("   hello world   ");
        // set the public field `locator` to null (required by the method)
        Field locatorField = BodyEvent.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        locatorField.set(bodyEvent, null);

        // -----------------------------------------------------------------
        // 4. Invoke the method under test.
        // -----------------------------------------------------------------
        interpreter.characters(bodyEvent);

        // -----------------------------------------------------------------
        // 5. Verify that the interpreter called the protected
        //    callBodyAction(Action, String) with the trimmed body.
        // -----------------------------------------------------------------
        verify(interpreter, times(1)).callBodyAction(eq(mockAction), eq("hello world"));
    }
}
