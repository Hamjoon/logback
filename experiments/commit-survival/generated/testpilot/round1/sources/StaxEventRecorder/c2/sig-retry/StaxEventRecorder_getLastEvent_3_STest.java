package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.Context;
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
        // Create a mock Context – StaxEventRecorder requires one in its constructor.
        Context mockContext = Mockito.mock(Context.class);
        StaxEventRecorder recorder = new StaxEventRecorder(mockContext);

        // Initially no events have been recorded.
        assertNull("Before any recording the last event must be null", recorder.getLastEvent());

        // Mock an empty Attributes instance for the start‑element event.
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getLength()).thenReturn(0);

        // Record a start‑element event.  The actual API method is `startElement`.
        recorder.startElement("myElement", attrs);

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
