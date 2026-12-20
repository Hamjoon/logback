package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.StaxEventRecorder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StaxEventRecorder_getEventList_2_STest {

    @Test
    public void testGetEventList() {
        // Create a new recorder – it should start with an empty event list.
        StaxEventRecorder recorder = new StaxEventRecorder();

        // Verify that the list is not null.
        assertNotNull("Event list should never be null", recorder.getEventList());

        // Verify that the list is initially empty.
        assertThat("New recorder must have an empty event list", recorder.getEventList(), empty());

        // Record a simple start‑element event to ensure the list changes.
        // The StaxEventRecorder API provides a startElement method that accepts an
        // element name and a (possibly null) attribute map.  Using null for attributes
        // keeps the test focused on list handling rather than attribute processing.
        try {
            recorder.startElement("testElement", null);
        } catch (Exception e) {
            fail("Unexpected exception while recording start element: " + e);
        }

        // After recording one event the list size must be 1 and contain a StaxEvent.
        assertThat("Event list should contain exactly one event after recording",
                recorder.getEventList(), hasSize(1));

        // The stored object must be an instance of StaxEvent.
        assertThat("Stored object must be a StaxEvent",
                recorder.getEventList().get(0), instanceOf(ch.qos.logback.core.joran.event.stax.StaxEvent.class));
    }
}
