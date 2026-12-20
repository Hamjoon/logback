package ch.qos.logback.core.net.server;

import org.junit.Test;
import java.net.InetAddress;
import java.net.UnknownHostException;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getInetAddress_7_STest {

    /**
     * Concrete subclass that simply exposes the protected {@code getInetAddress()}
     * method for testing.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need the class to be concrete.
        }

        public InetAddress exposeGetInetAddress() throws UnknownHostException {
            return super.getInetAddress();
        }
    }

    @Test
    public void testGetInetAddress() throws Exception {
        TestAppender appender = new TestAppender();

        // 1. When a remote host is configured, the method should return the matching InetAddress.
        appender.setRemoteHost("127.0.0.1");
        InetAddress address = appender.exposeGetInetAddress();
        assertNotNull("InetAddress should not be null when remoteHost is set", address);
        assertEquals(InetAddress.getByName("127.0.0.1"), address);

        // 2. When the remote host is cleared (null), the method should return null.
        appender.setRemoteHost(null);
        InetAddress nullAddress = appender.exposeGetInetAddress();
        assertNull("InetAddress should be null when remoteHost is null", nullAddress);
    }
}
