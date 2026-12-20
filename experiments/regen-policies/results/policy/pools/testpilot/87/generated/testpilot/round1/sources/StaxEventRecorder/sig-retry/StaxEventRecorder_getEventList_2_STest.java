package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StaxEventRecorder_getEventList_2_STest {

    @Test
    public void testGetEventList() {
        // Create a Context required by the StaxEventRecorder constructor.
        Context context = new ContextBase();

        // Create a new recorder – it should start with an empty event list.
        StaxEventRecorder recorder = new StaxEventRecorder(context);

        // Verify that the list is not null.
        assertNotNull("Event list should never be null", recorder.getEventList());

        // Verify that the list is initially empty.
        assertThat("New recorder must have an empty event list", recorder.getEventList(), empty());

        // Record a simple start‑element event to ensure the list changes.
        // The startElement method expects a map of attributes; we pass an empty map.
        Map<String, String> emptyAttributes = Collections.emptyMap();
        try {
            recorder.startElement("testElement", emptyAttributes);
        } catch (Exception e) {
            fail("Unexpected exception while recording start element: " + e);
        }

        // After recording one event the list size must be 1 and contain a StaxEvent.
        assertThat("Event list should contain exactly one event after recording",
                recorder.getEventList(), hasSize(1));

        // The stored object must be an instance of StaxEvent.
        assertThat("Stored object must be a StaxEvent",
                recorder.getEventList().get(0), instanceOf(StaxEvent.class));
    }
}
