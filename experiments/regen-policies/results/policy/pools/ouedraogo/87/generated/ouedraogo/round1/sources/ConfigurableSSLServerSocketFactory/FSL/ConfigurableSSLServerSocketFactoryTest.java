package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

/**
 * Unit tests for {@link ConfigurableSSLServerSocketFactory}.
 *
 * The tests use concrete test doubles (no Mockito) to verify that:
 * <ul>
 *   <li>The delegate {@link SSLServerSocketFactory} is invoked with the
 *       correct arguments.</li>
 *   <li>The {@link SSLParametersConfiguration} instance receives the
 *       created socket wrapped in an {@link SSLConfigurableServerSocket}.</li>
 *   <li>Any configuration performed by the {@code SSLParametersConfiguration}
 *       is actually applied to the underlying {@link SSLServerSocket}.</li>
 * </ul>
 */
public class ConfigurableSSLServerSocketFactoryTest {

    /**
     * A very small concrete {@link SSLServerSocket} implementation that records
     * the values set via the standard SSL socket setters.  Only the methods used
     * by {@link SSLParametersConfiguration} are implemented; the remaining
     * abstract methods are stubbed.
     */
    private static class TestSSLServerSocket extends SSLServerSocket {

        private boolean needClientAuth = false;
        private boolean wantClientAuth = false;
        private String[] enabledProtocols = new String[0];
        private String[] enabledCipherSuites = new String[0];
        private boolean useClientMode = false;
        private boolean enableSessionCreation = true;

        // -----------------------------------------------------------------
        // Constructor required by the abstract superclass.
        // -----------------------------------------------------------------
        protected TestSSLServerSocket() throws IOException {
            // No real socket is opened – this is a pure test double.
        }

        // -----------------------------------------------------------------
        // SSLServerSocket abstract methods – simple in‑memory implementations.
        // -----------------------------------------------------------------
        @Override
        public String[] getEnabledCipherSuites() {
            return enabledCipherSuites.clone();
        }

        @Override
        public void setEnabledCipherSuites(String[] suites) {
            this.enabledCipherSuites = suites.clone();
        }

        @Override
        public String[] getEnabledProtocols() {
            return enabledProtocols.clone();
        }

        @Override
        public void setEnabledProtocols(String[] protocols) {
            this.enabledProtocols = protocols.clone();
        }

        @Override
        public boolean getNeedClientAuth() {
            return needClientAuth;
        }

        @Override
        public void setNeedClientAuth(boolean need) {
            this.needClientAuth = need;
        }

        @Override
        public boolean getWantClientAuth() {
            return wantClientAuth;
        }

        @Override
        public void setWantClientAuth(boolean want) {
            this.wantClientAuth = want;
        }

        @Override
        public boolean getUseClientMode() {
            return useClientMode;
        }

        @Override
        public void setUseClientMode(boolean mode) {
            this.useClientMode = mode;
        }

        @Override
        public boolean getEnableSessionCreation() {
            return enableSessionCreation;
        }

        @Override
        public void setEnableSessionCreation(boolean flag) {
            this.enableSessionCreation = flag;
        }

