package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.List;

import static org.junit.Assert.*;

public class StaxEventRecorder_getEventList_2_SBTest {

    @Test
    public void testGetEventList() throws JoranException {
        // Arrange – create recorder and inject a mock Context
        Context mockContext = Mockito.mock(Context.class);
        // StaxEventRecorder does not have a no‑arg constructor; it requires a Context.
        StaxEventRecorder recorder = new StaxEventRecorder(mockContext);

        // The event list must be non‑null and initially empty
        List<StaxEvent> initialList = recorder.getEventList();
        assertNotNull("event list should not be null", initialList);
        assertTrue("event list should be empty before any recording", initialList.isEmpty());

        // Act – record a start‑element event
        ElementPath elementPath = new ElementPath();               // empty path is fine for the test
        Attributes attrs = Mockito.mock(Attributes.class);        // attributes are not inspected in this test

        // The actual signature of startElement in StaxEventRecorder is:
        //   startElement(ElementPath elementPath, String localName, String qName, Attributes attributes)
        // We pass the same string for localName and qName because the test only checks the name.
        recorder.startElement(elementPath, "testElement", "testElement", attrs);

        // Assert – the list now contains exactly one event with the expected name
        List<StaxEvent> afterList = recorder.getEventList();
        assertEquals("event list should contain one entry after startElement", 1, afterList.size());

        StaxEvent recordedEvent = afterList.get(0);
        assertEquals("recorded event should have the element name supplied to startElement",
                "testElement", recordedEvent.getName());

        // The list reference returned by getEventList() must be stable (same object each call)
        assertSame("subsequent calls to getEventList() must return the same list instance",
                afterList, recorder.getEventList());
    }
}
