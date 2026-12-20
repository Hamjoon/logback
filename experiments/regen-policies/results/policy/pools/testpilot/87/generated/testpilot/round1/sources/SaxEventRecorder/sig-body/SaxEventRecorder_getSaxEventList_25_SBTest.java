package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEvent.Type;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventRecorder#getSaxEventList()}.
 */
public class SaxEventRecorder_getSaxEventList_25_SBTest {

    @Test
    public void testGetSaxEventList() {
        // Arrange: create a recorder with a mocked ContextAware
        ContextAware mockContextAware = Mockito.mock(ContextAware.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContextAware);

        // Act: record a start‑element and an end‑element event
        AttributesImpl attrs = new AttributesImpl(); // empty attributes
        recorder.startElement("", "testElement", "testElement", attrs);
        recorder.endElement("", "testElement", "testElement");

        // Retrieve the list via the method under test
        java.util.List<SaxEvent> eventList = recorder.getSaxEventList();

        // Assert: the list contains exactly the two events we recorded
        assertThat(eventList, hasSize(2));
        assertEquals(Type.START_ELEMENT, eventList.get(0).getType());
        assertEquals("testElement", eventList.get(0).getName());
        assertEquals(Type.END_ELEMENT, eventList.get(1).getType());
        assertEquals("testElement", eventList.get(1).getName());

        // Assert: the returned list is the live internal list (modifying it affects the recorder)
        eventList.clear();
        assertTrue(recorder.getSaxEventList().isEmpty());
    }
}
