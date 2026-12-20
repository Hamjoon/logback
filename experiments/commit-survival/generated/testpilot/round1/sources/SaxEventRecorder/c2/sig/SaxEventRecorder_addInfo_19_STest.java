package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.CoreConstants;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventRecorder_addInfo_19_STest {

    @Test
    public void testAddInfo() {
        // Arrange
        SaxEventRecorder recorder = new SaxEventRecorder();
        String firstMsg = "first info message";
        RuntimeException firstEx = new RuntimeException("first cause");

        // Act – first call with a non‑null throwable
        recorder.addInfo(firstMsg, firstEx);

        // Assert – verify the first recorded event
        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals("Exactly one event should have been recorded", 1, events.size());

        SaxEvent firstEvent = events.get(0);
        assertEquals("Event type must be INFO", CoreConstants.INFO, firstEvent.getType());
        assertEquals("Message must be stored unchanged", firstMsg, firstEvent.getMessage());
        assertSame("Throwable must be the same instance passed in", firstEx, firstEvent.getThrowable());
        assertNull("ElementPath should be null for a direct addInfo call", firstEvent.getElementPath());

        // Act – second call with a null throwable
        String secondMsg = "second info message";
        recorder.addInfo(secondMsg, null);

        // Assert – verify both recorded events
        assertEquals("Two events should now be recorded", 2, events.size());

        SaxEvent secondEvent = events.get(1);
        assertEquals("Event type must be INFO", CoreConstants.INFO, secondEvent.getType());
        assertEquals("Message must be stored unchanged", secondMsg, secondEvent.getMessage());
        assertNull("Throwable should be null when a null is supplied", secondEvent.getThrowable());
        assertNull("ElementPath should still be null", secondEvent.getElementPath());
    }
}
