package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class SaxEventRecorder_getLastEvent_10_STest {

    @Test
    public void testGetLastEvent() {
        // Arrange: create a recorder with a mocked Context (the constructor expects Context)
        Context mockContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // Initially there is no event recorded
        assertNull("Last event should be null before any recording", recorder.getLastEvent());

        // Act: record a start‑element event
        AttributesImpl attrs = new AttributesImpl(); // empty attributes
        recorder.startElement("", "", "myElement", attrs);

        // Assert: the last event is the start‑element we just recorded
        SaxEvent last = recorder.getLastEvent();
        assertNotNull("Last event should not be null after recording", last);
        assertEquals("Event type should be START_ELEMENT",
                SaxEvent.START_ELEMENT, last.getType());
        assertEquals("Element name should match", "myElement", last.getName());

        // Act: record a characters event
        char[] chars = "sample text".toCharArray();
        recorder.characters(chars, 0, chars.length);

        // Assert: the last event is now the characters event
        SaxEvent lastAfterChars = recorder.getLastEvent();
        assertNotNull("Last event should not be null after characters", lastAfterChars);
        assertEquals("Event type should be CHARACTERS",
                SaxEvent.CHARACTERS, lastAfterChars.getType());
        assertEquals("Content should match the recorded characters",
                "sample text", new String(lastAfterChars.getContent()));
    }
}
