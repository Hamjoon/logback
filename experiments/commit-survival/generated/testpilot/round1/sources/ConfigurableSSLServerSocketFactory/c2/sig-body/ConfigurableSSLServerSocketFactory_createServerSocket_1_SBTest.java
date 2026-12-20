package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import javax.net.ServerSocketFactory;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import javax.net.ssl.SSLServerSocket;

/**
 * Tests the {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int, InetAddress)}
 * method. The test verifies that:
 * <ul>
 *   <li>The delegate {@link ServerSocketFactory} is invoked with the supplied arguments.</li>
 *   <li>The returned {@link ServerSocket} is the one produced by the delegate.</li>
 *   <li>The {@link SSLParameters} instance is asked to {@code configure} an {@link SSLConfigurableServerSocket}
 *       that wraps the created {@link SSLServerSocket}.</li>
 * </ul>
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_1_SBTest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // Arrange
        int port = 12345;
        int backlog = 50;
        InetAddress address = InetAddress.getByName("127.0.0.1");

        // Mock the delegate ServerSocketFactory
        ServerSocketFactory delegateFactory = Mockito.mock(ServerSocketFactory.class);
        // Mock the SSLParameters used for configuration
        SSLParameters sslParameters = Mockito.mock(SSLParameters.class);
        // Mock the SSLServerSocket that the delegate will return
        SSLServerSocket mockSslSocket = Mockito.mock(SSLServerSocket.class);

        // Configure the delegate to return the mocked SSLServerSocket
        Mockito.when(delegateFactory.createServerSocket(port, backlog, address))
               .thenReturn(mockSslSocket);

        // Build the factory under test
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(delegateFactory, sslParameters);

        // Act
        ServerSocket resultSocket = factory.createServerSocket(port, backlog, address);

        // Assert that the socket returned is exactly the one from the delegate
        assertSame("Factory should return the socket produced by the delegate",
                mockSslSocket, resultSocket);

        // Capture the argument passed to SSLParameters.configure(...)
        ArgumentCaptor<SSLConfigurableServerSocket> captor =
                ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        Mockito.verify(sslParameters, Mockito.times(1))
               .configure(captor.capture());

        // Verify that the captured argument is an SSLConfigurableServerSocket wrapping the same SSLServerSocket
        SSLConfigurableServerSocket captured = captor.getValue();
        assertNotNull("configure should receive a non‑null SSLConfigurableServerSocket", captured);

        // Use reflection to inspect the private 'socket' field inside SSLConfigurableServerSocket
        java.lang.reflect.Field socketField = SSLConfigurableServerSocket.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        Object innerSocket = socketField.get(captured);
        assertSame("The SSLConfigurableServerSocket should wrap the socket returned by the delegate",
                mockSslSocket, innerSocket);
    }
}
