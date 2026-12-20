package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.event.SaxEventRecorder.InfoEvent;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link SaxEventRecorder#addInfo(String)}.
 */
public class SaxEventRecorder_addInfo_18_STest {

    @Test
    public void testAddInfo() {
        // Arrange: create a fresh recorder
        SaxEventRecorder recorder = new SaxEventRecorder();

        // Pre‑condition: the event list must be empty
        List<SaxEvent> before = recorder.getEventList();
        assertThat(before, Matchers.hasSize(0));

        // Act: add an info message
        String msg = "test info message";
        recorder.addInfo(msg);

        // Assert: the recorder now contains exactly one event
        List<SaxEvent> after = recorder.getEventList();
        assertThat(after, Matchers.hasSize(1));

        // The event must be an InfoEvent with the same message
        SaxEvent event = after.get(0);
        assertTrue("Event should be an instance of InfoEvent", event instanceof InfoEvent);
        InfoEvent infoEvent = (InfoEvent) event;
        assertEquals("The stored message should match the supplied one", msg, infoEvent.getMessage());
    }
}
