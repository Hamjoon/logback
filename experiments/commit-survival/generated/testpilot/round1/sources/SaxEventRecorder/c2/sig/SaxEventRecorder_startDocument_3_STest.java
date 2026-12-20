package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

import static org.junit.Assert.*;

public class SaxEventRecorder_startDocument_3_STest {

    @Test
    public void testStartDocument() throws SAXException {
        // Arrange – create a recorder and a mock Context
        SaxEventRecorder recorder = new SaxEventRecorder();
        Context mockContext = Mockito.mock(Context.class);
        recorder.setContext(mockContext);

        // Act – start a new document
        recorder.startDocument();

        // Assert – the internal event list must be initialised and empty (apart from the start‑document event)
        assertNotNull("Event list should be created after startDocument()", recorder.getEventList());
        // The first event recorded by SaxEventRecorder is the START_DOCUMENT event.
        assertFalse("Event list should contain at least the START_DOCUMENT event", recorder.getEventList().isEmpty());
        assertEquals("Only the START_DOCUMENT event should be present initially",
                1, recorder.getEventList().size());

        // The element path must be empty after startDocument()
        ElementPath path = recorder.getElementPath();
        assertNotNull("ElementPath should be initialised", path);
        assertEquals("ElementPath depth must be zero after startDocument()", 0, path.size());

        // -----------------------------------------------------------------
        // Additional sanity check – after a startElement the recorder must
        // record a second event and the element path must grow.
        // -----------------------------------------------------------------
        Attributes mockAttrs = Mockito.mock(Attributes.class);
        recorder.startElement("", "", "root", mockAttrs);

        assertEquals("ElementPath depth must be one after a startElement", 1, path.size());
        assertEquals("Two events (START_DOCUMENT + START_ELEMENT) must be recorded",
                2, recorder.getEventList().size());

        // Verify that the second event corresponds to the start element we just added.
        // SaxEvent's toString() contains the event type, so we can check for the element name.
        String secondEventString = recorder.getEventList().get(1).toString();
        assertTrue("Second event should represent the start of element 'root'",
                secondEventString.contains("root"));
    }
}
