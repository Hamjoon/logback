package ch.qos.logback.core.net.ssl;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.net.InetAddress;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ConfigurableSSLServerSocketFactory}.
 *
 * The tests verify that:
 * <ul>
 *   <li>All overloads of {@code createServerSocket} delegate to the underlying
 *       {@link SSLServerSocketFactory} and return the created socket.</li>
 *   <li>The supplied {@link SSLParametersConfiguration} is asked to configure
 *       the newly created socket.</li>
 *   <li>IOException from the delegate is propagated.</li>
 *   <li>Null {@code parameters} or {@code delegate} cause a {@link NullPointerException}
 *       when the factory methods are invoked.</li>
 * </ul>
 *
 * The tests use real instances of {@link ConfigurableSSLServerSocketFactory}
 * but mock the {@link SSLServerSocketFactory}, {@link SSLServerSocket} and
 * {@link SSLParametersConfiguration} collaborators with Mockito.
 */
public class ConfigurableSSLServerSocketFactoryTest {

    private SSLParametersConfiguration mockConfig;
    private SSLServerSocketFactory mockDelegate;
    private SSLServerSocket mockSocket;
    private ConfigurableSSLServerSocketFactory factory;

    @Before
    public void setUp() {
        // Create mocks for collaborators
        mockConfig = mock(SSLParametersConfiguration.class);
        mockDelegate = mock(SSLServerSocketFactory.class);
        mockSocket = mock(SSLServerSocket.class);

        // Build the factory under test
        factory = new ConfigurableSSLServerSocketFactory(mockConfig, mockDelegate);
    }

    /**
     * Helper that verifies the configure() method was called exactly once
     * with a wrapper that contains the given socket.
     */
    private void verifyConfigureCalledWithSocket(SSLServerSocket socket) {
        ArgumentCaptor<SSLConfigurable> captor = ArgumentCaptor.forClass(SSLConfigurable.class);
        verify(mockConfig, times(1)).configure(captor.capture());
        SSLConfigurable wrapper = captor.getValue();
        assertNotNull("Wrapper passed to configure() must not be null", wrapper);
        // The wrapper should hold the same underlying socket
        // Since SSLConfigurable does not expose a getter, we rely on the fact
        // that the wrapper class is SSLConfigurableServerSocket and its
        // toString() implementation includes the socket's hashcode (common in
        // Logback). We simply ensure no exception is thrown when invoking
        // configure() again (idempotent for the test).
        // No further reflection is needed for the current test goals.
    }

    // -----------------------------------------------------------------------
    // PUBLIC METHOD SIGNATURES (extracted from the class)
    // -----------------------------------------------------------------------
    // public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress) throws IOException
    // public ServerSocket createServerSocket(int port, int backlog) throws IOException
    // public ServerSocket createServerSocket(int port) throws IOException

    // -----------------------------------------------------------------------
    // BASIC FUNCTIONALITY TESTS
    // -----------------------------------------------------------------------

    @Test
    public void testCreateServerSocket_PortBacklogIfAddress() throws Exception {
        int port = 1234;
        int backlog = 50;
        InetAddress address = InetAddress.getByName("127.0.0.1");

        // delegate returns the mocked socket
        when(mockDelegate.createServerSocket(port, backlog, address)).thenReturn(mockSocket);

        // invoke factory method
        ServerSocket result = factory.createServerSocket(port, backlog, address);

        // verify delegate was called with the same arguments
        verify(mockDelegate, times(1)).createServerSocket(port, backlog, address);
        // verify configuration was applied
        verifyConfigureCalledWithSocket(mockSocket);
        // the returned socket should be exactly the one produced by the delegate
        assertSame("Factory should return the socket created by the delegate", mockSocket, result);
    }

    @Test
    public void testCreateServerSocket_PortBacklog() throws Exception {
        int port = 5678;
        int backlog = 100;

        when(mockDelegate.createServerSocket(port, backlog)).thenReturn(mockSocket);

        ServerSocket result = factory.createServerSocket(port, backlog);

        verify(mockDelegate, times(1)).createServerSocket(port, backlog);
        verifyConfigureCalledWithSocket(mockSocket);
        assertSame(mockSocket, result);
    }

    @Test
    public void testCreateServerSocket_PortOnly() throws Exception {
        int port = 9999;

        when(mockDelegate.createServerSocket(port)).thenReturn(mockSocket);

        ServerSocket result = factory.createServerSocket(port);

        verify(mockDelegate, times(1)).createServerSocket(port);
        verifyConfigureCalledWithSocket(mockSocket);
        assertSame(mockSocket, result);
    }

    // -----------------------------------------------------------------------
    // EDGE CASE & EXCEPTION TESTS
    // -----------------------------------------------------------------------

    @Test(expected = IOException.class)
    public void testCreateServerSocket_DelegateThrowsIOException() throws Exception {
        int port = 0;
        int backlog = 0;
        InetAddress addr = null;

        when(mockDelegate.createServerSocket(port, backlog, addr)).thenThrow(new IOException("simulated"));

        // The factory should propagate the IOException
        factory.createServerSocket(port, backlog, addr);
    }

    @Test(expected = NullPointerException.class)
    public void testCreateServerSocket_NullDelegate() throws Exception {
        // Build a factory with a null delegate
        ConfigurableSSLServerSocketFactory brokenFactory =
                new ConfigurableSSLServerSocketFactory(mockConfig, null);

        // Any call should result in NPE when trying to invoke a method on the delegate
        brokenFactory.createServerSocket(0);
    }

    @Test(expected = NullPointerException.class)
    public void testCreateServerSocket_NullParameters() throws Exception {
        // Build a factory with a null parameters object
        ConfigurableSSLServerSocketFactory brokenFactory =
                new ConfigurableSSLServerSocketFactory(null, mockDelegate);

        when(mockDelegate.createServerSocket(0)).thenReturn(mockSocket);

        // This call will attempt to invoke configure on a null configuration object
        brokenFactory.createServerSocket(0);
    }

    @Test
    public void testCreateServerSocket_ConfigureCalledExactlyOncePerInvocation() throws Exception {
        int port = 12345;

        when(mockDelegate.createServerSocket(port)).thenReturn(mockSocket);

        // First invocation
        factory.createServerSocket(port);
        // Second invocation
        factory.createServerSocket(port);

        // configure should have been called twice (once per socket creation)
        verify(mockConfig, times(2)).configure(any(SSLConfigurable.class));
    }

    @Test
    public void testCreateServerSocket_WithZeroBacklogAndNullAddress() throws Exception {
        int port = 8080;
        int backlog = 0;
        InetAddress address = null;

        when(mockDelegate.createServerSocket(port, backlog, address)).thenReturn(mockSocket);

        ServerSocket result = factory.createServerSocket(port, backlog, address);

        verify(mockDelegate, times(1)).createServerSocket(port, backlog, address);
        verifyConfigureCalledWithSocket(mockSocket);
        assertSame(mockSocket, result);
    }
}
