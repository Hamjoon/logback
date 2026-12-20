package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;

public class SSLConfigurableServerSocket_getSupportedCipherSuites_5_STest {

    @Test
    public void testGetSupportedCipherSuites() throws Exception {
        // Create a real SSLServerSocket on an arbitrary free port (0)
        SSLServerSocket underlyingSocket = (SSLServerSocket) SSLServerSocketFactory
                .getDefault()
                .createServerSocket(0);

        // Wrap it with SSLConfigurableServerSocket (the constructor expects an SSLServerSocket)
        SSLConfigurableServerSocket configurableSocket = new SSLConfigurableServerSocket(underlyingSocket);

        // Obtain the delegate field via reflection to be extra‑sure we are looking at the same instance
        Field delegateField = SSLConfigurableServerSocket.class.getDeclaredField("sslServerSocket");
        delegateField.setAccessible(true);
        SSLServerSocket reflectedSocket = (SSLServerSocket) delegateField.get(configurableSocket);

        // Retrieve cipher suites from both objects
        String[] fromConfigurable = configurableSocket.getSupportedCipherSuites();
        String[] fromUnderlying = reflectedSocket.getSupportedCipherSuites();

        // Verify that the method delegates correctly and returns the same array
        assertArrayEquals(
                "Supported cipher suites should be delegated to the underlying SSLServerSocket",
                fromUnderlying,
                fromConfigurable);
    }
}
