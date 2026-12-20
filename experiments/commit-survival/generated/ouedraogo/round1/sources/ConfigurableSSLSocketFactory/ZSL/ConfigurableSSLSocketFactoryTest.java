package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.ExpectedException;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/**
 * Comprehensive unit tests for {@link ConfigurableSSLSocketFactory}.
 *
 * The tests verify that:
 * <ul>
 *   <li>Each {@code createSocket} overload forwards the call to the delegate
 *       {@link SSLSocketFactory} with the exact arguments.</li>
 *   <li>The socket returned by the delegate is the same instance returned by the
 *       factory.</li>
 *   <li>The {@link SSLParametersConfiguration} is invoked exactly once per
 *       socket creation, receiving an {@link SSLConfigurable} that wraps the
 *       delegate socket.</li>
 *   <li>Checked exceptions from the delegate are propagated unchanged.</li>
 * </ul>
 *
 * Real objects are used for {@link InetAddress} and the standard JDK
 * {@link SSLSocketFactory}/ {@link SSLSocket} are mocked with Mockito (they are
 * not part of the Logback library, so mocking them complies with the
 * “no‑mock‑library‑classes” rule).
 */
public class ConfigurableSSLSocketFactoryTest {

    private SSLParametersConfiguration mockConfig;
    private SSLSocketFactory mockDelegate;
    private SSLSocket mockSocket;

    @Before
    public void setUp() {
        // Mockito mocks for the collaborators
        mockConfig   = Mockito.mock(SSLParametersConfiguration.class);
        mockDelegate = Mockito.mock(SSLSocketFactory.class);
        mockSocket   = Mockito.mock(SSLSocket.class);
    }

    // -------------------------------------------------------------------------
    // Helper to capture the SSLConfigurable argument passed to configure()
    // -------------------------------------------------------------------------
    private SSLConfigurable captureConfiguredSocket() {
        ArgumentCaptor<SSLConfigurable> captor = ArgumentCaptor.forClass(SSLConfigurable.class);
        Mockito.verify(mockConfig).configure(captor.capture());
        return captor.getValue();
    }

    // -------------------------------------------------------------------------
    // Tests for the four createSocket overloads
    // -------------------------------------------------------------------------

    @Test
    public void testCreateSocket_InetAddressFull() throws IOException {
        InetAddress remote = InetAddress.getByName("127.0.0.1");
        InetAddress local  = InetAddress.getByName("127.0.0.2");
        int remotePort = 1234;
        int localPort  = 5678;

        Mockito.when(mockDelegate.createSocket(remote, remotePort, local, localPort))
               .thenReturn(mockSocket);

        ConfigurableSSLSocketFactory factory =
                new ConfigurableSSLSocketFactory(mockConfig, mockDelegate);

        Socket result = factory.createSocket(remote, remotePort, local, localPort);

        // verify delegate interaction
        Mockito.verify(mockDelegate).createSocket(remote, remotePort, local, localPort);
        // the socket we get back must be the exact delegate socket
        assertSame("Returned socket should be the delegate's socket", mockSocket, result);
        // configuration must have been applied once
        SSLConfigurable configured = captureConfiguredSocket();
        assertThat(configured, instanceOf(SSLConfigurableSocket.class));
        // sanity‑check that the wrapped socket is the delegate socket
        assertSame("SSLConfigurableSocket must wrap the delegate socket",
                mockSocket,
                ((SSLConfigurableSocket) configured).getSocket());
    }

    @Test
    public void testCreateSocket_InetAddressSimple() throws IOException {
        InetAddress remote = InetAddress.getByName("192.168.1.10");
        int remotePort = 8443;

        Mockito.when(mockDelegate.createSocket(remote, remotePort))
               .thenReturn(mockSocket);

        ConfigurableSSLSocketFactory factory =
                new ConfigurableSSLSocketFactory(mockConfig, mockDelegate);

        Socket result = factory.createSocket(remote, remotePort);

        Mockito.verify(mockDelegate).createSocket(remote, remotePort);
        assertSame(mockSocket, result);

        SSLConfigurable configured = captureConfiguredSocket();
        assertThat(configured, instanceOf(SSLConfigurableSocket.class));
        assertSame(mockSocket, ((SSLConfigurableSocket) configured).getSocket());
    }

