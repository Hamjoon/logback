package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.ServerSocket;
import java.net.Socket;
import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractServerSocketAppender#getAddress()}.
 */
public class AbstractServerSocketAppender_getAddress_12_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for instantiation.
     */
    private static class TestServerSocketAppender extends AbstractServerSocketAppender<Object> {
        @Override
        protected String getRemoteHost(Socket socket) {
            // Simple implementation – not used in this test.
            return socket.getInetAddress().getHostAddress();
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test.
        }
    }

    @Test
    public void testGetAddress() throws Exception {
        // Create a real ServerSocket bound to an ephemeral port.
        ServerSocket serverSocket = new ServerSocket(0);
        try {
            // Instantiate the concrete test appender.
            TestServerSocketAppender appender = new TestServerSocketAppender();

            // Inject the ServerSocket into the abstract base class via reflection.
            Field ssField = AbstractServerSocketAppender.class.getDeclaredField("serverSocket");
            ssField.setAccessible(true);
            ssField.set(appender, serverSocket);

            // Invoke the method under test.
            String address = appender.getAddress();

            // Verify that the address string is non‑null and contains the expected port.
            assertNotNull("Address should not be null", address);
            assertThat("Address should contain the bound port number",
                    address, Matchers.containsString(String.valueOf(serverSocket.getLocalPort())));

            // Optionally verify that the address contains an IP representation.
            // The exact format may vary (e.g., "/127.0.0.1:12345" or "0.0.0.0:12345").
            assertThat("Address should contain a colon separating host and port",
                    address, Matchers.containsString(":"));
        } finally {
            // Clean up the ServerSocket.
            serverSocket.close();
        }
    }
}
