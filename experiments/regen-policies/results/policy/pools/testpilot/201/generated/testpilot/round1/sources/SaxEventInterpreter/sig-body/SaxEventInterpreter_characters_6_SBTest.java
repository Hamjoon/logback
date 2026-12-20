package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.mockito.Mockito.*;

public class SaxEventInterpreter_characters_6_SBTest {

    @Test
    public void testCharacters() throws Exception {
        // ----- prepare a spy of SaxEventInterpreter ---------------------------------
        SaxEventInterpreter interpreter = new SaxEventInterpreter();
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

        // ----- verify that callBodyAction was invoked with trimmed text ---------------
        verify(spy, times(1)).callBodyAction(mockAction, "hello");

        // ----- now test the empty/blank body case ------------------------------------
        // reset interactions on the spy
        reset(spy);
        // keep the same actionStack (already set)
        when(bodyEvent.getText()).thenReturn("   "); // only blanks

        // invoke again
        spy.characters(bodyEvent);

        // ----- verify that callBodyAction was NOT invoked ----------------------------
        verify(spy, never()).callBodyAction(any(Action.class), anyString());
    }
}
