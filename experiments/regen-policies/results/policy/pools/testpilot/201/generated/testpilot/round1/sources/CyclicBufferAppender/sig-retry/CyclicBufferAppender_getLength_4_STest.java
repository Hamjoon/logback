package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_getLength_4_STest {

    @Test
    public void testGetLength() {
        // Create an appender with a small buffer so we can test wrap‑around behaviour
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();
        // The correct method to set the buffer capacity is setMaxSize, not setBufferSize
        appender.setMaxSize(3);   // buffer can hold at most 3 events
        appender.start();

        // Initially the buffer is empty
        assertEquals("Length should be 0 before any events are appended", 0, appender.getLength());

        // Append two events and verify the length grows accordingly
        appender.doAppend(new Object());
        appender.doAppend(new Object());
        assertEquals("Length should be 2 after two appends", 2, appender.getLength());

        // Append a third event – buffer reaches its configured size
        appender.doAppend(new Object());
        assertEquals("Length should be 3 after filling the buffer", 3, appender.getLength());

        // Append a fourth event – the buffer overwrites the oldest entry, length stays at max size
        appender.doAppend(new Object());
        assertEquals("Length should remain 3 after overwriting oldest entry", 3, appender.getLength());

        // Clean up
        appender.stop();
    }
}
