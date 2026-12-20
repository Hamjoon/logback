package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.EndEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import javax.xml.stream.events.XMLEvent;
import static org.mockito.Mockito.*;

public class EndEvent_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange: create a mock XMLEvent that represents an END_ELEMENT
        XMLEvent mockXMLEvent = mock(XMLEvent.class);
        when(mockXMLEvent.getEventType()).thenReturn(javax.xml.stream.events.XMLEvent.END_ELEMENT);
        when(mockXMLEvent.toString()).thenReturn("MockEndElementEvent");

        // Act: instantiate EndEvent with the mock and invoke toString()
        EndEvent endEvent = new EndEvent(mockXMLEvent);
        String result = endEvent.toString();

        // Assert: the result should be non‑null and contain the mock's string representation
        assertNotNull("EndEvent.toString() should not return null", result);
        assertThat("EndEvent.toString() should include the underlying XMLEvent's string",
                result, Matchers.containsString("MockEndElementEvent"));
    }
}
