package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.Before;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConfigurableSSLSocketFactory}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>All public {@code createSocket} overloads (basic happy‑path usage).</li>
 *   <li>Verification that the supplied {@link SSLParametersConfiguration}
 *       is invoked exactly once for each newly created socket.</li>
 *   <li>Edge‑case handling such as {@code null} arguments, illegal ports,
 *       and {@link UnknownHostException} propagation.</li>
 * </ul>
 *
 * <p>Only classes that appear in the supplied source code or in the
 * documented API are used.  No external mocking frameworks are employed;
 * instead lightweight concrete test doubles are provided for
 * {@link SSLSocketFactory} and {@link SSLParametersConfiguration}.
 */
public class ConfigurableSSLSocketFactoryTest {

    private static final int VALID_PORT = 12345;
    private static final int INVALID_PORT = -1;

    private DummySSLSocketFactory dummyDelegate;
    private RecordingSSLParametersConfiguration recordingConfig;
    private ConfigurableSSLSocketFactory factory;

    @Before
    public void setUp() {
        dummyDelegate = new DummySSLSocketFactory();
        recordingConfig = new RecordingSSLParametersConfiguration();
        factory = new ConfigurableSSLSocketFactory(recordingConfig, dummyDelegate);
    }

    /* -------------------------------------------------------------
     *  Happy‑path tests – each overload should return a DummySSLSocket
     *  and must cause the configuration object to be called once.
     * ------------------------------------------------------------- */

    @Test
    public void testCreateSocket_InetAddressFull() throws IOException {
        InetAddress remote = InetAddress.getByName("127.0.0.1");
        InetAddress local = InetAddress.getByName("127.0.0.1");

        Socket socket = factory.createSocket(remote, VALID_PORT, local, VALID_PORT);
        assertTrue("Returned socket should be a DummySSLSocket", socket instanceof DummySSLSocket);
        assertSame("Configuration should receive the exact socket instance",
                socket, recordingConfig.getLastConfiguredSocket());
        assertEquals("Configuration must be called exactly once",
                1, recordingConfig.getConfigureCallCount());
    }

    @Test
    public void testCreateSocket_InetAddressSimple() throws IOException {
        InetAddress remote = InetAddress.getByName("127.0.0.1");

        Socket socket = factory.createSocket(remote, VALID_PORT);
        assertTrue(socket instanceof DummySSLSocket);
        assertSame(socket, recordingConfig.getLastConfiguredSocket());
        assertEquals(1, recordingConfig.getConfigureCallCount());
    }

    @Test
    public void testCreateSocket_HostStringFull() throws IOException, UnknownHostException {
        String host = "localhost";
        InetAddress local = InetAddress.getByName("127.0.0.1");

        Socket socket = factory.createSocket(host, VALID_PORT, local, VALID_PORT);
        assertTrue(socket instanceof DummySSLSocket);
        assertSame(socket, recordingConfig.getLastConfiguredSocket());
        assertEquals(1, recordingConfig.getConfigureCallCount());
    }

    @Test
    public void testCreateSocket_HostStringSimple() throws IOException, UnknownHostException {
        String host = "localhost";

        Socket socket = factory.createSocket(host, VALID_PORT);
        assertTrue(socket instanceof DummySSLSocket);
        assertSame(socket, recordingConfig.getLastConfiguredSocket());
        assertEquals(1, recordingConfig.getConfigureCallCount());
    }

    /* -------------------------------------------------------------
     *  Edge‑case / exception tests
     * ------------------------------------------------------------- */

    @Test(expected = UnknownHostException.class)
    public void testCreateSocket_HostStringUnknownHost() throws IOException, UnknownHostException {
        factory.createSocket("unknown.host", VALID_PORT);
    }

