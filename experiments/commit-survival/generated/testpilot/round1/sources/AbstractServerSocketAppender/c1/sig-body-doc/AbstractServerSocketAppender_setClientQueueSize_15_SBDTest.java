package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import java.lang.reflect.Field;
import java.net.InetAddress;
import javax.net.ServerSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_setClientQueueSize_15_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for testing the {@code setClientQueueSize} method.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            // Not needed for this test
            return null;
        }

        @Override
        protected String getRemoteHost() {
            return "localhost";
        }

        @Override
        protected int getRemotePort() {
            return 0;
        }

        @Override
        protected InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op: this appender does not actually send events in the test
        }
    }

    @Test
    public void testSetClientQueueSize() throws Exception {
        TestAppender appender = new TestAppender();

        // Verify the default value (it is 0 in the current Logback implementation)
        Field field = AbstractServerSocketAppender.class.getDeclaredField("clientQueueSize");
        field.setAccessible(true);
        assertEquals(0, field.getInt(appender));

        // Set a new queue size and verify that the private field is updated
        int newSize = 42;
        appender.setClientQueueSize(newSize);
        assertEquals(newSize, field.getInt(appender));
    }
}
