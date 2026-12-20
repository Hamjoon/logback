package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_get_5_STest {

    @Test
    public void testGet() {
        // create an appender with a small cyclic buffer
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(3);
        appender.start();

        // fill the buffer
        appender.doAppend("first");
        appender.doAppend("second");
        appender.doAppend("third");

        // verify normal retrieval
        assertEquals("first", appender.get(0));
        assertEquals("second", appender.get(1));
        assertEquals("third", appender.get(2));

        // add one more element – the oldest entry should be overwritten
        appender.doAppend("fourth");
        assertEquals("second", appender.get(0));
        assertEquals("third", appender.get(1));
        assertEquals("fourth", appender.get(2));

        // out‑of‑bounds indices must throw IndexOutOfBoundsException
        try {
            appender.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException ignored) {
        }

        try {
            appender.get(3);
            fail("Expected IndexOutOfBoundsException for index equal to size");
        } catch (IndexOutOfBoundsException ignored) {
        }
    }
}
