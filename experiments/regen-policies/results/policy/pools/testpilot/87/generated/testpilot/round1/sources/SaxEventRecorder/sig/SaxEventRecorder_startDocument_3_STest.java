package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class SaxEventRecorder_startDocument_3_STest {

    @Test
    public void testStartDocument() {
        // Arrange: create a recorder and give it a non‑null context (required for internal logging)
        SaxEventRecorder recorder = new SaxEventRecorder();
        Context ctx = new ContextBase();
        recorder.setContext(ctx);

        // Act: invoke the method under test
        recorder.startDocument();

        // Assert: a single event should have been recorded and it must be a StartEvent
        List<SaxEventRecorder.Event> events = recorder.getEventList();
        assertEquals("Exactly one event should be recorded after startDocument()", 1, events.size());

        SaxEventRecorder.Event first = events.get(0);
        assertTrue("The recorded event should be a StartEvent", first instanceof SaxEventRecorder.StartEvent);

        // The StartEvent should contain an empty ElementPath (document root)
        SaxEventRecorder.StartEvent startEvent = (SaxEventRecorder.StartEvent) first;
        ElementPath path = startEvent.getElementPath();
        assertNotNull("ElementPath inside StartEvent must not be null", path);
        assertEquals("ElementPath should be empty at the start of a document", 0, path.size());
    }
}