        // The remaining abstract methods are not used by the code under test.
        @Override public void bind(java.net.InetAddress host, int port) throws IOException {}
        @Override public void bind(java.net.InetSocketAddress endpoint) throws IOException {}
        @Override public void bind(java.net.InetSocketAddress endpoint, int backlog) throws IOException {}
        @Override public java.net.InetAddress getInetAddress() { return null; }
        @Override public java.net.InetAddress getLocalAddress() { return null; }
        @Override public int getLocalPort() { return 0; }
        @Override public int getPort() { return 0; }
        @Override public java.net.SocketAddress getRemoteSocketAddress() { return null; }
        @Override public java.net.SocketAddress getLocalSocketAddress() { return null; }
        @Override public java.io.InputStream getInputStream() throws IOException { return null; }
        @Override public java.io.OutputStream getOutputStream() throws IOException { return null; }
        @Override public void setSoTimeout(int timeout) throws IOException {}
        @Override public int getSoTimeout() throws IOException { return 0; }
        @Override public void setReuseAddress(boolean on) throws SocketException {}
        @Override public boolean getReuseAddress() throws SocketException { return false; }
        @Override public void close() throws IOException {}
        @Override public boolean isClosed() { return false; }
        @Override public java.net.SocketChannel getChannel() { return null; }
        @Override public java.net.SocketAddress getRemoteSocketAddress() { return null; }
        @Override public void setPerformancePreferences(int connectionTime, int latency, int bandwidth) {}
        @Override public java.net.SocketAddress getRemoteSocketAddress() { return null; }
        @Override public java.util.Set<java.net.SocketOption<?>> supportedOptions() { return null; }
        @Override public <T> T getOption(java.net.SocketOption<T> name) throws IOException { return null; }
        @Override public <T> ServerSocket setOption(java.net.SocketOption<T> name, T value) throws IOException { return this; }
        @Override public java.net.SocketAddress getLocalSocketAddress() { return null; }
        @Override public java.net.SocketAddress getRemoteSocketAddress() { return null; }
        @Override public java.net.SocketAddress getLocalSocketAddress() { return null; }
        @Override public java.util.concurrent.Executor getExecutor() { return null; }
        @Override public void setExecutor(java.util.concurrent.Executor executor) {}
        @Override public SSLParameters getSSLParameters() { return null; }
        @Override public void setSSLParameters(SSLParameters params) {}
        @Override public String[] getSupportedCipherSuites() { return new String[0]; }
        @Override public String[] getSupportedProtocols() { return new String[0]; }
    }

    /**
     * A trivial {@link SSLServerSocketFactory} that creates {@link TestSSLServerSocket}
     * instances and records the arguments with which each overload was called.
     */
    private static class DummyDelegateFactory extends SSLServerSocketFactory {

        int lastPort = -1;
        int lastBacklog = -1;
        InetAddress lastAddress = null;

        @Override
        public ServerSocket createServerSocket(int port) throws IOException {
            this.lastPort = port;
            this.lastBacklog = -1;
            this.lastAddress = null;
            return new TestSSLServerSocket();
        }

        @Override
        public ServerSocket createServerSocket(int port, int backlog) throws IOException {
            this.lastPort = port;
            this.lastBacklog = backlog;
            this.lastAddress = null;
            return new TestSSLServerSocket();
        }

