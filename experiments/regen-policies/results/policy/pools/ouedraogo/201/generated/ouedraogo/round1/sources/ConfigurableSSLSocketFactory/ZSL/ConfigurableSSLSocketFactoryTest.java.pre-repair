package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/**
 * Unit tests for {@link ConfigurableSSLSocketFactory}.
 *
 * The tests verify that:
 * <ul>
 *   <li>Each {@code createSocket} overload delegates to the underlying {@link SSLSocketFactory}
 *       and returns the socket produced by the delegate.</li>
 *   <li>The {@link SSLParametersConfiguration#configure(SSLConfigurable)} method is invoked
 *       exactly once for every newly created socket.</li>
 *   <li>IOExceptions thrown by the delegate are propagated to the caller.</li>
 * </ul>
 *
 * Real {@link SSLSocketFactory} and {@link SSLSocket} instances are mocked with Mockito
 * (these are JDK classes, not part of the Logback library, so mocking is allowed).
 * The {@link SSLParametersConfiguration} instance is a real object wrapped with a Mockito
 * spy so that we can verify the invocation of {@code configure(...)} without altering its
 * behaviour.
 */
public class ConfigurableSSLSocketFactoryTest {

    private SSLParametersConfiguration configSpy;
    private SSLSocketFactory delegateMock;
    private SSLSocket socketMock;
    private ConfigurableSSLSocketFactory factory;

    @Before
    public void setUp() {
        // Real configuration object wrapped with a spy to verify method calls.
        configSpy = Mockito.spy(new SSLParametersConfiguration());

        // Mock the JDK SSLSocketFactory and SSLSocket.
        delegateMock = Mockito.mock(SSLSocketFactory.class);
        socketMock = Mockito.mock(SSLSocket.class);

        // Build the factory under test.
        factory = new ConfigurableSSLSocketFactory(configSpy, delegateMock);
    }

    @Test
    public void testCreateSocket_InetAddress_InetAddress() throws IOException {
        InetAddress remote = InetAddress.getByName("127.0.0.1");
        InetAddress local = InetAddress.getByName("127.0.0.1");
        int remotePort = 8443;
        int localPort = 0;

        // Stub the delegate to return our mock socket.
        when(delegateMock.createSocket(remote, remotePort, local, localPort)).thenReturn(socketMock);

        // Invoke the method under test.
        Socket result = factory.createSocket(remote, remotePort, local, localPort);

        // Verify that the returned socket is the same instance supplied by the delegate.
        assertSame("Returned socket should be the delegate's socket", socketMock, result);

        // Verify that configure was called exactly once with any SSLConfigurable.
        verify(configSpy, times(1)).configure(any(SSLConfigurable.class));

        // No other interactions with the config object.
        verifyNoMoreInteractions(configSpy);
    }

    @Test
    public void testCreateSocket_InetAddress() throws IOException {
        InetAddress remote = InetAddress.getByName("localhost");
        int remotePort = 443;

        when(delegateMock.createSocket(remote, remotePort)).thenReturn(socketMock);

        Socket result = factory.createSocket(remote, remotePort);

        assertSame("Returned socket should be the delegate's socket", socketMock, result);
        verify(configSpy, times(1)).configure(any(SSLConfigurable.class));
        verifyNoMoreInteractions(configSpy);
    }

    @Test
    public void testCreateSocket_String_InetAddress() throws IOException, UnknownHostException {
        String host = "example.com";
        int port = 8443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;

        when(delegateMock.createSocket(host, port, localHost, localPort)).thenReturn(socketMock);

        Socket result = factory.createSocket(host, port, localHost, localPort);

        assertSame("Returned socket should be the delegate's socket", socketMock, result);
        verify(configSpy, times(1)).configure(any(SSLConfigurable.class));
        verifyNoMoreInteractions(configSpy);
    }

    @Test
    public void testCreateSocket_String() throws IOException, UnknownHostException {
        String host = "example.org";
        int port = 443;

        when(delegateMock.createSocket(host, port)).thenReturn(socketMock);

        Socket result = factory.createSocket(host, port);

        assertSame("Returned socket should be the delegate's socket", socketMock, result);
        verify(configSpy, times(1)).configure(any(SSLConfigurable.class));
        verifyNoMoreInteractions(configSpy);
    }

    @Test(expected = IOException.class)
    public void testCreateSocket_InetAddress_PropagatesIOException() throws IOException {
        InetAddress remote = InetAddress.getByName("10.0.0.1");
        InetAddress local = InetAddress.getByName("10.0.0.2");
        int remotePort = 1234;
        int localPort = 5678;

        // Simulate an IOException from the delegate.
        when(delegateMock.createSocket(remote, remotePort, local, localPort))
                .thenThrow(new IOException("simulated I/O failure"));

        // The factory should propagate the exception.
        factory.createSocket(remote, remotePort, local, localPort);
    }

    @Test(expected = IOException.class)
    public void testCreateSocket_String_PropagatesIOException() throws IOException, UnknownHostException {
        String host = "nonexistent.host";
        int port = 9999;

        when(delegateMock.createSocket(host, port)).thenThrow(new IOException("simulated I/O failure"));

        factory.createSocket(host, port);
    }
}
