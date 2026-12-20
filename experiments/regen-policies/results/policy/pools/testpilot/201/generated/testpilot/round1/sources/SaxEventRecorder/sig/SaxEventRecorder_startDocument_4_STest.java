package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_startDocument_4_STest {

    @Test
    public void testStartDocument() throws Exception {
        // Arrange: create a recorder instance
        SaxEventRecorder recorder = new SaxEventRecorder();

        // Act: invoke the method under test
        recorder.startDocument();

        // --------------------------------------------------------------------
        // Verify that a single START_DOCUMENT event has been recorded
        // --------------------------------------------------------------------
        Field eventListField = SaxEventRecorder.class.getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> eventList = (List<SaxEvent>) eventListField.get(recorder);

        assertNotNull("eventList should not be null after startDocument()", eventList);
        assertEquals("Exactly one event should be recorded", 1, eventList.size());

        SaxEvent recordedEvent = eventList.get(0);
        assertEquals("The recorded event must be START_DOCUMENT",
                SaxEvent.START_DOCUMENT, recordedEvent.getType());

        // --------------------------------------------------------------------
        // Verify that the internal element path has been reset
        // --------------------------------------------------------------------
        Field elementPathField = SaxEventRecorder.class.getDeclaredField("elementPath");
        elementPathField.setAccessible(true);
        ElementPath elementPath = (ElementPath) elementPathField.get(recorder);

        assertNotNull("elementPath should be non‑null after startDocument()", elementPath);
        // ElementPath reports its depth via size()
        assertEquals("ElementPath should be empty after startDocument()", 0, elementPath.size());
    }
}
