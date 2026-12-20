package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_getLength_4_SBTest {

    @Test
    public void testGetLength() {
        // Create the appender (raw type is fine for the test)
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();

        // 1. When the appender has not been started, getLength() must return 0
        assertEquals("Length before start should be 0", 0, appender.getLength());

        // Configure a small buffer size so we can test the cyclic behaviour easily
        appender.setMaxSize(3);
        appender.start();

        // After start but before any events, length is still 0
        assertEquals("Length after start but before any events should be 0", 0, appender.getLength());

        // 2. Append a single event and verify length increments
        Object event1 = new Object();
        appender.doAppend(event1);
        assertEquals("Length after one event should be 1", 1, appender.getLength());

        // 3. Append two more events – buffer reaches its maxSize
        Object event2 = new Object();
        Object event3 = new Object();
        appender.doAppend(event2);
        appender.doAppend(event3);
        assertEquals("Length after reaching maxSize should be 3", 3, appender.getLength());

        // 4. Append a fourth event – the buffer is cyclic, length stays at maxSize
        Object event4 = new Object();
        appender.doAppend(event4);
        assertEquals("Length after exceeding maxSize should stay at 3", 3, appender.getLength());
    }
}
