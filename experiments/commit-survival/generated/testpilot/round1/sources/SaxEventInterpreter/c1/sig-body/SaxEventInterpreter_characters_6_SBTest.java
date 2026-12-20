package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SaxEventInterpreter_characters_6_SBTest {

    @Test
    public void testCharacters() throws Exception {
        // ---------- scenario 1 : non‑empty, trimmed body ----------
        Context mockContext = mock(Context.class);
        Locator mockLocator = mock(Locator.class);
        Action mockAction = mock(Action.class);

        // Spy the interpreter so we can verify the protected callBodyAction method
        SaxEventInterpreter interpreter = spy(new SaxEventInterpreter(mockContext));

        // Push the mock action onto the interpreter's internal action stack
        Field stackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Action> actionStack = (Stack<Action>) stackField.get(interpreter);
        actionStack.push(mockAction);

        // Stub out the real callBodyAction – we only want to verify that it is invoked
        doNothing().when(interpreter).callBodyAction(any(Action.class), anyString());

        // Body with surrounding whitespace – should be trimmed to "hello"
        BodyEvent nonEmptyEvent = new BodyEvent(this, mockLocator, "  hello  ");
        interpreter.characters(nonEmptyEvent);

        // Verify that callBodyAction was invoked exactly once with the trimmed text
        verify(interpreter, times(1)).callBodyAction(eq(mockAction), eq("hello"));

        // ---------- scenario 2 : body only whitespace (no call) ----------
        SaxEventInterpreter interpreterEmpty = spy(new SaxEventInterpreter(mockContext));
        // reuse the same mock action
        Field stackField2 = SaxEventInterpreter.class.getDeclaredField("actionStack");
        stackField2.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Action> actionStack2 = (Stack<Action>) stackField2.get(interpreterEmpty);
        actionStack2.push(mockAction);
        doNothing().when(interpreterEmpty).callBodyAction(any(Action.class), anyString());

        // Body consisting solely of whitespace – after trim length is 0, so no call
        BodyEvent emptyEvent = new BodyEvent(this, mockLocator, "   \t\n");
        interpreterEmpty.characters(emptyEvent);

        // Verify that callBodyAction was never invoked for the empty/whitespace body
        verify(interpreterEmpty, never()).callBodyAction(any(Action.class), anyString());
    }
}
