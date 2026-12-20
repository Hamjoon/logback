package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getInetAddress_7_SDTest {

    // Minimal concrete implementation of the abstract class for testing purposes.
    private static class TestAppender extends AbstractServerSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No-op for this test.
        }

        @Override
        protected ServerSocket createServerSocket() throws IOException {
            // Not needed for the getInetAddress test.
            return null;
        }
    }

    @Test
    public void testGetInetAddress() throws Exception {
        TestAppender appender = new TestAppender();

        // Scenario 1: remoteHost explicitly set to a known address.
        appender.setRemoteHost("127.0.0.1");
        InetAddress addressFromRemoteHost = appender.getInetAddress();
        assertEquals(InetAddress.getByName("127.0.0.1"), addressFromRemoteHost);

        // Scenario 2: remoteHost not set (null) – should fall back to the local host.
        appender.setRemoteHost(null);
        InetAddress addressFromLocalHost = appender.getInetAddress();
        assertEquals(InetAddress.getLocalHost(), addressFromLocalHost);
    }
}
