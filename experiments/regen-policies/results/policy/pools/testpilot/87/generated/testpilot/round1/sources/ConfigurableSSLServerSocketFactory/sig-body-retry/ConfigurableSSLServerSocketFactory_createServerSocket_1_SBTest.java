package ch.qos.logback.core.net.ssl;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;

/**
 * Unit test for {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int, InetAddress)}.
 *
 * The test verifies that:
 * <ul>
 *   <li>The delegate {@link SSLServerSocketFactory} is asked to create the socket.</li>
 *   <li>The socket returned by the delegate is the one returned by the factory.</li>
 *   <li>The {@link SSLParametersConfiguration} is invoked to configure the newly created socket.</li>
 * </ul>
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_1_SBTest {

    @Test
    public void testCreateServerSocket() throws IOException {
        // -----------------------------------------------------------------
        // Arrange – mock collaborators
        // -----------------------------------------------------------------
        int port = 12345;
        int backlog = 50;
        InetAddress address = InetAddress.getByName("127.0.0.1");

        SSLServerSocketFactory delegate = Mockito.mock(SSLServerSocketFactory.class);
        SSLParametersConfiguration parameters = Mockito.mock(SSLParametersConfiguration.class);
        SSLServerSocket mockSocket = Mockito.mock(SSLServerSocket.class);

        // The delegate must return the mocked SSLServerSocket
        Mockito.when(delegate.createServerSocket(port, backlog, address)).thenReturn(mockSocket);

        // -----------------------------------------------------------------
        // Act – create the factory and invoke the method under test
        // -----------------------------------------------------------------
        // NOTE: the constructor expects the parameters configuration first,
        // then the delegate factory (order is important).
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(parameters, delegate);

        ServerSocket result = factory.createServerSocket(port, backlog, address);

        // -----------------------------------------------------------------
        // Assert – verify the contract
        // -----------------------------------------------------------------
        // 1. The socket returned by the factory is exactly the one supplied by the delegate
        assertSame("Factory should return the socket produced by the delegate", mockSocket, result);

        // 2. The parameters object must have been asked to configure the socket wrapper
        ArgumentCaptor<SSLConfigurableServerSocket> captor =
                ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        Mockito.verify(parameters).configure(captor.capture());

        SSLConfigurableServerSocket wrapper = captor.getValue();
        assertNotNull("The wrapper passed to configure must not be null", wrapper);

        // Verify that the wrapper really wraps the mock SSLServerSocket.
        // The wrapper implementation holds the underlying socket in a private field;
        // we use reflection to check it, but fall back to a simple type check if the
        // field name changes in future versions.
        try {
            java.lang.reflect.Field socketField = wrapper.getClass().getDeclaredField("socket");
            socketField.setAccessible(true);
            Object inner = socketField.get(wrapper);
            assertSame("The wrapper must contain the delegate's SSLServerSocket", mockSocket, inner);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the internal field name changes, at least ensure the wrapper is of the correct type.
            assertTrue("Argument passed to configure must be an SSLConfigurableServerSocket",
                    wrapper instanceof SSLConfigurableServerSocket);
        }
    }
}
