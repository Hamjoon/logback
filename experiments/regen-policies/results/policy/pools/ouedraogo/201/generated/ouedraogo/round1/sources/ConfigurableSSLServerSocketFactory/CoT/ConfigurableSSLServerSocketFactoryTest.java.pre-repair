package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

/**
 * Unit tests for {@link ConfigurableSSLServerSocketFactory}.
 */
public class ConfigurableSSLServerSocketFactoryTest {

    /**
     * Minimal concrete implementation of {@link SSLServerSocket} that
     * provides no‑op implementations of all abstract methods.
     */
    private static class DummySSLServerSocket extends SSLServerSocket {
        private boolean closed = false;

        @Override public void bind(java.net.SocketAddress endpoint) throws IOException {}
        @Override public void bind(java.net.SocketAddress endpoint, int backlog) throws IOException {}
        @Override public void close() throws IOException { closed = true; }
        @Override public java.net.SocketAddress getLocalSocketAddress() { return null; }
        @Override public int getLocalPort() { return 0; }
        @Override public java.net.InetAddress getInetAddress() { return null; }
        @Override public java.net.Socket accept() throws IOException { return null; }
        @Override public void setSoTimeout(int timeout) throws IOException {}
        @Override public int getSoTimeout() throws IOException { return 0; }
        @Override public void setReuseAddress(boolean on) throws IOException {}
        @Override public boolean getReuseAddress() throws IOException { return false; }
        @Override public String[] getSupportedCipherSuites() { return new String[0]; }
        @Override public String[] getEnabledCipherSuites() { return new String[0]; }
        @Override public void setEnabledCipherSuites(String[] suites) {}
        @Override public String[] getSupportedProtocols() { return new String[0]; }
        @Override public String[] getEnabledProtocols() { return new String[0]; }
        @Override public void setEnabledProtocols(String[] protocols) {}
        @Override public void setNeedClientAuth(boolean need) {}
        @Override public boolean getNeedClientAuth() { return false; }
        @Override public void setWantClientAuth(boolean want) {}
        @Override public boolean getWantClientAuth() { return false; }
        @Override public void setUseClientMode(boolean mode) {}
        @Override public boolean getUseClientMode() { return false; }
        @Override public void setEnableSessionCreation(boolean flag) {}
        @Override public boolean getEnableSessionCreation() { return false; }
    }

    /**
     * Test double for {@link SSLServerSocketFactory} that records the arguments
     * it receives and returns a fresh {@link DummySSLServerSocket} each time.
     */
    private static class DummyDelegateFactory extends SSLServerSocketFactory {

        private int lastPort = -1;
        private int lastBacklog = -1;
        private InetAddress lastAddress = null;
        private boolean throwOnCreate = false;

        @Override
        public ServerSocket createServerSocket(int port) throws IOException {
            if (throwOnCreate) {
                throw new IOException("forced failure");
            }
            lastPort = port;
            return new DummySSLServerSocket();
        }

        @Override
        public ServerSocket createServerSocket(int port, int backlog) throws IOException {
            if (throwOnCreate) {
                throw new IOException("forced failure");
            }
            lastPort = port;
            lastBacklog = backlog;
            return new DummySSLServerSocket();
        }

