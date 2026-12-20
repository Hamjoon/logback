package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import org.junit.Test;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventRecorder#setDocumentLocator(org.xml.sax.Locator)}.
 */
public class SaxEventRecorder_setDocumentLocator_6_STest {

    @Test
    public void testSetDocumentLocator() throws Exception {
        // Arrange – create a mock Locator that returns known location data
        Locator mockLocator = Mockito.mock(Locator.class);
        Mockito.when(mockLocator.getLineNumber()).thenReturn(42);
        Mockito.when(mockLocator.getColumnNumber()).thenReturn(7);
        Mockito.when(mockLocator.getSystemId()).thenReturn("file.xml");

        // Create the recorder and inject the mock locator
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setDocumentLocator(mockLocator);

        // Act – fire a startElement event; the recorder should capture the location from the locator
        AttributesImpl attrs = new AttributesImpl(); // empty attribute list
        recorder.startElement("", "", "testElement", attrs);

        // Retrieve the recorded events
        List<SaxEvent> events = recorder.getSaxEventList();

        // Find the startElement event we just generated
        SaxEvent startElementEvent = null;
        for (SaxEvent ev : events) {
            if (ev.getType() == SaxEvent.START_ELEMENT && "testElement".equals(ev.getName())) {
                startElementEvent = ev;
                break;
            }
        }

        // Assert – the event must have been recorded and must carry the locator information
        assertNotNull("StartElement event should be recorded", startElementEvent);
        assertThat(startElementEvent.getLineNumber(), is(42));
        assertThat(startElementEvent.getColumnNumber(), is(7));
        assertThat(startElementEvent.getSystemId(), is("file.xml"));
    }
}
