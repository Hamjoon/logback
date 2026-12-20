package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventRecorder_addInfo_19_STest {

    @Test
    public void testAddInfo() {
        // Arrange – create a recorder with a minimal Context implementation
        Context context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        String firstMsg = "first info message";
        RuntimeException firstEx = new RuntimeException("first cause");

        // Act – first call with a non‑null throwable
        recorder.addInfo(firstMsg, firstEx);

        // Assert – verify the first recorded event
        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals("Exactly one event should have been recorded", 1, events.size());

        SaxEvent firstEvent = events.get(0);
        assertEquals("Event type must be INFO", "INFO", firstEvent.type);
        assertEquals("Message must be stored unchanged", firstMsg, firstEvent.message);
        assertSame("Throwable must be the same instance passed in", firstEx, firstEvent.throwable);
        assertNull("ElementPath should be null for a direct addInfo call", firstEvent.elementPath);

        // Act – second call with a null throwable
        String secondMsg = "second info message";
        recorder.addInfo(secondMsg, null);

        // Assert – verify both recorded events
        assertEquals("Two events should now be recorded", 2, events.size());

        SaxEvent secondEvent = events.get(1);
        assertEquals("Event type must be INFO", "INFO", secondEvent.type);
        assertEquals("Message must be stored unchanged", secondMsg, secondEvent.message);
        assertNull("Throwable should be null when a null is supplied", secondEvent.throwable);
        assertNull("ElementPath should still be null", secondEvent.elementPath);
    }
}
