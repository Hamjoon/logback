package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class SaxEventInterpreter_characters_6_SBTest {

    @Test
    public void testCharacters() throws Exception {
        // ----- prepare a spy of SaxEventInterpreter ---------------------------------
        // SaxEventInterpreter has a non‑default constructor, so we provide mocks for the
        // required arguments.
        Context mockContext = mock(Context.class);
        RuleStore mockRuleStore = mock(RuleStore.class);
        ElementPath mockElementPath = mock(ElementPath.class);
        List<SaxEvent> emptyEventList = new ArrayList<>();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext, mockRuleStore, mockElementPath, emptyEventList);
        SaxEventInterpreter spy = Mockito.spy(interpreter);

        // ----- push a mock Action onto the interpreter's actionStack -----------------
        Action mockAction = mock(Action.class);
        Stack<Action> stack = new Stack<>();
        stack.push(mockAction);
        Field actionStackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        actionStackField.setAccessible(true);
        actionStackField.set(spy, stack);

        // ----- create a mock BodyEvent with a non‑empty body -------------------------
        BodyEvent bodyEvent = mock(BodyEvent.class);
        when(bodyEvent.getText()).thenReturn("  hello  ");

        // the interpreter reads the locator directly from the event (public field)
        Locator mockLocator = mock(Locator.class);
        Field locatorField = BodyEvent.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        locatorField.set(bodyEvent, mockLocator);

        // ----- invoke characters() ---------------------------------------------------
        spy.characters(bodyEvent);

        // ----- verify that the Action's body method was invoked with trimmed text -----
        verify(mockAction, times(1)).body(any(InterpretationContext.class), eq("hello"));

        // ----- now test the empty/blank body case ------------------------------------
        // reset interactions on the spy and the mock action
        reset(spy, mockAction);
        // keep the same actionStack (already set)
        when(bodyEvent.getText()).thenReturn("   "); // only blanks

        // invoke again
        spy.characters(bodyEvent);

        // ----- verify that the Action's body method was NOT invoked ------------------
        verify(mockAction, never()).body(any(InterpretationContext.class), anyString());
    }
}
