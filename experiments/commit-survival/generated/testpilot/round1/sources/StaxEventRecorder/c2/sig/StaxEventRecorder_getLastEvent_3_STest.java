package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.StaxEventRecorder;
import ch.qos.logback.core.joran.event.stax.StaxEvent;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests for {@link StaxEventRecorder#getLastEvent()}.
 */
public class StaxEventRecorder_getLastEvent_3_STest {

    @Test
    public void testGetLastEvent() {
        // Create a recorder – initially no events have been recorded.
        StaxEventRecorder recorder = new StaxEventRecorder();
        assertNull("Before any recording the last event must be null", recorder.getLastEvent());

        // Mock an empty Attributes instance for the start‑element event.
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getLength()).thenReturn(0);

        // Record a start‑element event.
        recorder.recordStartElement("myElement", attrs);

        // Retrieve the last event and verify it reflects the recorded element.
        StaxEvent last = recorder.getLastEvent();
        assertNotNull("After recording an event the last event must not be null", last);
        // The string representation of StaxEvent contains the element name; this is a
        // lightweight way to verify we got the correct event without depending on the
        // exact internal API of StaxEvent.
        assertThat("The last event should refer to the recorded element name",
                last.toString(), containsString("myElement"));
    }
}
