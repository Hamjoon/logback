package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.stax.StaxEventRecorder;
import ch.qos.logback.core.joran.event.stax.StaxEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLEventReader;
import javax.xml.stream.events.XMLEvent;
import java.io.StringReader;

import static org.junit.Assert.*;

public class StaxEventRecorder_getLastEvent_3_STest {

    @Test
    public void testGetLastEvent() throws Exception {
        // Create a recorder with a dummy Context and verify that initially there is no last event.
        StaxEventRecorder recorder = new StaxEventRecorder(new ContextBase());
        assertNull("Last event should be null before any events are recorded", recorder.getLastEvent());

        // Prepare two simple StAX events (START_ELEMENT and END_ELEMENT) from a tiny XML fragment.
        XMLInputFactory factory = XMLInputFactory.newInstance();
        String xml = "<root><child/></root>";
        XMLEventReader xmlReader = factory.createXMLEventReader(new StringReader(xml));

        // First event: the START_ELEMENT of <root>
        XMLEvent startEvent = null;
        while (xmlReader.hasNext()) {
            XMLEvent ev = xmlReader.nextEvent();
            if (ev.isStartElement()) {
                startEvent = ev;
                break;
            }
        }

        // Second event: the END_ELEMENT of </root>
        XMLEvent endEvent = null;
        while (xmlReader.hasNext()) {
            XMLEvent ev = xmlReader.nextEvent();
            if (ev.isEndElement()) {
                endEvent = ev;
                break;
            }
        }

        // Wrap the XMLEvents into StaxEvent objects required by the recorder.
        ElementPath dummyPath = new ElementPath(); // path is not relevant for this test
        StaxEvent staxStart = new StaxEvent(startEvent, dummyPath);
        StaxEvent staxEnd = new StaxEvent(endEvent, dummyPath);

        // Record the events via the public handleEvent method.
        recorder.handleEvent(staxStart);
        recorder.handleEvent(staxEnd);

        // The last recorded event should be the END_ELEMENT we added last.
        assertSame("getLastEvent should return the most recently added StaxEvent",
                staxEnd, recorder.getLastEvent());
    }
}
