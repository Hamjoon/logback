package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

/**
 * Tests for {@link SSLConfigurableServerSocket#getDefaultProtocols()}.
 */
public class SSLConfigurableServerSocket_getDefaultProtocols_1_STest {

    @Test
    public void testGetDefaultProtocols() throws Exception {
        // Initialise a TLS SSLContext and obtain its ServerSocketFactory.
        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(null, null, null);
        SSLServerSocketFactory factory = sslContext.getServerSocketFactory();

        // Create a real SSLServerSocket on an automatically assigned port.
        SSLServerSocket sslServerSocket = (SSLServerSocket) factory.createServerSocket(0);

        // Wrap it with the Logback configurable socket.
        SSLConfigurableServerSocket serverSocket = new SSLConfigurableServerSocket(sslServerSocket);
        try {
            // Retrieve the default protocols captured at construction time.
            String[] defaultProtocols = serverSocket.getDefaultProtocols();
            assertNotNull("Default protocols must not be null", defaultProtocols);

            // The default protocols should match the initially enabled protocols of the underlying socket.
            String[] enabledProtocols = sslServerSocket.getEnabledProtocols();
            assertArrayEquals(
                    "Default protocols should equal the initially enabled protocols",
                    enabledProtocols,
                    defaultProtocols
            );

            // At least one protocol should be present (e.g., TLSv1.2, TLSv1.3, etc.).
            assertThat(
                    "There should be at least one default protocol",
                    defaultProtocols.length,
                    Matchers.greaterThan(0)
            );
        } finally {
            // Ensure resources are released.
            serverSocket.close();
        }
    }
}
