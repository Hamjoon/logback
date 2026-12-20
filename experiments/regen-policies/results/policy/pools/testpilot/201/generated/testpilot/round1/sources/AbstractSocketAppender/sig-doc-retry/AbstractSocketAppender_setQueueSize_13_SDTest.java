package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.SocketAppender;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.SocketAddress;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setQueueSize_13_SDTest {

    @Test
    public void testSetQueueSize() throws Exception {
        // Use the concrete SocketAppender implementation instead of an anonymous subclass.
        // This avoids having to implement the many abstract methods of AbstractSocketAppender.
        SocketAppender<Object> appender = new SocketAppender<>();

        // Verify that a positive queue size is stored correctly
        appender.setQueueSize(10);
        Field queueSizeField = AbstractSocketAppender.class.getDeclaredField("queueSize");
        queueSizeField.setAccessible(true);
        int storedSize = (int) queueSizeField.get(appender);
        assertEquals("Queue size should be set to the value supplied", 10, storedSize);

        // Verify that setting the queue size to zero (synchronous mode) works as expected
        appender.setQueueSize(0);
        int storedZero = (int) queueSizeField.get(appender);
        assertEquals("Queue size should be updated to zero", 0, storedZero);
    }
}
