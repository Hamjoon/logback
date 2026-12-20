package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.net.Socket;

/**
 * Tests for {@link AbstractServerSocketAppender#setClientQueueSize(int)}.
 */
public class AbstractServerSocketAppender_setClientQueueSize_15_SDTest {

    /**
     * A minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that allows us to instantiate the abstract class and inspect its state.
     */
    private static class DummyServerSocketAppender extends AbstractServerSocketAppender<Object> {
        @Override
        protected AppenderBase<Object> createClientAppender(Socket socket) {
            // Return a no‑op appender – the actual client handling is irrelevant for this test.
            return new AppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no‑op
                }
            };
        }

        @Override
        protected void start() {
            // No‑op – we don't need real networking for this test.
        }

        @Override
        protected void stop() {
            // No‑op
        }

        @Override
        protected PreSerializationTransformer<Object> getPreSerializationTransformer() {
            // Return a trivial transformer.
            return new PreSerializationTransformer<Object>() {
                @Override
                public byte[] transform(Object event) {
                    return new byte[0];
                }
            };
        }
    }

    @Test
    public void testSetClientQueueSize() throws Exception {
        DummyServerSocketAppender appender = new DummyServerSocketAppender();

        // Verify the default value (as defined in AbstractServerSocketAppender)
        Field field = AbstractServerSocketAppender.class.getDeclaredField("clientQueueSize");
        field.setAccessible(true);
        int defaultSize = (int) field.get(appender);
        assertTrue("Default clientQueueSize should be > 0", defaultSize > 0);

        // Change the queue size
        int newSize = 1234;
        appender.setClientQueueSize(newSize);

        // Verify that the internal field reflects the new value
        int actualSize = (int) field.get(appender);
        assertEquals("clientQueueSize should be updated by setClientQueueSize", newSize, actualSize);
    }
}
