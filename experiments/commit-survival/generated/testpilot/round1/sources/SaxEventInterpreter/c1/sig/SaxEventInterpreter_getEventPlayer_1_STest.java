package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link SaxEventInterpreter#getEventPlayer()}.
 */
public class SaxEventInterpreter_getEventPlayer_1_STest {

    @Test
    public void testGetEventPlayer() throws Exception {
        // -----------------------------------------------------------------
        // 1. Set up interpreter with a mock Action for a simple element path.
        // -----------------------------------------------------------------
        SaxEventInterpreter interpreter = new SaxEventInterpreter();
        interpreter.setContext(new ContextBase());

        @SuppressWarnings("unchecked")
        Action mockAction = mock(Action.class);
        // the element path used by SaxEventInterpreter is the element name itself
        interpreter.addElementAction("root", mockAction);

        // -----------------------------------------------------------------
        // 2. Create a tiny event stream that represents <root>text</root>.
        // -----------------------------------------------------------------
        List<SaxEvent> events = new ArrayList<>();
        events.add(new StartEvent("root", (Attributes) null));
        events.add(new BodyEvent("some text"));
        events.add(new EndEvent("root"));

        // Feed the events to the interpreter – this is what the parser would do.
        for (SaxEvent e : events) {
            interpreter.addEvent(e);
        }

        // -----------------------------------------------------------------
        // 3. Obtain the EventPlayer and ask it to play the recorded events.
        // -----------------------------------------------------------------
        SaxEventInterpreter.EventPlayer player = interpreter.getEventPlayer();
        // The concrete EventPlayer in Logback has a no‑arg play() method.
        player.play();

        // -----------------------------------------------------------------
        // 4. Verify that the mock Action received the expected callbacks.
        // -----------------------------------------------------------------
        // begin should be called once with the element name "root" and null attributes
        verify(mockAction, times(1)).begin(eq(interpreter.getContext()), eq("root"), isNull());

        // body should be called once with the exact text we supplied
        verify(mockAction, times(1)).body(eq(interpreter.getContext()), eq("some text"));

        // end should be called once with the element name "root"
        verify(mockAction, times(1)).end(eq(interpreter.getContext()), eq("root"));
    }
}
