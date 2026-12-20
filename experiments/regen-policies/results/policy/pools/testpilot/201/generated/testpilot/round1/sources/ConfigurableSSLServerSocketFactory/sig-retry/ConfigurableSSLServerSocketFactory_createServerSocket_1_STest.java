package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import java.net.InetAddress;

/**
 * Unit test for {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int, InetAddress)}.
 *
 * The test creates a {@link ConfigurableSSLServerSocketFactory} with a mocked
 * {@link SSLParametersConfiguration} and a mocked {@link SSLServerSocketFactory}
 * delegate. It then verifies that the factory forwards the call correctly and
 * returns the socket produced by the delegate.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_1_STest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // Arrange ------------------------------------------------------------
        // Mock the SSLServerSocket that the delegate will return.
        SSLServerSocket mockSslSocket = Mockito.mock(SSLServerSocket.class);

        // Mock the delegate SSLServerSocketFactory.
        SSLServerSocketFactory mockDelegate = Mockito.mock(SSLServerSocketFactory.class);
        int expectedPort = 12345;
        int expectedBacklog = 50;
        InetAddress expectedAddr = InetAddress.getByName("127.0.0.1");
        Mockito.when(mockDelegate.createServerSocket(expectedPort, expectedBacklog, expectedAddr))
               .thenReturn(mockSslSocket);

        // Mock the SSLParametersConfiguration required by the constructor.
        SSLParametersConfiguration mockConfig = Mockito.mock(SSLParametersConfiguration.class);

        // Create the factory under test using the constructor that accepts the
        // configuration and the delegate.
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(mockConfig, mockDelegate);

        // Act ----------------------------------------------------------------
        // Call the method under test.
        java.net.ServerSocket result = factory.createServerSocket(expectedPort,
                                                                 expectedBacklog,
                                                                 expectedAddr);

        // Assert -------------------------------------------------------------
        // The returned socket must be the exact mock we configured.
        assertSame("Factory should return the socket produced by the delegate",
                   mockSslSocket, result);

        // Verify that the delegate was invoked with the exact arguments.
        Mockito.verify(mockDelegate, Mockito.times(1))
               .createServerSocket(expectedPort, expectedBacklog, expectedAddr);
    }
}
