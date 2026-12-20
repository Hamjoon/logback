package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.List;

import static org.junit.Assert.*;

public class StaxEventRecorder_getEventList_2_STest {

    @Test
    public void testGetEventList() throws JoranException {
        // Arrange – create the recorder and the objects needed to fire events
        StaxEventRecorder recorder = new StaxEventRecorder();

        // ElementPath for a simple element named "root"
        ElementPath path = new ElementPath();
        path.push("root");

        // Mock Attributes – the recorder does not inspect them for this test
        Attributes attrs = Mockito.mock(Attributes.class);

        // Act – fire a start‑element, characters and end‑element event
        recorder.startElement(path, attrs);
        recorder.characters("hello world");
        recorder.endElement(path);

        // Retrieve the recorded events
        List<StaxEventRecorder.StaxEvent> events = recorder.getEventList();

        // Assert – we expect exactly three events in the correct order
        assertEquals("There should be three recorded events", 3, events.size());

        // 1st event – START_ELEMENT
        StaxEventRecorder.StaxEvent startEvent = events.get(0);
        assertEquals("First event must be START_ELEMENT",
                StaxEventRecorder.StaxEvent.Type.START_ELEMENT, startEvent.type);
        assertEquals("Element name of START_ELEMENT must be 'root'",
                "root", startEvent.elementPath.peekLast());

        // 2nd event – CHARACTERS
        StaxEventRecorder.StaxEvent charEvent = events.get(1);
        assertEquals("Second event must be CHARACTERS",
                StaxEventRecorder.StaxEvent.Type.CHARACTERS, charEvent.type);
        assertEquals("Character data must match the supplied text",
                "hello world", charEvent.text);

        // 3rd event – END_ELEMENT
        StaxEventRecorder.StaxEvent endEvent = events.get(2);
        assertEquals("Third event must be END_ELEMENT",
                StaxEventRecorder.StaxEvent.Type.END_ELEMENT, endEvent.type);
        assertEquals("Element name of END_ELEMENT must be 'root'",
                "root", endEvent.elementPath.peekLast());
    }
}
