package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.StaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.xml.namespace.QName;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;

/**
 * Unit test for {@link StaxEvent#getName()}.
 */
public class StaxEvent_getName_1_STest {

    @Test
    public void testGetName() {
        // Mock the underlying XMLEvent hierarchy to simulate a START_ELEMENT with a known name.
        XMLEvent mockEvent = Mockito.mock(XMLEvent.class);
        StartElement mockStartElement = Mockito.mock(StartElement.class);
        QName mockQName = new QName("testElement");

        // Configure the mocks.
        Mockito.when(mockEvent.getEventType()).thenReturn(XMLStreamConstants.START_ELEMENT);
        Mockito.when(mockEvent.asStartElement()).thenReturn(mockStartElement);
        Mockito.when(mockStartElement.getName()).thenReturn(mockQName);

        // Create the StaxEvent using the mocked XMLEvent.
        StaxEvent staxEvent = new StaxEvent(mockEvent);

        // Verify that getName() returns the local part of the QName we supplied.
        assertEquals("testElement", staxEvent.getName());
    }
}
