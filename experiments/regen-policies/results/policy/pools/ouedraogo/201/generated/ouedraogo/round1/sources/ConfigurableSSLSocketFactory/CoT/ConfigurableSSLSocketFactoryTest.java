package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.ExpectedException;
import org.mockito.InOrder;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigurableSSLSocketFactoryTest {

    private SSLParametersConfiguration config;
    private SSLSocketFactory delegateFactory;
    private ConfigurableSSLSocketFactory factory;

    @Before
    public void setUp() {
        // Use a real configuration object but spy on it to verify interactions
        config = spy(new SSLParametersConfiguration());
        delegateFactory = mock(SSLSocketFactory.class);
        factory = new ConfigurableSSLSocketFactory(config, delegateFactory);
    }

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    // -----------------------------------------------------------------------
    //  Public API extraction (for reference)
    // -----------------------------------------------------------------------
    // public ConfigurableSSLSocketFactory(SSLParametersConfiguration parameters,
    //                                    SSLSocketFactory delegate)
    // public Socket createSocket(InetAddress address, int port,
    //                           InetAddress localAddress, int localPort) throws IOException
    // public Socket createSocket(InetAddress host, int port) throws IOException
    // public Socket createSocket(String host, int port,
    //                           InetAddress localHost, int localPort)
    //                           throws IOException, UnknownHostException
    // public Socket createSocket(String host, int port)
    //                           throws IOException, UnknownHostException

    // -----------------------------------------------------------------------
    //  Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testCreateSocket_InetAddressFull() throws IOException {
        InetAddress remote = InetAddress.getByName("127.0.0.1");
        InetAddress local = InetAddress.getByName("127.0.0.1");
        SSLSocket mockSocket = mock(SSLSocket.class);

        when(delegateFactory.createSocket(remote, 443, local, 0)).thenReturn(mockSocket);

        Socket result = factory.createSocket(remote, 443, local, 0);

        assertSame("Factory should return the socket created by delegate", mockSocket, result);
        verify(config).configure(any(SSLConfigurable.class));
    }

    @Test
    public void testCreateSocket_InetAddressSimple() throws IOException {
        InetAddress remote = InetAddress.getByName("127.0.0.1");
        SSLSocket mockSocket = mock(SSLSocket.class);

        when(delegateFactory.createSocket(remote, 8443)).thenReturn(mockSocket);

        Socket result = factory.createSocket(remote, 8443);

        assertSame("Returned socket must be the delegate's socket", mockSocket, result);
        verify(config).configure(any(SSLConfigurable.class));
    }

    @Test
    public void testCreateSocket_HostFull() throws IOException, UnknownHostException {
        String host = "localhost";
        InetAddress local = InetAddress.getByName("127.0.0.1");
        SSLSocket mockSocket = mock(SSLSocket.class);

        when(delegateFactory.createSocket(host, 1234, local, 0)).thenReturn(mockSocket);

        Socket result = factory.createSocket(host, 1234, local, 0);

        assertSame(mockSocket, result);
        verify(config).configure(any(SSLConfigurable.class));
    }

    @Test
    public void testCreateSocket_HostSimple() throws IOException, UnknownHostException {
        String host = "localhost";
        SSLSocket mockSocket = mock(SSLSocket.class);

        when(delegateFactory.createSocket(host, 5678)).thenReturn(mockSocket);

        Socket result = factory.createSocket(host, 5678);

        assertSame(mockSocket, result);
        verify(config).configure(any(SSLConfigurable.class));
    }

    // -----------------------------------------------------------------------
    //  Edge case / exception handling tests
    // -----------------------------------------------------------------------

    @Test
    public void testDelegateThrowsIOException_InetAddressFull() throws IOException {
        InetAddress remote = InetAddress.getByName("127.0.0.1");
        InetAddress local = InetAddress.getByName("127.0.0.1");

        when(delegateFactory.createSocket(remote, 443, local, 0)).thenThrow(new IOException("boom"));

        thrown.expect(IOException.class);
        thrown.expectMessage("boom");

        factory.createSocket(remote, 443, local, 0);
    }

    @Test
    public void testDelegateThrowsIOException_InetAddressSimple() throws IOException {
        InetAddress remote = InetAddress.getByName("127.0.0.1");

        when(delegateFactory.createSocket(remote, 8443)).thenThrow(new IOException("boom2"));

        thrown.expect(IOException.class);
        thrown.expectMessage("boom2");

        factory.createSocket(remote, 8443);
    }

    @Test
    public void testDelegateThrowsUnknownHostException_HostFull() throws IOException, UnknownHostException {
        String host = "nonexistent.host";
        InetAddress local = InetAddress.getByName("127.0.0.1");

        when(delegateFactory.createSocket(host, 1234, local, 0)).thenThrow(new UnknownHostException("unknown"));

        thrown.expect(UnknownHostException.class);
        thrown.expectMessage("unknown");

        factory.createSocket(host, 1234, local, 0);
    }

    @Test
    public void testDelegateThrowsUnknownHostException_HostSimple() throws IOException, UnknownHostException {
        String host = "nonexistent.host";

        when(delegateFactory.createSocket(host, 5678)).thenThrow(new UnknownHostException("unknown2"));

        thrown.expect(UnknownHostException.class);
        thrown.expectMessage("unknown2");

        factory.createSocket(host, 5678);
    }

    @Test
    public void testNullDelegateCausesNullPointerExceptionOnCreate() throws IOException {
        ConfigurableSSLSocketFactory nullDelegateFactory =
                new ConfigurableSSLSocketFactory(config, null);

        InetAddress remote = InetAddress.getByName("127.0.0.1");

        thrown.expect(NullPointerException.class);
        nullDelegateFactory.createSocket(remote, 8443);
    }

    @Test
    public void testConfigureIsCalledBeforeSocketReturned() throws IOException {
        InetAddress remote = InetAddress.getByName("127.0.0.1");
        SSLSocket mockSocket = mock(SSLSocket.class);
        when(delegateFactory.createSocket(remote, 443)).thenReturn(mockSocket);

        // Use InOrder to assert configure() is invoked before the method returns
        InOrder inOrder = inOrder(config, delegateFactory);
        Socket result = factory.createSocket(remote, 443);
        inOrder.verify(delegateFactory).createSocket(remote, 443);
        inOrder.verify(config).configure(any(SSLConfigurable.class));

        assertSame(mockSocket, result);
    }

    // -----------------------------------------------------------------------
    //  Verification of SSLConfigurable wrapper behaviour (indirect)
    // -----------------------------------------------------------------------

    @Test
    public void testConfigureReceivesCorrectSocketInstance() throws IOException {
        InetAddress remote = InetAddress.getByName("127.0.0.1");
        SSLSocket mockSocket = mock(SSLSocket.class);
        when(delegateFactory.createSocket(remote, 8443)).thenReturn(mockSocket);

        // Capture the argument passed to configure()
        doAnswer(invocation -> {
            SSLConfigurable configurable = invocation.getArgument(0);
            // The wrapper should hold the same underlying socket
            assertTrue(configurable instanceof SSLConfigurableSocket);
            SSLConfigurableSocket wrapper = (SSLConfigurableSocket) configurable;
            // Use reflection to obtain the private field if needed (not required here)
            // but we can check that the wrapper's getSocket() returns the mock socket
            // (SSLConfigurableSocket exposes getSocket via its public API)
            assertSame(mockSocket, wrapper.getSocket());
            return null;
        }).when(config).configure(any(SSLConfigurable.class));

        factory.createSocket(remote, 8443);
        verify(config).configure(any(SSLConfigurable.class));
    }
}