        @Override
        public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress) throws IOException {
            if (throwOnCreate) {
                throw new IOException("forced failure");
            }
            lastPort = port;
            lastBacklog = backlog;
            lastAddress = ifAddress;
            return new DummySSLServerSocket();
        }
    }

    /**
     * Test double for {@link SSLParametersConfiguration} that records whether
     * {@code configure} has been invoked and with which socket.
     */
    private static class DummyParametersConfiguration extends SSLParametersConfiguration {
        private boolean configureCalled = false;
        private SSLConfigurable configuredSocket = null;

        @Override
        public void configure(SSLConfigurable socket) {
            configureCalled = true;
            configuredSocket = socket;
        }
    }

    // -----------------------------------------------------------------------
    //  Public method list (extracted from ConfigurableSSLServerSocketFactory)
    // -----------------------------------------------------------------------
    // public ConfigurableSSLServerSocketFactory(SSLParametersConfiguration parameters,
    //                                          SSLServerSocketFactory delegate)
    // public ServerSocket createServerSocket(int port) throws IOException
    // public ServerSocket createServerSocket(int port, int backlog) throws IOException
    // public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress) throws IOException

    // -----------------------------------------------------------------------
    //  Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testCreateServerSocket_portOnly() throws Exception {
        DummyDelegateFactory delegate = new DummyDelegateFactory();
        DummyParametersConfiguration params = new DummyParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(params, delegate);

        ServerSocket ss = factory.createServerSocket(0);
        assertThat(ss, instanceOf(SSLServerSocket.class));
        assertTrue("configure should have been called", params.configureCalled);
        assertSame("Returned socket should be the one produced by delegate",
                ss, ((SSLConfigurableServerSocket) params.configuredSocket).getSSLServerSocket());
        assertEquals(0, delegate.lastPort);
    }

    @Test
    public void testCreateServerSocket_portAndBacklog() throws Exception {
        DummyDelegateFactory delegate = new DummyDelegateFactory();
        DummyParametersConfiguration params = new DummyParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(params, delegate);

        ServerSocket ss = factory.createServerSocket(1234, 50);
        assertThat(ss, instanceOf(SSLServerSocket.class));
        assertTrue(params.configureCalled);
        assertSame(ss, ((SSLConfigurableServerSocket) params.configuredSocket).getSSLServerSocket());
        assertEquals(1234, delegate.lastPort);
        assertEquals(50, delegate.lastBacklog);
    }

    @Test
    public void testCreateServerSocket_portBacklogAndAddress() throws Exception {
        DummyDelegateFactory delegate = new DummyDelegateFactory();
        DummyParametersConfiguration params = new DummyParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(params, delegate);

        InetAddress addr = InetAddress.getByName("127.0.0.1");
        ServerSocket ss = factory.createServerSocket(4321, 10, addr);
        assertThat(ss, instanceOf(SSLServerSocket.class));
        assertTrue(params.configureCalled);
        assertSame(ss, ((SSLConfigurableServerSocket) params.configuredSocket).getSSLServerSocket());
        assertEquals(4321, delegate.lastPort);
        assertEquals(10, delegate.lastBacklog);
        assertEquals(addr, delegate.lastAddress);
    }

    // -----------------------------------------------------------------------
    //  Edge‑case / exception handling tests
    // -----------------------------------------------------------------------

    @Test(expected = IOException.class)
    public void testCreateServerSocket_portOnly_propagatesException() throws Exception {
        DummyDelegateFactory delegate = new DummyDelegateFactory();
        delegate.throwOnCreate = true;
        DummyParametersConfiguration params = new DummyParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(params, delegate);

        factory.createServerSocket(0); // should throw IOException
    }

    @Test(expected = IOException.class)
    public void testCreateServerSocket_portBacklog_propagatesException() throws Exception {
        DummyDelegateFactory delegate = new DummyDelegateFactory();
        delegate.throwOnCreate = true;
        DummyParametersConfiguration params = new DummyParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(params, delegate);

        factory.createServerSocket(1, 1);
    }

    @Test(expected = IOException.class)
    public void testCreateServerSocket_portBacklogAddress_propagatesException() throws Exception {
        DummyDelegateFactory delegate = new DummyDelegateFactory();
        delegate.throwOnCreate = true;
        DummyParametersConfiguration params = new DummyParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(params, delegate);

        factory.createServerSocket(1, 1, InetAddress.getByName("127.0.0.1"));
    }

    @Test
    public void testCreateServerSocket_nullInetAddress() throws Exception {
        DummyDelegateFactory delegate = new DummyDelegateFactory();
        DummyParametersConfiguration params = new DummyParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(params, delegate);

        ServerSocket ss = factory.createServerSocket(5555, 0, null);
        assertThat(ss, instanceOf(SSLServerSocket.class));
        assertTrue(params.configureCalled);
        assertSame(ss, ((SSLConfigurableServerSocket) params.configuredSocket).getSSLServerSocket());
        assertNull(delegate.lastAddress);
    }

    @Test
    public void testCreateServerSocket_negativeBacklog() throws Exception {
        DummyDelegateFactory delegate = new DummyDelegateFactory();
        DummyParametersConfiguration params = new DummyParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(params, delegate);

        // The delegate we built does not validate backlog, so the call should succeed.
        ServerSocket ss = factory.createServerSocket(9999, -1);
        assertThat(ss, instanceOf(SSLServerSocket.class));
        assertTrue(params.configureCalled);
        assertEquals(-1, delegate.lastBacklog);
    }
}
