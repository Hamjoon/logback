package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_startDocument_3_SBTest {

    @Test
    public void testStartDocument() {
        // Arrange: create a fresh recorder
        SaxEventRecorder recorder = new SaxEventRecorder();

        // Act: invoke the method under test
        recorder.startDocument();

        // Assert: a single START_DOCUMENT event should have been recorded
        List<SaxEvent> events = recorder.getEventList();
        assertNotNull("Event list must not be null after startDocument()", events);
        assertEquals("Exactly one event should be recorded", 1, events.size());

        SaxEvent recordedEvent = events.get(0);
        assertEquals("The recorded event must be of type START_DOCUMENT",
                SaxEvent.Type.START_DOCUMENT, recordedEvent.getType());

        // Assert: the element path must be cleared (no elements have been seen yet)
        ElementPath elementPath = recorder.getElementPath();
        assertNotNull("ElementPath must be non‑null", elementPath);
        assertEquals("ElementPath should be empty after startDocument()", 0, elementPath.size());
    }
}