    @Test(expected = NullPointerException.class)
    public void testCreateSocket_NullInetAddress() throws IOException {
        factory.createSocket((InetAddress) null, VALID_PORT);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateSocket_InvalidPort() throws IOException {
        InetAddress remote = InetAddress.getByName("127.0.0.1");
        factory.createSocket(remote, INVALID_PORT);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateSocket_InvalidPortFull() throws IOException {
        InetAddress remote = InetAddress.getByName("127.0.0.1");
        InetAddress local = InetAddress.getByName("127.0.0.1");
        factory.createSocket(remote, INVALID_PORT, local, VALID_PORT);
    }

    /* -------------------------------------------------------------
     *  Helper test doubles
     * ------------------------------------------------------------- */

    /**
     * Minimal concrete {@link SSLSocket} implementation used solely for
     * verification that the factory returns the socket created by the delegate.
     */
    private static class DummySSLSocket extends SSLSocket {
        // All abstract methods are stubbed; they are never exercised by the
        // ConfigurableSSLSocketFactory tests.

        @Override public String[] getSupportedCipherSuites() { return new String[0]; }
        @Override public String[] getEnabledCipherSuites() { return new String[0]; }
        @Override public void setEnabledCipherSuites(String[] suites) {}
        @Override public String[] getSupportedProtocols() { return new String[0]; }
        @Override public String[] getEnabledProtocols() { return new String[0]; }
        @Override public void setEnabledProtocols(String[] protocols) {}
        @Override public SSLParameters getSSLParameters() { return new SSLParameters(); }
        @Override public void setSSLParameters(SSLParameters params) {}
        @Override public void startHandshake() throws IOException {}
        @Override public void setUseClientMode(boolean mode) {}
        @Override public boolean getUseClientMode() { return true; }
        @Override public void setNeedClientAuth(boolean need) {}
        @Override public boolean getNeedClientAuth() { return false; }
        @Override public void setWantClientAuth(boolean want) {}
        @Override public boolean getWantClientAuth() { return false; }
        @Override public void setEnableSessionCreation(boolean flag) {}
        @Override public boolean getEnableSessionCreation() { return true; }
        // The remaining abstract methods are from java.net.Socket – provide trivial stubs.
        @Override public void bind(java.net.SocketAddress bindpoint) throws IOException {}
        @Override public synchronized void close() throws IOException {}
        @Override public void connect(java.net.SocketAddress endpoint) throws IOException {}
        @Override public void connect(java.net.SocketAddress endpoint, int timeout) throws IOException {}
        @Override public java.net.SocketChannel getChannel() { return null; }
        @Override public java.io.InputStream getInputStream() throws IOException { return null; }
        @Override public java.io.OutputStream getOutputStream() throws IOException { return null; }
        @Override public java.net.InetAddress getInetAddress() { return null; }
        @Override public java.net.InetAddress getLocalAddress() { return null; }
        @Override public int getPort() { return 0; }
        @Override public int getLocalPort() { return 0; }
        @Override public java.net.SocketAddress getRemoteSocketAddress() { return null; }
        @Override public java.net.SocketAddress getLocalSocketAddress() { return null; }
        @Override public java.nio.channels.SocketChannel getChannel() { return null; }
        @Override public java.util.Set<java.net.SocketOption<?>> supportedOptions() { return Collections.emptySet(); }
        @Override public <T> T getOption(java.net.SocketOption<T> name) throws IOException { return null; }
        @Override public <T> java.net.Socket setOption(java.net.SocketOption<T> name, T value) throws IOException { return this; }
        @Override public java.net.SocketAddress getRemoteSocketAddress() { return null; }
        @Override public java.net.SocketAddress getLocalSocketAddress() { return null; }
        @Override public void shutdownInput() throws IOException {}
        @Override public void shutdownOutput() throws IOException {}
        @Override public java.net.Socket getSocket() { return this; }
        @Override public java.lang.String toString() { return "DummySSLSocket"; }
    }

    /**
     * Simple {@link SSLSocketFactory} that always returns a {@link DummySSLSocket}.
     * It also validates the supplied port numbers and can be forced to throw
     * {@link UnknownHostException} for a specific host name.
     */
    private static class DummySSLSocketFactory extends SSLSocketFactory {

        @Override
        public String[] getDefaultCipherSuites() { return new String[0]; }

        @Override
        public String[] getSupportedCipherSuites() { return new String[0]; }

        private void validatePort(int port) {
            if (port < 0 || port > 65535) {
                throw new IllegalArgumentException("Port out of range: " + port);
            }
        }

        private void maybeThrowUnknownHost(String host) throws UnknownHostException {
            if ("unknown.host".equals(host)) {
                throw new UnknownHostException("Simulated unknown host");
            }
        }

        @Override
        public Socket createSocket() throws IOException {
            return new DummySSLSocket();
        }

        @Override
        public Socket createSocket(String host, int port) throws IOException, UnknownHostException {
            maybeThrowUnknownHost(host);
            validatePort(port);
            return new DummySSLSocket();
        }

        @Override
        public Socket createSocket(String host, int port, InetAddress localHost, int localPort)
                throws IOException, UnknownHostException {
            maybeThrowUnknownHost(host);
            validatePort(port);
            validatePort(localPort);
            return new DummySSLSocket();
        }

        @Override
        public Socket createSocket(InetAddress host, int port) throws IOException {
            validatePort(port);
            return new DummySSLSocket();
        }

        @Override
        public Socket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort)
                throws IOException {
            validatePort(port);
            validatePort(localPort);
            return new DummySSLSocket();
        }
    }

    /**
     * Subclass of {@link SSLParametersConfiguration} that records whether
     * {@link #configure(SSLConfigurable)} has been called and which socket was
     * supplied.
     */
    private static class RecordingSSLParametersConfiguration extends SSLParametersConfiguration {
        private int configureCallCount = 0;
        private SSLConfigurable lastSocket = null;

        @Override
        public void configure(SSLConfigurable socket) {
            configureCallCount++;
            lastSocket = socket;
        }

        public int getConfigureCallCount() {
            return configureCallCount;
        }

        public SSLConfigurable getLastConfiguredSocket() {
            return lastSocket;
        }
    }
}
