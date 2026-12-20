package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Tests for {@link AbstractSocketAppender#setQueueSize(int)}.
 */
public class AbstractSocketAppender_setQueueSize_13_STest {

    /**
     * Verifies that {@code setQueueSize} updates the internal {@code queueSize}
     * field and that the queue created during {@code start()} respects the new size.
     */
    @Test
    public void testSetQueueSize() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a minimal concrete subclass of AbstractSocketAppender
        // --------------------------------------------------------------------
        class DummyAppender extends AbstractSocketAppender<Object> {
            @Override protected String getRemoteHost() { return "localhost"; }
            @Override protected int getPort() { return 0; }
            @Override protected java.net.InetAddress getRemoteAddress() { return null; }
            @Override protected int getRemotePort() { return 0; }
            @Override protected java.net.SocketAddress getRemoteSocketAddress() { return null; }
            @Override protected String getRemoteSocketAddressString() { return ""; }
            @Override protected String getRemoteHostString() { return ""; }
            @Override protected String getRemotePortString() { return ""; }
            @Override protected String getRemoteAddressString() { return ""; }

            // Prevent any real networking – we only need the queue logic.
            @Override protected void startAppender() { /* no‑op */ }
            @Override protected void stopAppender() { /* no‑op */ }
        }

        DummyAppender appender = new DummyAppender();

        // --------------------------------------------------------------------
        // Act – set a custom queue size
        // --------------------------------------------------------------------
        int expectedSize = 42;
        appender.setQueueSize(expectedSize);

        // --------------------------------------------------------------------
        // Assert – the private field `queueSize` reflects the new value
        // --------------------------------------------------------------------
        Field queueSizeField = AbstractSocketAppender.class.getDeclaredField("queueSize");
        queueSizeField.setAccessible(true);
        int actualSize = (int) queueSizeField.get(appender);
        assertEquals("queueSize field should be updated by setQueueSize()", expectedSize, actualSize);

        // --------------------------------------------------------------------
        // Act – start the appender so that the internal queue is created
        // --------------------------------------------------------------------
        appender.start();

        // --------------------------------------------------------------------
        // Assert – the created queue has the expected capacity
        // --------------------------------------------------------------------
        Field eventQueueField = AbstractSocketAppender.class.getDeclaredField("eventQueue");
        eventQueueField.setAccessible(true);
        BlockingQueue<Object> queue = (BlockingQueue<Object>) eventQueueField.get(appender);
        assertNotNull("eventQueue should be instantiated after start()", queue);
        assertTrue("eventQueue should be a LinkedBlockingQueue", queue instanceof LinkedBlockingQueue);

        // For a newly created empty LinkedBlockingQueue, remainingCapacity equals its capacity.
        int remaining = ((LinkedBlockingQueue<Object>) queue).remainingCapacity();
        assertEquals("Queue capacity should match the size set via setQueueSize()", expectedSize, remaining);
    }
}
