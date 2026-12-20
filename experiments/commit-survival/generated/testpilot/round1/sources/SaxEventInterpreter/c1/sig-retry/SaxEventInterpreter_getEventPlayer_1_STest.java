package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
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
        ContextBase context = new ContextBase();

        // RuleStore that will hold the mapping from element path -> Action
        BasicRuleStore ruleStore = new BasicRuleStore();

        // the element path we are interested in: <root>
        ElementPath rootPath = new ElementPath();
        rootPath.addElement("root");

        // mock Action that we expect to be invoked
        @SuppressWarnings("unchecked")
        Action mockAction = mock(Action.class);
        ruleStore.addRule(rootPath, mockAction);

        // interpreter needs a current (empty) element path and a list that will
        // receive the events we feed it
        List<SaxEvent> recordedEvents = new ArrayList<>();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                context,               // Context
                ruleStore,             // RuleStore
                new ElementPath(),    // current element path (empty at start)
                recordedEvents);      // list that will hold events

        // -----------------------------------------------------------------
        // 2. Create a tiny event stream that represents <root>some text</root>.
        // -----------------------------------------------------------------
        List<SaxEvent> events = new ArrayList<>();

        // StartEvent for <root>
        events.add(new StartEvent(
                rootPath,          // element path
                "root",            // element name
                null,              // namespaceURI
                null,              // qName
                (Attributes) null, // attributes
                (Locator) null));  // locator

        // BodyEvent for the text node
        events.add(new BodyEvent("some text", (Locator) null));

        // EndEvent for </root>
        events.add(new EndEvent(
                rootPath,          // element path
                "root",            // element name
                null,              // namespaceURI
                null,              // qName
                (Locator) null)); // locator

        // Feed the events to the interpreter – this mimics what the parser does.
        for (SaxEvent e : events) {
            interpreter.addEvent(e);
        }

        // -----------------------------------------------------------------
        // 3. Obtain the EventPlayer and ask it to play the recorded events.
        // -----------------------------------------------------------------
        SaxEventInterpreter.EventPlayer player = interpreter.getEventPlayer();
        player.play();

        // -----------------------------------------------------------------
        // 4. Verify that the mock Action received the expected callbacks.
        // -----------------------------------------------------------------
        // begin should be called once with the element name "root" and null attributes
        verify(mockAction, times(1)).begin(eq(context), eq("root"), isNull());

        // body should be called once with the exact text we supplied
        verify(mockAction, times(1)).body(eq(context), eq("some text"));

        // end should be called once with the element name "root"
        verify(mockAction, times(1)).end(eq(context), eq("root"));
    }
}
