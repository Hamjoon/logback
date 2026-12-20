package ch.qos.logback.core.net.ssl;

// Use this package and copy the imports your test needs.
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import java.lang.reflect.Field;

/**
 * Tests {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int)}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_2_SBDTest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – mock the delegate that actually creates the socket and the
        // parameters object that is supposed to configure the created socket.
        // -----------------------------------------------------------------
        final int port = 12345;
        final int backlog = 50;

        // The delegate is a Logback SSLServerSocketFactory (sub‑class of
        // java.net.ServerSocketFactory).
        SSLServerSocketFactory delegate = Mockito.mock(SSLServerSocketFactory.class);
        SSLServerSocket mockSslSocket = Mockito.mock(SSLServerSocket.class);
        Mockito.when(delegate.createServerSocket(port, backlog)).thenReturn(mockSslSocket);

        // The configuration holder used by the factory.
        SSLParametersConfiguration parameters = Mockito.mock(SSLParametersConfiguration.class);

        // -----------------------------------------------------------------
        // Act – create a real factory instance and inject the mocks via
        // reflection (the fields are private in the production code).
        // -----------------------------------------------------------------
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(parameters, delegate);

        // The factory keeps the delegate in a field named "delegate".
        Field delegateField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, delegate);

        // The factory keeps the parameters configuration in a field named "parameters".
        Field parametersField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, parameters);

        // Call the method under test.
        java.net.ServerSocket result = factory.createServerSocket(port, backlog);

        // -----------------------------------------------------------------
        // Assert – the returned socket must be the one produced by the delegate.
        // -----------------------------------------------------------------
        assertSame("Factory should return the socket created by the delegate",
                mockSslSocket, result);

        // -----------------------------------------------------------------
        // Verify – the parameters object must have been asked to configure the
        // socket.  The argument passed to {@code configure} is an instance of
        // a private inner wrapper that holds the underlying SSLServerSocket.
        // -----------------------------------------------------------------
        Mockito.verify(parameters).configure(Mockito.argThat(wrapper -> {
            // The wrapper class is a private inner class of the factory.
            // It holds a single field named "socket" that references the
            // underlying SSLServerSocket.
            try {
                Field socketField = wrapper.getClass().getDeclaredField("socket");
                socketField.setAccessible(true);
                Object inner = socketField.get(wrapper);
                return inner == mockSslSocket;
            } catch (Exception e) {
                // If we cannot introspect the wrapper, the verification fails.
                return false;
            }
        }));
    }
}
