package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.InetAddress;

/**
 * Tests for {@link AbstractSocketAppender#setQueueSize(int)}.
 */
public class AbstractSocketAppender_setQueueSize_13_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for instantiating the abstract class.
     */
    private static class DummySocketAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the queueSize behaviour.
        }
    }

    @Test
    public void testSetQueueSize() {
        DummySocketAppender appender = new DummySocketAppender();

        // initial value should be the default (usually 0)
        int defaultSize = appender.getQueueSize();
        assertThat(defaultSize, org.hamcrest.Matchers.greaterThanOrEqualTo(0));

        // set a positive queue size and verify
        appender.setQueueSize(42);
        assertEquals(42, appender.getQueueSize());

        // change to another value (including zero) and verify again
        appender.setQueueSize(0);
        assertEquals(0, appender.getQueueSize());

        // set a large value to ensure the setter does not impose hidden limits
        appender.setQueueSize(10_000);
        assertEquals(10_000, appender.getQueueSize());
    }
}
