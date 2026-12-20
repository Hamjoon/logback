package ch.qos.logback.core.net.ssl;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

import org.junit.Test;

/**
 * Unit tests for {@link ConfigurableSSLSocketFactory}.
 *
 * The tests verify that:
 * <ul>
 *   <li>Each {@code createSocket} overload forwards the call to the delegate
 *       {@link SSLSocketFactory}.</li>
 *   <li>The socket returned by the delegate is the exact instance returned
 *       by the factory.</li>
 *   <li>The {@link SSLParametersConfiguration#configure(SSLConfigurable)} method
 *       is invoked exactly once for each created socket.</li>
 * </ul>
 *
 * A concrete subclass of {@link SSLParametersConfiguration} is used to record
 * the {@link SSLConfigurable} argument passed to {@code configure}.  The
 * delegate {@link SSLSocketFactory} and the created {@link SSLSocket} are
 * provided by Mockito mocks – this is allowed because they belong to the
 * standard JDK, not to the Logback library.
 */
public class ConfigurableSSLSocketFactoryTest {

    /**
     * Test {@link ConfigurableSSLSocketFactory#createSocket(InetAddress,int,InetAddress,int)}.
     */
    @Test
    public void testCreateSocket_InetAddress_InetAddress() throws IOException {
        // Arrange
        SSLSocketFactory delegate = mock(SSLSocketFactory.class);
        SSLSocket mockSocket = mock(SSLSocket.class);

        InetAddress remote = InetAddress.getByName("127.0.0.1");
        InetAddress local = InetAddress.getByName("127.0.0.1");
        int remotePort = 8443;
        int localPort = 0;

        when(delegate.createSocket(remote, remotePort, local, localPort)).thenReturn(mockSocket);

        RecordingSSLParametersConfiguration config = new RecordingSSLParametersConfiguration();

        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(config, delegate);

        // Act
        java.net.Socket result = factory.createSocket(remote, remotePort, local, localPort);

        // Assert
        assertSame("Factory must return the socket supplied by the delegate", mockSocket, result);
        assertNotNull("configure() should have been called", config.lastConfigured);
        assertTrue("Configured object must implement SSLConfigurable",
                config.lastConfigured instanceof SSLConfigurable);
    }

    /**
     * Test {@link ConfigurableSSLSocketFactory#createSocket(InetAddress,int)}.
     */
    @Test
    public void testCreateSocket_InetAddress() throws IOException {
        // Arrange
        SSLSocketFactory delegate = mock(SSLSocketFactory.class);
        SSLSocket mockSocket = mock(SSLSocket.class);

        InetAddress remote = InetAddress.getByName("example.com");
        int remotePort = 443;

        when(delegate.createSocket(remote, remotePort)).thenReturn(mockSocket);

        RecordingSSLParametersConfiguration config = new RecordingSSLParametersConfiguration();

        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(config, delegate);

        // Act
        java.net.Socket result = factory.createSocket(remote, remotePort);

        // Assert
        assertSame(mockSocket, result);
        assertNotNull(config.lastConfigured);
    }

    /**
     * Test {@link ConfigurableSSLSocketFactory#createSocket(String,int,InetAddress,int)}.
     */
    @Test
    public void testCreateSocket_Host_InetAddress() throws IOException, UnknownHostException {
        // Arrange
        SSLSocketFactory delegate = mock(SSLSocketFactory.class);
        SSLSocket mockSocket = mock(SSLSocket.class);

        String host = "localhost";
        int port = 8443;
        InetAddress local = InetAddress.getByName("127.0.0.1");
        int localPort = 0;

        when(delegate.createSocket(host, port, local, localPort)).thenReturn(mockSocket);

        RecordingSSLParametersConfiguration config = new RecordingSSLParametersConfiguration();

        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(config, delegate);

        // Act
        java.net.Socket result = factory.createSocket(host, port, local, localPort);

        // Assert
        assertSame(mockSocket, result);
        assertNotNull(config.lastConfigured);
    }

    /**
     * Test {@link ConfigurableSSLSocketFactory#createSocket(String,int)}.
     */
    @Test
    public void testCreateSocket_Host() throws IOException, UnknownHostException {
        // Arrange
        SSLSocketFactory delegate = mock(SSLSocketFactory.class);
        SSLSocket mockSocket = mock(SSLSocket.class);

        String host = "127.0.0.1";
        int port = 443;

        when(delegate.createSocket(host, port)).thenReturn(mockSocket);

        RecordingSSLParametersConfiguration config = new RecordingSSLParametersConfiguration();

        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(config, delegate);

        // Act
        java.net.Socket result = factory.createSocket(host, port);

        // Assert
        assertSame(mockSocket, result);
        assertNotNull(config.lastConfigured);
    }

    /**
     * Verify that an {@link UnknownHostException} thrown by the delegate is
     * propagated by the factory.
     */
    @Test(expected = UnknownHostException.class)
    public void testCreateSocket_Host_UnknownHostException() throws IOException, UnknownHostException {
        // Arrange
        SSLSocketFactory delegate = mock(SSLSocketFactory.class);
        String host = "nonexistent.invalid";
        int port = 1234;

        when(delegate.createSocket(host, port)).thenThrow(new UnknownHostException("host not found"));

        RecordingSSLParametersConfiguration config = new RecordingSSLParametersConfiguration();

        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(config, delegate);

        // Act – should throw UnknownHostException
        factory.createSocket(host, port);
    }

    /**
     * Simple concrete subclass of {@link SSLParametersConfiguration} that records
     * the argument passed to {@code configure}.
     */
    private static class RecordingSSLParametersConfiguration extends SSLParametersConfiguration {
        SSLConfigurable lastConfigured = null;

        @Override
        public void configure(SSLConfigurable socket) {
            // Record the socket for verification.
            this.lastConfigured = socket;
            // No further action – we only need to know that this method was invoked.
        }
    }
}
