package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.ExpectedException;
import org.mockito.InOrder;
import org.mockito.Mockito;

import javax.net.SocketFactory;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ConfigurableSSLSocketFactory}.
 *
 * The tests verify:
 * <ul>
 *   <li>Each {@code createSocket} overload forwards the call to the delegate factory
 *       with the same arguments.</li>
 *   <li>The {@link SSLParametersConfiguration#configure(SSLConfigurable)} method is
 *       invoked exactly once for the created socket.</li>
 *   <li>The socket returned by the factory is the same instance produced by the delegate.</li>
 *   <li>IOException and UnknownHostException are propagated unchanged.</li>
 * </ul>
 *
 * No concrete implementation details of {@link SSLConfigurableSocket} are exercised;
 * the contract is verified via interaction testing (Mockito spies/verifications).
 */
public class ConfigurableSSLSocketFactoryTest {

    private SSLParametersConfiguration configurationSpy;
    private SSLSocketFactory delegateMock;
    private ConfigurableSSLSocketFactory factory;

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    @Before
    public void setUp() {
        // Use a real SSLParametersConfiguration instance but spy on it to verify interaction.
        SSLParametersConfiguration realConfig = new SSLParametersConfiguration();
        configurationSpy = Mockito.spy(realConfig);

        // Mock the delegate SSLSocketFactory – it is a JDK class, safe to mock.
        delegateMock = mock(SSLSocketFactory.class);

        // Create the factory under test.
        factory = new ConfigurableSSLSocketFactory(configurationSpy, delegateMock);
    }

    /**
     * Helper that creates a mock SSLSocket and stubs the delegate to return it.
     */
    private SSLSocket stubDelegateToReturnSocket() throws IOException {
        SSLSocket mockSocket = mock(SSLSocket.class);
        when(delegateMock.createSocket(any(InetAddress.class), anyInt(),
                any(InetAddress.class), anyInt())).thenReturn(mockSocket);
        when(delegateMock.createSocket(any(InetAddress.class), anyInt())).thenReturn(mockSocket);
        when(delegateMock.createSocket(anyString(), anyInt(),
                any(InetAddress.class), anyInt())).thenReturn(mockSocket);
        when(delegateMock.createSocket(anyString(), anyInt())).thenReturn(mockSocket);
        return mockSocket;
    }

    @Test
    public void createSocket_InetAddress_AllParams_ForwardsAndConfigures() throws Exception {
        InetAddress remote = InetAddress.getByName("127.0.0.1");
        InetAddress local = InetAddress.getByName("127.0.0.1");
        int remotePort = 443;
        int localPort = 0;

        SSLSocket mockSocket = stubDelegateToReturnSocket();

        Socket result = factory.createSocket(remote, remotePort, local, localPort);

        // Verify delegate invocation order and arguments
        verify(delegateMock, times(1)).createSocket(remote, remotePort, local, localPort);
        // Verify configure is called exactly once with a non‑null SSLConfigurable
        verify(configurationSpy, times(1)).configure(any(SSLConfigurable.class));
        // The returned socket must be the one from the delegate
        assertSame(mockSocket, result);
    }

    @Test
    public void createSocket_InetAddress_Simple_ForwardsAndConfigures() throws Exception {
        InetAddress remote = InetAddress.getByName("localhost");
        int port = 8443;

        SSLSocket mockSocket = stubDelegateToReturnSocket();

        Socket result = factory.createSocket(remote, port);

        verify(delegateMock, times(1)).createSocket(remote, port);
        verify(configurationSpy, times(1)).configure(any(SSLConfigurable.class));
        assertSame(mockSocket, result);
    }

    @Test
    public void createSocket_Host_AllParams_ForwardsAndConfigures() throws Exception {
        String host = "example.com";
        InetAddress local = InetAddress.getByName("127.0.0.1");
        int remotePort = 443;
        int localPort = 0;

        SSLSocket mockSocket = stubDelegateToReturnSocket();

        Socket result = factory.createSocket(host, remotePort, local, localPort);

        verify(delegateMock, times(1)).createSocket(host, remotePort, local, localPort);
        verify(configurationSpy, times(1)).configure(any(SSLConfigurable.class));
        assertSame(mockSocket, result);
    }

    @Test
    public void createSocket_Host_Simple_ForwardsAndConfigures() throws Exception {
        String host = "localhost";
        int port = 8443;

        SSLSocket mockSocket = stubDelegateToReturnSocket();

        Socket result = factory.createSocket(host, port);

        verify(delegateMock, times(1)).createSocket(host, port);
        verify(configurationSpy, times(1)).configure(any(SSLConfigurable.class));
        assertSame(mockSocket, result);
    }

    @Test
    public void createSocket_DelegateThrowsIOException_Propagates() throws Exception {
        InetAddress remote = InetAddress.getByName("127.0.0.1");
        InetAddress local = InetAddress.getByName("127.0.0.1");
        int remotePort = 443;
        int localPort = 0;

        when(delegateMock.createSocket(remote, remotePort, local, localPort))
                .thenThrow(new IOException("delegate failure"));

        thrown.expect(IOException.class);
        thrown.expectMessage("delegate failure");

        factory.createSocket(remote, remotePort, local, localPort);
    }

    @Test
    public void createSocket_Host_DelegateThrowsUnknownHostException_Propagates() throws Exception {
        String host = "nonexistent.host";
        int port = 1234;

        when(delegateMock.createSocket(host, port))
                .thenThrow(new UnknownHostException("unknown host"));

        thrown.expect(UnknownHostException.class);
        thrown.expectMessage("unknown host");

        factory.createSocket(host, port);
    }

    @Test
    public void createSocket_NullInetAddress_DelegateHandlesAndConfigures() throws Exception {
        // The delegate is free to decide what to do with a null address.
        // We simply verify that the factory forwards the null and still calls configure.
        when(delegateMock.createSocket(isNull(InetAddress.class), anyInt(),
                any(InetAddress.class), anyInt()))
                .thenReturn(mock(SSLSocket.class));

        Socket result = factory.createSocket(null, 443, InetAddress.getByName("127.0.0.1"), 0);

        verify(delegateMock, times(1)).createSocket(isNull(InetAddress.class), eq(443),
                any(InetAddress.class), eq(0));
        verify(configurationSpy, times(1)).configure(any(SSLConfigurable.class));
        assertNotNull(result);
    }

    @Test
    public void createSocket_NullHostString_DelegateHandlesAndConfigures() throws Exception {
        // Same idea as the null InetAddress test but for the String overload.
        when(delegateMock.createSocket(isNull(String.class), anyInt(),
                any(InetAddress.class), anyInt()))
                .thenReturn(mock(SSLSocket.class));

        Socket result = factory.createSocket(null, 443, InetAddress.getByName("127.0.0.1"), 0);

        verify(delegateMock, times(1)).createSocket(isNull(String.class), eq(443),
                any(InetAddress.class), eq(0));
        verify(configurationSpy, times(1)).configure(any(SSLConfigurable.class));
        assertNotNull(result);
    }

    @Test
    public void createSocket_MultipleCalls_ConfigurationInvokedEachTime() throws Exception {
        // Ensure that each call results in a fresh configure invocation.
        InetAddress remote = InetAddress.getByName("127.0.0.1");
        int port = 8443;

        SSLSocket mockSocket1 = mock(SSLSocket.class);
        SSLSocket mockSocket2 = mock(SSLSocket.class);

        when(delegateMock.createSocket(remote, port))
                .thenReturn(mockSocket1)   // first call
                .thenReturn(mockSocket2);  // second call

        Socket s1 = factory.createSocket(remote, port);
        Socket s2 = factory.createSocket(remote, port);

        verify(delegateMock, times(2)).createSocket(remote, port);
        verify(configurationSpy, times(2)).configure(any(SSLConfigurable.class));
        assertSame(mockSocket1, s1);
        assertSame(mockSocket2, s2);
    }
}
