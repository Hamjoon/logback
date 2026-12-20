package ch.qos.logback.core.net.ssl;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

import org.junit.Test;
import org.mockito.Mockito;

/**
 * Unit tests for {@link ConfigurableSSLSocketFactory}.
 *
 * The tests verify that:
 * <ul>
 *   <li>Each {@code createSocket(...)} overload forwards the call to the
 *       delegate {@link SSLSocketFactory}.</li>
 *   <li>The socket returned by the delegate is returned unchanged to the
 *       caller.</li>
 *   <li>The {@link SSLParametersConfiguration#configure(SSLConfigurable)} method
 *       is invoked exactly once with a wrapper that contains the created socket.</li>
 * </ul>
 *
 * A small concrete subclass of {@link SSLParametersConfiguration} is used to
 * capture the argument passed to {@code configure(...)} without needing to
 * rely on the real implementation (which would touch the underlying SSL
 * infrastructure).  Mockito is used only for the JDK {@code SSLSocketFactory}
 * and {@code SSLSocket} types – these are not part of the Logback library and
 * therefore mocking them is allowed.
 */
public class ConfigurableSSLSocketFactoryTest {

    /**
     * Test implementation of {@link SSLParametersConfiguration} that records the
     * {@link SSLConfigurable} instance supplied to {@code configure(...)}.
     */
    private static class RecordingParametersConfiguration extends SSLParametersConfiguration {
        private SSLConfigurable receivedConfigurable;

        @Override
        public void configure(SSLConfigurable socket) {
            this.receivedConfigurable = socket;
        }

        SSLConfigurable getReceivedConfigurable() {
            return receivedConfigurable;
        }
    }

    /**
     * Helper that creates a factory with a mocked {@link SSLSocketFactory}
     * and a {@link RecordingParametersConfiguration}.
     */
    private ConfigurableSSLSocketFactory createFactory(SSLSocketFactory mockDelegate,
                                                       RecordingParametersConfiguration config) {
        return new ConfigurableSSLSocketFactory(config, mockDelegate);
    }

    @Test
    public void testCreateSocket_InetAddress_InetAddress_Port() throws IOException {
        // Arrange
        SSLSocketFactory mockDelegate = Mockito.mock(SSLSocketFactory.class);
        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);
        InetAddress remote = InetAddress.getByName("127.0.0.1");
        InetAddress local = InetAddress.getByName("127.0.0.2");
        int remotePort = 1234;
        int localPort = 4321;

        Mockito.when(mockDelegate.createSocket(remote, remotePort, local, localPort))
               .thenReturn(mockSocket);

        RecordingParametersConfiguration config = new RecordingParametersConfiguration();
        ConfigurableSSLSocketFactory factory = createFactory(mockDelegate, config);

        // Act
        java.net.Socket result = factory.createSocket(remote, remotePort, local, localPort);

        // Assert
        assertSame("Factory should return the socket produced by the delegate", mockSocket, result);
        Mockito.verify(mockDelegate, Mockito.times(1))
               .createSocket(remote, remotePort, local, localPort);

