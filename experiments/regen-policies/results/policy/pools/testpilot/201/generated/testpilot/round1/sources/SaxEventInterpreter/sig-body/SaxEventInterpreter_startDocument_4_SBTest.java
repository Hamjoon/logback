package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_startDocument_4_SBTest {

    @Test
    public void testStartDocument() throws Exception {
        // Create the interpreter (it extends ContextAwareImpl, which has a no‑arg constructor)
        SaxEventInterpreter interpreter = new SaxEventInterpreter();

        // --------------------------------------------------------------------
        // 1) Populate the interpreter with a dummy event by invoking startElement.
        //    This will cause a StartEvent to be added to the internal event list.
        // --------------------------------------------------------------------
        Attributes dummyAttrs = Mockito.mock(Attributes.class);
        interpreter.startElement("", "dummy", "dummy", dummyAttrs);

        // Use reflection to obtain the private List<SaxEvent> that holds the events.
        Field eventListField = SaxEventInterpreter.class.getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> eventList = (List<SaxEvent>) eventListField.get(interpreter);

        // Verify that the list now contains exactly one event (the StartEvent we added).
        assertEquals("Pre‑condition: event list should contain one event after startElement", 1, eventList.size());

        // --------------------------------------------------------------------
        // 2) Call startDocument – the contract of startDocument() is to reset the
        //    interpreter so that any previously collected events are discarded.
        // --------------------------------------------------------------------
        interpreter.startDocument();

        // After startDocument the internal list must be cleared.
        assertTrue("Event list must be empty after startDocument()", eventList.isEmpty());

        // --------------------------------------------------------------------
        // 3) Ensure that a subsequent startElement again adds a new event,
        //    proving that the interpreter is still functional after the reset.
        // --------------------------------------------------------------------
        interpreter.startElement("", "another", "another", dummyAttrs);
        assertEquals("A new event should be recorded after startDocument()", 1, eventList.size());
    }
}