    @Test
    public void testCreateSocket_HostPortFull() throws IOException, UnknownHostException {
        String host = "example.com";
        InetAddress local = InetAddress.getByName("10.0.0.1");
        int port = 443;
        int localPort = 0; // let the OS pick a local port

        Mockito.when(mockDelegate.createSocket(host, port, local, localPort))
               .thenReturn(mockSocket);

        ConfigurableSSLSocketFactory factory =
                new ConfigurableSSLSocketFactory(mockConfig, mockDelegate);

        Socket result = factory.createSocket(host, port, local, localPort);

        Mockito.verify(mockDelegate).createSocket(host, port, local, localPort);
        assertSame(mockSocket, result);

        SSLConfigurable configured = captureConfiguredSocket();
        assertThat(configured, instanceOf(SSLConfigurableSocket.class));
        assertSame(mockSocket, ((SSLConfigurableSocket) configured).getSocket());
    }

    @Test
    public void testCreateSocket_HostPortSimple() throws IOException, UnknownHostException {
        String host = "localhost";
        int port = 8443;

        Mockito.when(mockDelegate.createSocket(host, port))
               .thenReturn(mockSocket);

        ConfigurableSSLSocketFactory factory =
                new ConfigurableSSLSocketFactory(mockConfig, mockDelegate);

        Socket result = factory.createSocket(host, port);

        Mockito.verify(mockDelegate).createSocket(host, port);
        assertSame(mockSocket, result);

        SSLConfigurable configured = captureConfiguredSocket();
        assertThat(configured, instanceOf(SSLConfigurableSocket.class));
        assertSame(mockSocket, ((SSLConfigurableSocket) configured).getSocket());
    }

    // -------------------------------------------------------------------------
    // Exception propagation tests
    // -------------------------------------------------------------------------

    @Test(expected = IOException.class)
    public void testCreateSocket_InetAddressFull_IOExceptionPropagates() throws IOException {
        InetAddress remote = InetAddress.getByName("10.1.1.1");
        InetAddress local  = InetAddress.getByName("10.1.1.2");
        int remotePort = 1111;
        int localPort  = 2222;

        Mockito.when(mockDelegate.createSocket(remote, remotePort, local, localPort))
               .thenThrow(new IOException("simulated I/O failure"));

        ConfigurableSSLSocketFactory factory =
                new ConfigurableSSLSocketFactory(mockConfig, mockDelegate);

        factory.createSocket(remote, remotePort, local, localPort);
    }

    @Test(expected = UnknownHostException.class)
    public void testCreateSocket_HostPortSimple_UnknownHostExceptionPropagates()
            throws IOException, UnknownHostException {
        String badHost = "nonexistent.invalid";
        int port = 1234;

        Mockito.when(mockDelegate.createSocket(badHost, port))
               .thenThrow(new UnknownHostException("host not found"));

        ConfigurableSSLSocketFactory factory =
                new ConfigurableSSLSocketFactory(mockConfig, mockDelegate);

        factory.createSocket(badHost, port);
    }

    // -------------------------------------------------------------------------
    // Defensive test – verify that configure() is *not* called when delegate
    // throws (the exception should abort the method before configuration).
    // -------------------------------------------------------------------------
    @Test
    public void testConfigureNotCalledWhenDelegateFails() throws IOException {
        InetAddress remote = InetAddress.getByName("8.8.8.8");
        int port = 443;

        Mockito.when(mockDelegate.createSocket(remote, port))
               .thenThrow(new IOException("delegate failure"));

        ConfigurableSSLSocketFactory factory =
                new ConfigurableSSLSocketFactory(mockConfig, mockDelegate);

        try {
            factory.createSocket(remote, port);
            fail("Expected IOException to be thrown");
        } catch (IOException e) {
            // expected
        }

        // verify that configure() was never invoked
        Mockito.verify(mockConfig, Mockito.never()).configure(Mockito.any(SSLConfigurable.class));
    }
}
