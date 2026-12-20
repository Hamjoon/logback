package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_startDocument_4_STest {

    /**
     * A thin wrapper around {@link SaxEventInterpreter} that makes the
     * protected {@code startElement} method public and exposes the internal
     * {@code eventList} for test verification.
     */
    private static class TestableSaxEventInterpreter extends SaxEventInterpreter {

        TestableSaxEventInterpreter(Context context,
                                    RuleStore ruleStore,
                                    ElementPath elementPath,
                                    List<SaxEvent> eventList) {
            super(context, ruleStore, elementPath, eventList);
        }

        @Override
        public void startElement(String uri,
                                 String localName,
                                 String qName,
                                 Attributes attributes) throws SAXException {
            super.startElement(uri, localName, qName, attributes);
        }

        /** Returns the list that stores the collected {@link SaxEvent}s. */
        List<SaxEvent> getEvents() {
            return super.eventList;   // {@code eventList} is protected in the superclass
        }
    }

    @Test
    public void testStartDocument() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create the objects required by SaxEventInterpreter
        // -----------------------------------------------------------------
        Context context = new ContextBase();
        RuleStore ruleStore = new RuleStore();          // default rule store
        ElementPath elementPath = new ElementPath();    // empty element path
        List<SaxEvent> eventList = new ArrayList<>();   // the list that will be filled

        TestableSaxEventInterpreter interpreter =
                new TestableSaxEventInterpreter(context, ruleStore, elementPath, eventList);

        // -----------------------------------------------------------------
        // Act 1 – first startDocument()
        // -----------------------------------------------------------------
        interpreter.startDocument();

        // -----------------------------------------------------------------
        // Assert 1 – a fresh startDocument() should clear any previous events
        //            and add exactly one DocumentStartEvent.
        // -----------------------------------------------------------------
        List<SaxEvent> eventsAfterFirstStart = interpreter.getEvents();
        assertNotNull("Event list must not be null", eventsAfterFirstStart);
        assertEquals("Exactly one event (DocumentStartEvent) should be present after first startDocument()",
                1, eventsAfterFirstStart.size());
        assertTrue("The event must be a DocumentStartEvent",
                eventsAfterFirstStart.get(0) instanceof DocumentStartEvent);

        // -----------------------------------------------------------------
        // Act 2 – add a dummy start element event
        // -----------------------------------------------------------------
        Attributes mockAttrs = Mockito.mock(Attributes.class);
        interpreter.startElement("", "testElement", "testElement", mockAttrs);

        // -----------------------------------------------------------------
        // Assert 2 – the list now contains the DocumentStartEvent + the new StartEvent
        // -----------------------------------------------------------------
        List<SaxEvent> eventsAfterElement = interpreter.getEvents();
        assertEquals("Two events should be recorded after startElement()", 2, eventsAfterElement.size());
        assertTrue("Second recorded event should be a StartEvent",
                eventsAfterElement.get(1) instanceof StartEvent);

        // -----------------------------------------------------------------
        // Act 3 – call startDocument() again; it must reset the list
        // -----------------------------------------------------------------
        interpreter.startDocument();

        // -----------------------------------------------------------------
        // Assert 3 – the list is cleared and contains only a fresh DocumentStartEvent
        // -----------------------------------------------------------------
        List<SaxEvent> eventsAfterSecondStart = interpreter.getEvents();
        assertNotNull("Event list must not be null after second startDocument()", eventsAfterSecondStart);
        assertEquals("After second startDocument() only one event (DocumentStartEvent) should remain",
                1, eventsAfterSecondStart.size());
        assertTrue("The remaining event must be a DocumentStartEvent",
                eventsAfterSecondStart.get(0) instanceof DocumentStartEvent);
    }
}
