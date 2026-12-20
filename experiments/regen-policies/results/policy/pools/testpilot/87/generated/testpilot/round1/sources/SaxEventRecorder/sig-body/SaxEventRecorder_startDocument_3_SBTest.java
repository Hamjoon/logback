package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.event.SaxEventRecorder.SaxEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_startDocument_3_SBTest {

    @Test
    public void testStartDocument() {
        // Arrange – create a fresh recorder
        SaxEventRecorder recorder = new SaxEventRecorder();

        // Act – invoke the method under test
        recorder.startDocument();

        // Assert – a single START_DOCUMENT event is recorded
        List<SaxEvent> events = recorder.getSaxEventList();
        assertNotNull("Event list must not be null", events);
        assertEquals("Exactly one event should be recorded after startDocument()", 1, events.size());

        SaxEvent recordedEvent = events.get(0);
        assertEquals("The recorded event must be of type START_DOCUMENT",
                SaxEvent.Type.START_DOCUMENT, recordedEvent.getType());

        // Assert – the element path must be reset (empty)
        ElementPath elementPath = recorder.getElementPath();
        assertNotNull("ElementPath must not be null", elementPath);
        assertEquals("ElementPath should be empty after startDocument()", 0, elementPath.size());
    }
}
