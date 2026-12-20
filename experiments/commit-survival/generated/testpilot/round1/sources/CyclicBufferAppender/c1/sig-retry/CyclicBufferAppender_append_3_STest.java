package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_append_3_STest {

    // A concrete subclass that exposes the protected append method and the
    // protected CyclicBuffer for testing purposes.
    private static class TestAppender extends CyclicBufferAppender<String> {
        void publicAppend(String event) {
            super.append(event);
        }

        // expose the protected getCyclicBuffer() method
        CyclicBuffer<String> getBuffer() {
            return super.getCyclicBuffer();
        }
    }

    @Test
    public void testAppend() {
        // Create the test appender with a small max size to exercise overflow behaviour
        TestAppender appender = new TestAppender();
        appender.setMaxSize(2);   // buffer can hold at most 2 events
        appender.start();        // initialise internal structures

        // Append two events – they should both be present
        appender.publicAppend("first");
        appender.publicAppend("second");

        CyclicBuffer<String> buffer = appender.getBuffer();
        assertEquals("Buffer should contain 2 elements after two appends", 2, buffer.length());
        assertEquals("first", buffer.get(0));
        assertEquals("second", buffer.get(1));

        // Append a third event – the oldest ("first") should be discarded
        appender.publicAppend("third");

        assertEquals("Buffer should still contain 2 elements after overflow", 2, buffer.length());
        assertEquals("second", buffer.get(0));
        assertEquals("third", buffer.get(1));

        appender.stop(); // clean up
    }
}
