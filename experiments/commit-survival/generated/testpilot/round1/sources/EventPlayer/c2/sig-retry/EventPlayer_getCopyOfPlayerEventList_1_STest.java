package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.helpers.LocatorImpl;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EventPlayer_getCopyOfPlayerEventList_1_STest {

    @Test
    public void testGetCopyOfPlayerEventList() {
        // -----------------------------------------------------------------
        // Arrange – create an EventPlayer and populate it with a few events
        // -----------------------------------------------------------------
        // a minimal SaxEventInterpreter implementation (no‑op)
        SaxEventInterpreter interpreter = new SaxEventInterpreter() {
            @Override
            public void interpret(SaxEvent event) {
                // no‑op for the purpose of this test
            }
        };

        // the list that will be managed by the EventPlayer
        List<SaxEvent> internalList = new ArrayList<>();

        // EventPlayer requires the interpreter and the backing list
        EventPlayer player = new EventPlayer(interpreter, internalList);

        // objects required by the concrete SaxEvent constructors
        ElementPath elementPath = new ElementPath();               // empty path
        String name = "root";
        String namespace = "";
        String qName = "root";
        Attributes attrs = new AttributesImpl();                  // empty attributes
        Locator locator = new LocatorImpl();                      // dummy locator

        // create the events using the full constructors expected by Logback
        StartEvent start = new StartEvent(elementPath, name, namespace, qName, attrs, locator);
        BodyEvent body = new BodyEvent("some text", locator);
        EndEvent end = new EndEvent(name, namespace, qName, locator);

        // add events to the player (the player forwards to the internal list)
        player.addEvent(start);
        player.addEvent(body);
        player.addEvent(end);

        // ---------------------------------------------------------------
        // Act – obtain a copy of the internal event list
        // ---------------------------------------------------------------
        List<SaxEvent> copy = player.getCopyOfPlayerEventList();

        // ---------------------------------------------------------------
        // Assert – the copy contains exactly the events we added, in order
        // ---------------------------------------------------------------
        assertThat(copy, contains(start, body, end));

        // ---------------------------------------------------------------
        // Assert – the copy is a separate list (mutating the player later
        // does not affect the copy)
        // ---------------------------------------------------------------
        StartEvent extra = new StartEvent(elementPath, "extra", namespace, "extra", attrs, locator);
        player.addEvent(extra); // mutate the original player after the copy was taken

        // The copy should still have size 3, not 4
        assertEquals(3, copy.size());

        // The original player now has 4 events; verify this to be sure the mutation happened
        assertEquals(4, player.getCopyOfPlayerEventList().size());

        // Additionally, ensure the copy is not the same object as the list returned on a second call
        List<SaxEvent> secondCopy = player.getCopyOfPlayerEventList();
        assertNotSame(secondCopy, copy);
    }
}
