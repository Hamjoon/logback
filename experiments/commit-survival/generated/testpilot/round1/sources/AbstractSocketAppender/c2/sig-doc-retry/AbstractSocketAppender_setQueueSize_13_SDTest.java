package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractSocketAppender#setQueueSize(int)}.
 */
public class AbstractSocketAppender_setQueueSize_13_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for instantiating the abstract class.
     */
    private static class DummyAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public Protocol getPST() {
            // Use TCP as a default protocol for the dummy implementation
            return Protocol.TCP;
        }

        @Override
        public void start() {
            // No‑op for the purpose of this test
        }

        @Override
        public void stop() {
            // No‑op for the purpose of this test
        }
    }

    /**
     * Helper that reads the (possibly private) {@code queueSize} field from
     * {@link AbstractSocketAppender}.
     */
    private static int getQueueSizeField(AbstractSocketAppender<?> appender) throws Exception {
        Field f = AbstractSocketAppender.class.getDeclaredField("queueSize");
        f.setAccessible(true);
        return (int) f.get(appender);
    }

    @Test
    public void testSetQueueSize() throws Exception {
        DummyAppender appender = new DummyAppender();

        // default value should be 0 (synchronous mode)
        assertEquals(0, getQueueSizeField(appender));

        // set a positive queue size and verify the field is updated
        appender.setQueueSize(7);
        assertEquals(7, getQueueSizeField(appender));

        // setting to zero should be allowed (switches back to synchronous mode)
        appender.setQueueSize(0);
        assertEquals(0, getQueueSizeField(appender));

        // negative values must be rejected with IllegalArgumentException
        try {
            appender.setQueueSize(-3);
            fail("Expected IllegalArgumentException when setting a negative queueSize");
        } catch (IllegalArgumentException expected) {
            // expected path – test passes
        }
    }
}
