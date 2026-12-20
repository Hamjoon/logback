package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.event.SaxEventRecorder.StartEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder.EndEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder.TextEvent;
import java.util.List;
import org.xml.sax.helpers.AttributesImpl;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

public class SaxEventRecorder_getSaxEventList_25_SBTest {

    @Test
    public void testGetSaxEventList() throws Exception {
        // Create a recorder and verify the initial list is empty
        SaxEventRecorder recorder = new SaxEventRecorder();
        List<SaxEventRecorder.SaxEvent> initialList = recorder.getSaxEventList();
        assertTrue("The list should be empty initially", initialList.isEmpty());

        // Simulate a few SAX events
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "attr", "attr", "CDATA", "value");
        recorder.startElement("", "test", "test", attrs);
        recorder.characters("hello".toCharArray(), 0, 5);
        recorder.endElement("", "test", "test");

        // Retrieve the list again and verify it is the same instance
        List<SaxEventRecorder.SaxEvent> eventList = recorder.getSaxEventList();
        assertSame("The returned list should be the same instance", initialList, eventList);
        assertEquals("Exactly three events should have been recorded", 3, eventList.size());

        // Verify the types of the recorded events
        assertThat(eventList.get(0), instanceOf(StartEvent.class));
        assertThat(eventList.get(1), instanceOf(TextEvent.class));
        assertThat(eventList.get(2), instanceOf(EndEvent.class));

        // Verify the content of each event
        StartEvent start = (StartEvent) eventList.get(0);
        assertEquals("Element name of start event should be 'test'", "test", start.getName());

        TextEvent text = (TextEvent) eventList.get(1);
        assertEquals("Text content should match", "hello", text.getText());

        EndEvent end = (EndEvent) eventList.get(2);
        assertEquals("Element name of end event should be 'test'", "test", end.getName());
    }
}