        @Override
        public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress) throws IOException {
            this.lastPort = port;
            this.lastBacklog = backlog;
            this.lastAddress = ifAddress;
            return new TestSSLServerSocket();
        }
    }

    /**
     * A concrete {@link SSLParametersConfiguration} that records whether its
     * {@code configure} method has been invoked and performs a simple
     * configuration on the supplied socket (sets {@code needClientAuth} to true).
     */
    private static class RecordingSSLParametersConfiguration extends SSLParametersConfiguration {
        boolean configureCalled = false;
        SSLConfigurable configuredSocket = null;

        @Override
        public void configure(SSLConfigurable socket) {
            configureCalled = true;
            configuredSocket = socket;
            // Apply a visible configuration that we can assert later.
            socket.setNeedClientAuth(true);
        }
    }

    // -----------------------------------------------------------------
    // Helper to unwrap the underlying TestSSLServerSocket from the
    // SSLConfigurableServerSocket that the factory creates.
    // -----------------------------------------------------------------
    private static TestSSLServerSocket unwrap(SSLConfigurable configurable) {
        // SSLConfigurableServerSocket simply delegates to the real socket.
        // The concrete implementation holds a protected field called "socket".
        // Because we cannot access it directly, we use reflection.
        try {
            java.lang.reflect.Field f = configurable.getClass().getDeclaredField("socket");
            f.setAccessible(true);
            return (TestSSLServerSocket) f.get(configurable);
        } catch (Exception e) {
            throw new AssertionError("Unable to unwrap underlying socket", e);
        }
    }

    @Test
    public void createServerSocket_portOnly_delegatesAndConfigures() throws Exception {
        DummyDelegateFactory delegate = new DummyDelegateFactory();
        RecordingSSLParametersConfiguration cfg = new RecordingSSLParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(cfg, delegate);

        int port = 12345;
        ServerSocket ss = factory.createServerSocket(port);

        // Verify delegate was called with the correct arguments.
        assertEquals(port, delegate.lastPort);
        assertEquals(-1, delegate.lastBacklog);
        assertNull(delegate.lastAddress);

        // Verify the returned socket is the same instance that the delegate created.
        assertTrue(ss instanceof TestSSLServerSocket);
        TestSSLServerSocket testSocket = (TestSSLServerSocket) ss;

        // Verify configure() was invoked.
        assertTrue("configure should have been called", cfg.configureCalled);
        assertNotNull("configured socket should not be null", cfg.configuredSocket);

        // Verify that the configuration performed by our RecordingSSLParametersConfiguration
        // actually affected the underlying socket.
        assertTrue("needClientAuth should be true after configuration", testSocket.getNeedClientAuth());
    }

    @Test
    public void createServerSocket_portAndBacklog_delegatesAndConfigures() throws Exception {
        DummyDelegateFactory delegate = new DummyDelegateFactory();
        RecordingSSLParametersConfiguration cfg = new RecordingSSLParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(cfg, delegate);

        int port = 23456;
        int backlog = 50;
        ServerSocket ss = factory.createServerSocket(port, backlog);

        // Verify delegate arguments.
        assertEquals(port, delegate.lastPort);
        assertEquals(backlog, delegate.lastBacklog);
        assertNull(delegate.lastAddress);

        assertTrue(ss instanceof TestSSLServerSocket);
        TestSSLServerSocket testSocket = (TestSSLServerSocket) ss;

        // Verify configuration.
        assertTrue(cfg.configureCalled);
        assertTrue(testSocket.getNeedClientAuth());
    }

    @Test
    public void createServerSocket_portBacklogAndAddress_delegatesAndConfigures() throws Exception {
        DummyDelegateFactory delegate = new DummyDelegateFactory();
        RecordingSSLParametersConfiguration cfg = new RecordingSSLParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(cfg, delegate);

        int port = 34567;
        int backlog = 100;
        InetAddress address = InetAddress.getByName("127.0.0.1");
        ServerSocket ss = factory.createServerSocket(port, backlog, address);

        // Verify delegate arguments.
        assertEquals(port, delegate.lastPort);
        assertEquals(backlog, delegate.lastBacklog);
        assertEquals(address, delegate.lastAddress);

        assertTrue(ss instanceof TestSSLServerSocket);
        TestSSLServerSocket testSocket = (TestSSLServerSocket) ss;

        // Verify configuration.
        assertTrue(cfg.configureCalled);
        assertTrue(testSocket.getNeedClientAuth());
    }

    @Test
    public void multipleInvocations_doNotShareStateBetweenCalls() throws Exception {
        DummyDelegateFactory delegate = new DummyDelegateFactory();
        RecordingSSLParametersConfiguration cfg = new RecordingSSLParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(cfg, delegate);

        // First call
        ServerSocket s1 = factory.createServerSocket(4000);
        assertTrue(cfg.configureCalled);
        TestSSLServerSocket socket1 = (TestSSLServerSocket) s1;
        assertTrue(socket1.getNeedClientAuth());

        // Reset flags
        cfg.configureCalled = false;
        cfg.configuredSocket = null;

        // Second call with different parameters
        ServerSocket s2 = factory.createServerSocket(4001, 10);
        assertTrue(cfg.configureCalled);
        TestSSLServerSocket socket2 = (TestSSLServerSocket) s2;
        assertTrue(socket2.getNeedClientAuth());

        // Ensure the two sockets are distinct objects.
        assertNotSame(socket1, socket2);
    }
}
