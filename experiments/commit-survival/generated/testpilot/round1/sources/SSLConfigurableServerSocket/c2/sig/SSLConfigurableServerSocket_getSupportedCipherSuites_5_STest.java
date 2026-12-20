package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import javax.net.ssl.SSLServerSocket;
import java.io.IOException;

public class SSLConfigurableServerSocket_getSupportedCipherSuites_5_STest {

    @Test
    public void testGetSupportedCipherSuites() throws Exception {
        // Create a server socket on an arbitrary free port (0)
        SSLConfigurableServerSocket configurableSocket = new SSLConfigurableServerSocket(0);

        // Obtain the underlying SSLServerSocket via reflection
        Field delegateField = SSLConfigurableServerSocket.class.getDeclaredField("sslServerSocket");
        delegateField.setAccessible(true);
        SSLServerSocket underlyingSocket = (SSLServerSocket) delegateField.get(configurableSocket);

        // Retrieve cipher suites from both objects
        String[] fromConfigurable = configurableSocket.getSupportedCipherSuites();
        String[] fromUnderlying = underlyingSocket.getSupportedCipherSuites();

        // Verify that the method delegates correctly and returns the same array
        assertArrayEquals("Supported cipher suites should be delegated to the underlying SSLServerSocket",
                fromUnderlying, fromConfigurable);
    }
}
