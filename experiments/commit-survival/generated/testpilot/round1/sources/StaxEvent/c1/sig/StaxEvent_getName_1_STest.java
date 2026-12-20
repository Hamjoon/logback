package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.StaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import javax.xml.namespace.QName;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;

/**
 * Unit test for {@link StaxEvent#getName()}.
 */
public class StaxEvent_getName_1_STest {

    @Test
    public void testGetName() {
        // Arrange: create a mock StartElement that returns a known local name.
        StartElement mockStartElement = Mockito.mock(StartElement.class);
        // XMLEvent constants are defined in the XMLEvent interface.
        Mockito.when(mockStartElement.getEventType()).thenReturn(XMLEvent.START_ELEMENT);
        // The QName that the element should report.
        QName qName = new QName("http://example.com", "testElement", "ex");
        Mockito.when(mockStartElement.getName()).thenReturn(qName);

        // Act: construct the StaxEvent with the mocked StartElement.
        StaxEvent staxEvent = new StaxEvent(mockStartElement);

        // Assert: getName() should return the local part of the QName.
        String name = staxEvent.getName();
        assertThat(name, is("testElement"));
        // Additional sanity check – the name should not be null.
        assertNotNull(name);
    }
}
