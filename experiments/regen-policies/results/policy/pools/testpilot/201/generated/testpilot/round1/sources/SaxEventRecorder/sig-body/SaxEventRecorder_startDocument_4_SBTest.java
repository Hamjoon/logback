package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventRecorder_startDocument_4_SBTest {

    @Test
    public void testStartDocument() throws Exception {
        // Arrange: create a recorder and give it a context (required by ContextAwareImpl)
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(new ContextBase());

        // Act: invoke the method under test
        recorder.startDocument();

        // Assert: a single event should have been recorded and it must be a START_DOCUMENT event
        assertEquals("Exactly one event must be recorded after startDocument()", 1, recorder.getEventList().size());

        SaxEventRecorder.SaxEvent recordedEvent = recorder.getEventList().get(0);
        assertEquals("The recorded event must be of type START_DOCUMENT",
                SaxEventRecorder.START_DOCUMENT, recordedEvent.getType());

        // Additionally, the element path should be empty after startDocument()
        assertEquals("ElementPath should be reset to empty after startDocument()",
                0, recorder.getElementPath().size());
    }
}
