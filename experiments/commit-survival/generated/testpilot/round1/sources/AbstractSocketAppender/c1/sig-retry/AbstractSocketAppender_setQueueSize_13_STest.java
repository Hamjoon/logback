package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.PatternLayoutEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.SocketAddress;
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

            // ----------------------------------------------------------------
            // AbstractSocketAppender requires a number of public abstract methods.
            // They are implemented here with the most permissive (dummy) behaviour.
            // ----------------------------------------------------------------
            @Override public String getRemoteHost() { return "localhost"; }

            @Override public int getPort() { return 0; }

            @Override public InetAddress getRemoteAddress() { return null; }

            @Override public int getRemotePort() { return 0; }

            @Override public SocketAddress getRemoteSocketAddress() { return null; }

            @Override public String getRemoteSocketAddressString() { return ""; }

            @Override public String getRemoteHostString() { return ""; }

            @Override public String getRemotePortString() { return ""; }

            @Override public String getRemoteAddressString() { return ""; }

            // The encoder‑related abstract method (named getPST in the current
            // Logback version) – we simply return null because the test never
            // touches the encoder.
            @Override public PatternLayoutEncoder getPST() { return null; }

            // ----------------------------------------------------------------
            // Prevent any real networking – we only need the queue logic.
            // ----------------------------------------------------------------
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
        @SuppressWarnings("unchecked")
        BlockingQueue<Object> queue = (BlockingQueue<Object>) eventQueueField.get(appender);
        assertNotNull("eventQueue should be instantiated after start()", queue);
        assertTrue("eventQueue should be a LinkedBlockingQueue", queue instanceof LinkedBlockingQueue);

        // For a newly created empty LinkedBlockingQueue, remainingCapacity equals its capacity.
        int remaining = ((LinkedBlockingQueue<Object>) queue).remainingCapacity();
        assertEquals("Queue capacity should match the size set via setQueueSize()", expectedSize, remaining);
    }
}