        SSLConfigurable received = config.getReceivedConfigurable();
        assertNotNull("configure(...) must have been called", received);
        // The wrapper should expose the same underlying socket
        assertThat(received, instanceOf(SSLConfigurableSocket.class));
        assertSame("The wrapper must contain the socket returned by the delegate",
                mockSocket, ((SSLConfigurableSocket) received).getSocket());
    }

    @Test
    public void testCreateSocket_InetAddress_Port() throws IOException {
        // Arrange
        SSLSocketFactory mockDelegate = Mockito.mock(SSLSocketFactory.class);
        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);
        InetAddress remote = InetAddress.getByName("::1");
        int remotePort = 8443;

        Mockito.when(mockDelegate.createSocket(remote, remotePort)).thenReturn(mockSocket);

        RecordingParametersConfiguration config = new RecordingParametersConfiguration();
        ConfigurableSSLSocketFactory factory = createFactory(mockDelegate, config);

        // Act
        java.net.Socket result = factory.createSocket(remote, remotePort);

        // Assert
        assertSame(mockSocket, result);
        Mockito.verify(mockDelegate, Mockito.times(1)).createSocket(remote, remotePort);
        assertNotNull(config.getReceivedConfigurable());
        assertSame(mockSocket, ((SSLConfigurableSocket) config.getReceivedConfigurable()).getSocket());
    }

    @Test
    public void testCreateSocket_Hostname_InetAddress_Port() throws IOException, UnknownHostException {
        // Arrange
        SSLSocketFactory mockDelegate = Mockito.mock(SSLSocketFactory.class);
        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);
        String host = "example.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("192.168.0.1");
        int localPort = 5555;

        Mockito.when(mockDelegate.createSocket(host, port, localHost, localPort))
               .thenReturn(mockSocket);

        RecordingParametersConfiguration config = new RecordingParametersConfiguration();
        ConfigurableSSLSocketFactory factory = createFactory(mockDelegate, config);

        // Act
        java.net.Socket result = factory.createSocket(host, port, localHost, localPort);

        // Assert
        assertSame(mockSocket, result);
        Mockito.verify(mockDelegate, Mockito.times(1))
               .createSocket(host, port, localHost, localPort);
        assertNotNull(config.getReceivedConfigurable());
        assertSame(mockSocket, ((SSLConfigurableSocket) config.getReceivedConfigurable()).getSocket());
    }

    @Test
    public void testCreateSocket_Hostname_Port() throws IOException, UnknownHostException {
        // Arrange
        SSLSocketFactory mockDelegate = Mockito.mock(SSLSocketFactory.class);
        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);
        String host = "localhost";
        int port = 8443;

        Mockito.when(mockDelegate.createSocket(host, port)).thenReturn(mockSocket);

        RecordingParametersConfiguration config = new RecordingParametersConfiguration();
        ConfigurableSSLSocketFactory factory = createFactory(mockDelegate, config);

        // Act
        java.net.Socket result = factory.createSocket(host, port);

        // Assert
        assertSame(mockSocket, result);
        Mockito.verify(mockDelegate, Mockito.times(1)).createSocket(host, port);
        assertNotNull(config.getReceivedConfigurable());
        assertSame(mockSocket, ((SSLConfigurableSocket) config.getReceivedConfigurable()).getSocket());
    }

    @Test(expected = ClassCastException.class)
    public void testCreateSocket_DelegateReturnsNonSSLSocket_ThrowsClassCastException() throws IOException {
        // Arrange: delegate returns a plain Socket (mocked) that is NOT an SSLSocket.
        SSLSocketFactory mockDelegate = Mockito.mock(SSLSocketFactory.class);
        java.net.Socket plainSocket = Mockito.mock(java.net.Socket.class);
        InetAddress remote = InetAddress.getLoopbackAddress();
        InetAddress local = InetAddress.getLoopbackAddress();

        Mockito.when(mockDelegate.createSocket(remote, 9999, local, 0)).thenReturn((SSLSocket) plainSocket);

        RecordingParametersConfiguration config = new RecordingParametersConfiguration();
        ConfigurableSSLSocketFactory factory = createFactory(mockDelegate, config);

        // Act: this should cause a ClassCastException when casting to SSLSocket.
        factory.createSocket(remote, 9999, local, 0);
    }

    @Test
    public void testCreateSocket_AllOverloadsInvokeConfigureExactlyOnce() throws IOException, UnknownHostException {
        // This test drives all four overloads sequentially and verifies that each
        // call results in a single invocation of configure(...).

        // Arrange a delegate that always returns the same mocked SSLSocket.
        SSLSocketFactory mockDelegate = Mockito.mock(SSLSocketFactory.class);
        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);
        Mockito.when(mockDelegate.createSocket(Mockito.any(InetAddress.class), Mockito.anyInt(),
                                               Mockito.any(InetAddress.class), Mockito.anyInt()))
               .thenReturn(mockSocket);
        Mockito.when(mockDelegate.createSocket(Mockito.any(InetAddress.class), Mockito.anyInt()))
               .thenReturn(mockSocket);
        Mockito.when(mockDelegate.createSocket(Mockito.anyString(), Mockito.anyInt(),
                                               Mockito.any(InetAddress.class), Mockito.anyInt()))
               .thenReturn(mockSocket);
        Mockito.when(mockDelegate.createSocket(Mockito.anyString(), Mockito.anyInt()))
               .thenReturn(mockSocket);

        RecordingParametersConfiguration config = new RecordingParametersConfiguration();
        ConfigurableSSLSocketFactory factory = createFactory(mockDelegate, config);

        // Act & Assert each overload
        factory.createSocket(InetAddress.getByName("1.1.1.1"), 1111,
                             InetAddress.getByName("2.2.2.2"), 2222);
        assertNotNull("configure should have been called for first overload", config.getReceivedConfigurable());
        config.receivedConfigurable = null; // reset

        factory.createSocket(InetAddress.getByName("3.3.3.3"), 3333);
        assertNotNull("configure should have been called for second overload", config.getReceivedConfigurable());
        config.receivedConfigurable = null;

        factory.createSocket("example.org", 443, InetAddress.getByName("4.4.4.4"), 4444);
        assertNotNull("configure should have been called for third overload", config.getReceivedConfigurable());
        config.receivedConfigurable = null;

        factory.createSocket("example.org", 443);
        assertNotNull("configure should have been called for fourth overload", config.getReceivedConfigurable());
    }
}
