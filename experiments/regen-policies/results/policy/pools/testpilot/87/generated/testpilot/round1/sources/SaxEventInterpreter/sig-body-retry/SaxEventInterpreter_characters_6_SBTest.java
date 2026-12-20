package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.InterpretationContext;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Stack;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class SaxEventInterpreter_characters_6_SBTest {

    @Test
    public void testCharacters() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create the collaborators required by SaxEventInterpreter's ctor.
        // -----------------------------------------------------------------
        Context mockContext = mock(Context.class);
        RuleStore mockRuleStore = mock(RuleStore.class);
        ElementPath mockElementPath = mock(ElementPath.class);
        // an empty list of SaxEvent is sufficient for the test
        ArrayList<SaxEvent> emptyEventList = new ArrayList<>();

        // -----------------------------------------------------------------
        // 2. Instantiate a real interpreter and spy on it.
        // -----------------------------------------------------------------
        SaxEventInterpreter interpreter = Mockito.spy(
                new SaxEventInterpreter(mockContext, mockRuleStore, mockElementPath, emptyEventList));

        // -----------------------------------------------------------------
        // 3. Prepare the internal action stack: push a mock Action that will be
        //    the "applicableAction" used by the characters() method.
        // -----------------------------------------------------------------
        Action mockAction = mock(Action.class);
        Field stackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Action> actionStack = (Stack<Action>) stackField.get(interpreter);
        actionStack.push(mockAction);

        // -----------------------------------------------------------------
        // 4. Create a BodyEvent with surrounding whitespace.
        // -----------------------------------------------------------------
        BodyEvent bodyEvent = mock(BodyEvent.class);
        when(bodyEvent.getText()).thenReturn("   hello world   ");
        // the interpreter reads the public field `locator`; set it to null
        Field locatorField = BodyEvent.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        locatorField.set(bodyEvent, null);

        // -----------------------------------------------------------------
        // 5. Invoke the method under test.
        // -----------------------------------------------------------------
        interpreter.characters(bodyEvent);

        // -----------------------------------------------------------------
        // 6. Verify that the interpreter passed the trimmed text to the
        //    Action's body method.
        // -----------------------------------------------------------------
        verify(mockAction, times(1)).body(any(InterpretationContext.class), eq("hello world"));
    }
}
