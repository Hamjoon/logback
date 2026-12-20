package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.InetAddress;
import java.util.concurrent.BlockingQueue;

import static org.junit.Assert.*;

public class AbstractSocketAppender_append_3_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} so that we can
     * instantiate it and exercise the protected {@code append(E)} method.
     */
    private static class TestAppender extends AbstractSocketAppender<String> {

        public TestAppender() {
            // No special initialisation – we rely on the default queue size.
        }

        // --------------------------------------------------------------------
        // The abstract methods defined in AbstractSocketAppender must be
        // implemented with at least the same visibility (public) as in the
        // original class.
        // --------------------------------------------------------------------
        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0; // not used in this test
        }

        @Override
        public InetAddress getRemoteAddress() {
            return null; // not used in this test
        }

        @Override
        protected void startInternal() {
            // No‑op: we do not open a socket in the test.
        }

        @Override
        protected void stopInternal() {
            // No‑op.
        }

        /**
         * In the current Logback version the abstract method is called {@code getPST()}.
         * It returns the {@link PreSerializationTransformer} used to turn an event into a
         * byte array before it is sent over the network.  For this test the transformer
         * is irrelevant, so we simply return {@code null}.
         */
        @Override
        public PreSerializationTransformer<String> getPST() {
            return null;
        }
    }

    @Test
    public void testAppend() throws Exception {
        TestAppender appender = new TestAppender();

        // --------------------------------------------------------------------
        // 1. Verify that when the appender is NOT started, append() does nothing.
        // --------------------------------------------------------------------
        // The appender is freshly created, so the 'started' flag (in AppenderBase)
        // is false. Access the private queue via reflection.
        Field queueField = AbstractSocketAppender.class.getDeclaredField("eventQueue");
        queueField.setAccessible(true);
        @SuppressWarnings("unchecked")
        BlockingQueue<String> queue = (BlockingQueue<String>) queueField.get(appender);
        assertTrue("Queue should be empty before any append", queue.isEmpty());

        // Call append while the appender is not started.
        appender.append("event-while-stopped");
        assertTrue("Queue must stay empty when appender is not started", queue.isEmpty());

        // --------------------------------------------------------------------
        // 2. Start the appender (without opening a real socket) and verify that
        //    append() enqueues the event.
        // --------------------------------------------------------------------
        // Force the protected 'started' flag to true via reflection.
        Field startedField = AppenderBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.setBoolean(appender, true);

        // Now invoke append with a test event.
        String testEvent = "test-event";
        appender.append(testEvent);

        // The event should be present in the queue.
        assertFalse("Queue should contain an element after a successful append", queue.isEmpty());
        assertEquals("The queued element must be the one we appended", testEvent, queue.take());
    }
}
