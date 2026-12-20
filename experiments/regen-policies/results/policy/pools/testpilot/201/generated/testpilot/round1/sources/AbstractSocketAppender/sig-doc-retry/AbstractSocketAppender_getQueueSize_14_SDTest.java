package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getQueueSize_14_SDTest {

    /**
     * A minimal concrete implementation of {@link AbstractSocketAppender}
     * required for testing the {@code getQueueSize()} method.
     */
    private static class DummyAppender extends AbstractSocketAppender<Object> {

        /** Required abstract method – returns a dummy host. */
        @Override
        public String getRemoteHost() {
            // Dummy host – not used in this test
            return "localhost";
        }

        /** Required abstract method – returns a dummy port. */
        @Override
        public int getPort() {
            // Dummy port – not used in this test
            return 0;
        }

        /** Required abstract method – no‑op implementation. */
        @Override
        public void append(Object eventObject) {
            // No‑op: we are not testing actual logging behaviour
        }

        /**
         * Required abstract method introduced in newer Logback versions.
         * The concrete type is {@link AbstractSocketAppender.Protocol};
         * we simply return the default TCP protocol.
         */
        @Override
        public AbstractSocketAppender.Protocol getPST() {
            return AbstractSocketAppender.Protocol.TCP;
        }
    }

    @Test
    public void testGetQueueSize() {
        DummyAppender appender = new DummyAppender();

        // The default queue size is implementation‑defined; we only verify that
        // it is a positive integer before we change it.
        int defaultSize = appender.getQueueSize();
        assertTrue("Default queue size should be positive", defaultSize > 0);

        // Set a custom queue size and verify that the getter returns the same value.
        int customSize = 123;
        appender.setQueueSize(customSize);
        assertEquals("getQueueSize() should return the value set via setQueueSize()", 
                     customSize, appender.getQueueSize());

        // Changing the size again must be reflected immediately.
        int anotherSize = 7;
        appender.setQueueSize(anotherSize);
        assertEquals("Subsequent calls to setQueueSize must be reflected by getQueueSize()", 
                     anotherSize, appender.getQueueSize());
    }
}
