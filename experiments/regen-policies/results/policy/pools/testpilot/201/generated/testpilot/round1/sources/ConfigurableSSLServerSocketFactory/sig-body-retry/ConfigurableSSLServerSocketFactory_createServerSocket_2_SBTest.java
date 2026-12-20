package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import java.net.ServerSocket;

/**
 * Fixed test for {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int)}.
 * <p>
 * The original test failed because:
 * <ul>
 *   <li>It tried to mock a non‑existent {@code SSLParameters} class.</li>
 *   <li>The {@code ConfigurableSSLServerSocketFactory} constructor requires
 *       an {@code SSLParametersConfiguration} and an {@code SSLServerSocketFactory},
 *       but the test invoked the no‑arg constructor.</li>
 *   <li>Reflection was used to inject the mocks, which is unnecessary once the
 *       proper constructor is used.</li>
 * </ul>
 * This version uses the correct types, supplies them via the public constructor,
 * and verifies that the delegate and the parameters configuration are exercised
 * exactly as expected.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_2_SBTest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // arrange
        int port = 1234;
        int backlog = 50;

        // mock the delegate that actually creates the SSLServerSocket
        SSLServerSocketFactory delegate = Mockito.mock(SSLServerSocketFactory.class);
        SSLServerSocket mockedSslSocket = Mockito.mock(SSLServerSocket.class);
        Mockito.when(delegate.createServerSocket(port, backlog)).thenReturn(mockedSslSocket);

        // mock the SSL parameters configuration object that should be asked to configure the socket
        SSLParametersConfiguration mockedParameters = Mockito.mock(SSLParametersConfiguration.class);
        // the configure method is void; we just need it to be callable
        Mockito.doNothing().when(mockedParameters).configure(Mockito.any(SSLServerSocket.class));

        // instantiate the factory with the mocked collaborators
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(mockedParameters, delegate);

        // act
        ServerSocket result = factory.createServerSocket(port, backlog);

        // assert that the socket returned is exactly the one produced by the delegate
        assertSame("Factory should return the socket created by the delegate", mockedSslSocket, result);

        // verify that the delegate was called with the correct arguments
        Mockito.verify(delegate, Mockito.times(1)).createServerSocket(port, backlog);

        // verify that the parameters' configure method was invoked once with the created SSLServerSocket
        Mockito.verify(mockedParameters, Mockito.times(1)).configure(Mockito.eq(mockedSslSocket));
    }
}
