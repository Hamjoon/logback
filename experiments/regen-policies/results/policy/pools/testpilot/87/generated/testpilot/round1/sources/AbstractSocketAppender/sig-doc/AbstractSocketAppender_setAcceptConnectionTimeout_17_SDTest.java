package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.SocketAddress;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setAcceptConnectionTimeout_17_SDTest {

    /**
     * Concrete minimal implementation of AbstractSocketAppender required for testing.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {
        @Override public String getRemoteHost() { return "localhost"; }
        @Override public int getPort() { return 0; }
        @Override public InetAddress getRemoteAddress() { return null; }
        @Override public int getRemotePort() { return 0; }
        @Override public SocketAddress getRemoteSocketAddress() { return null; }
        @Override protected void append(Object eventObject) { /* no‑op */ }
    }

    @Test
    public void testSetAcceptConnectionTimeout() throws Exception {
        TestSocketAppender appender = new TestSocketAppender();

        // Verify the default value (should be 0 as per Logback source)
        Field timeoutField = AbstractSocketAppender.class.getDeclaredField("acceptConnectionTimeout");
        timeoutField.setAccessible(true);
        int defaultTimeout = (int) timeoutField.get(appender);
        assertEquals("Default acceptConnectionTimeout should be 0", 0, defaultTimeout);

        // Set a new timeout and verify the field is updated
        int newTimeout = 2500;
        appender.setAcceptConnectionTimeout(newTimeout);
        int updatedTimeout = (int) timeoutField.get(appender);
        assertEquals("acceptConnectionTimeout should be updated by setter", newTimeout, updatedTimeout);
    }
}
