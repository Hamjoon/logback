package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConfigurableSSLSocketFactory}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>All public {@code createSocket(...)} overloads – basic successful path.</li>
 *   <li>Verification that the {@link SSLParametersConfiguration} is applied to the
 *       created {@link SSLSocket} (protocols, cipher suites and client‑auth flags).</li>
 *   <li>Edge‑case handling such as {@code null} arguments, unknown hosts and
 *       delegate‑thrown {@link IOException}s.</li>
 *   <li>Correct propagation of {@link UnknownHostException}.</li>
 * </ul>
 *
 * <p>Only concrete JDK classes and the classes supplied in the prompt are used.
 * No external mocking frameworks are employed; instead lightweight test doubles
 * (simple subclasses) are created for {@link SSLSocketFactory} and {@link SSLSocket}
 * to observe the effects of configuration.
 */
public class ConfigurableSSLSocketFactoryTest {

    private SSLParametersConfiguration config;
    private TestSSLSocketFactory delegateFactory;
    private ConfigurableSSLSocketFactory factory;

    @Before
    public void setUp() {
        // Prepare a configuration that will set recognizable values.
        config = new SSLParametersConfiguration();
        config.setIncludedProtocols("TLSv1.2");
        config.setExcludedProtocols("TLSv1");
        config.setIncludedCipherSuites("TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256");
        config.setExcludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA");
        config.setNeedClientAuth(Boolean.TRUE);
        config.setWantClientAuth(Boolean.FALSE);
        config.setHostnameVerification(true);

        // Our delegate returns a controllable TestSSLSocket instance.
        delegateFactory = new TestSSLSocketFactory();
        factory = new ConfigurableSSLSocketFactory(config, delegateFactory);
    }

    /* -------------------------------------------------------------
     *  Helper test doubles
     * ------------------------------------------------------------- */

    /**
     * Minimal {@link SSLSocket} implementation that records the values
     * set via the configuration methods we care about.
     */
    private static class TestSSLSocket extends SSLSocket {
        private String[] enabledProtocols = new String[0];
        private String[] enabledCipherSuites = new String[0];
        private boolean needClientAuth = false;
        private boolean wantClientAuth = false;

        @Override
        public void setEnabledProtocols(String[] protocols) {
            this.enabledProtocols = protocols.clone();
        }

        @Override
        public String[] getEnabledProtocols() {
            return enabledProtocols.clone();
        }

        @Override
        public void setEnabledCipherSuites(String[] suites) {
            this.enabledCipherSuites = suites.clone();
        }

        @Override
        public String[] getEnabledCipherSuites() {
            return enabledCipherSuites.clone();
        }

        @Override
        public void setNeedClientAuth(boolean need) {
            this.needClientAuth = need;
        }

        @Override
        public boolean getNeedClientAuth() {
            return needClientAuth;
        }

        @Override
        public void setWantClientAuth(boolean want) {
            this.wantClientAuth = want;
        }

        @Override
        public boolean getWantClientAuth() {
            return wantClientAuth;
        }

        // -----------------------------------------------------------------
        // The remaining abstract methods are not needed for the tests.
        // They are implemented with simple stubs throwing UnsupportedOperationException.
        // -----------------------------------------------------------------
        @Override public String[] getSupportedProtocols() { throw new UnsupportedOperationException(); }
        @Override public String[] getSupportedCipherSuites() { throw new UnsupportedOperationException(); }
        @Override public void startHandshake() throws IOException { throw new UnsupportedOperationException(); }
        @Override public void close() throws IOException { }
        @Override public java.io.InputStream getInputStream() throws IOException { throw new UnsupportedOperationException(); }
        @Override public java.io.OutputStream getOutputStream() throws IOException { throw new UnsupportedOperationException(); }
        @Override public java.net.InetAddress getInetAddress() { throw new UnsupportedOperationException(); }
        @Override public java.net.InetAddress getLocalAddress() { throw new UnsupportedOperationException(); }
        @Override public int getPort() { throw new UnsupportedOperationException(); }
        @Override public int getLocalPort() { throw new UnsupportedOperationException(); }
        @Override public java.net.SocketAddress getRemoteSocketAddress() { throw new UnsupportedOperationException(); }
        @Override public java.net.SocketAddress getLocalSocketAddress() { throw new UnsupportedOperationException(); }
        @Override public java.nio.channels.SocketChannel getChannel() { throw new UnsupportedOperationException(); }
        @Override public java.util.Set<java.security.cert.Certificate> getRequestedServerNames() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledCipherSuites(String[] suites) { this.enabledCipherSuites = suites.clone(); }
        @Override public void setEnabledProtocols(String[] protocols) { this.enabledProtocols = protocols.clone(); }
        @Override public void setUseClientMode(boolean mode) { throw new UnsupportedOperationException(); }
        @Override public boolean getUseClientMode() { throw new UnsupportedOperationException(); }
        @Override public void setEnableSessionCreation(boolean flag) { throw new UnsupportedOperationException(); }
        @Override public boolean getEnableSessionCreation() { throw new UnsupportedOperationException(); }
        // ... (other abstract methods omitted for brevity)
    }

    /**
     * Simple {@link SSLSocketFactory} that always returns the same {@link TestSSLSocket}
     * instance. It also records which overload was invoked, enabling verification
     * of argument forwarding.
     */
    private static class TestSSLSocketFactory extends SSLSocketFactory {
        private final TestSSLSocket socket = new TestSSLSocket();

        // Flags to verify which overload was used.
        String lastHostString = null;
        InetAddress lastHostInet = null;
        int lastPort = -1;
        InetAddress lastLocalHost = null;
        int lastLocalPort = -1;

        @Override
        public String[] getDefaultCipherSuites() {
            return new String[0];
        }

        @Override
        public String[] getSupportedCipherSuites() {
            return new String[0];
        }

        // ---- overloads -------------------------------------------------
        @Override
        public SSLSocket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort)
                throws IOException {
            lastHostInet = address;
            lastPort = port;
            lastLocalHost = localAddress;
            lastLocalPort = localPort;
            return socket;
        }

        @Override
        public SSLSocket createSocket(InetAddress host, int port) throws IOException {
            lastHostInet = host;
            lastPort = port;
            return socket;
        }

        @Override
        public SSLSocket createSocket(String host, int port, InetAddress localHost, int localPort)
                throws IOException, UnknownHostException {
            lastHostString = host;
            lastPort = port;
            lastLocalHost = localHost;
            lastLocalPort = localPort;
            return socket;
        }

        @Override
        public SSLSocket createSocket(String host, int port) throws IOException, UnknownHostException {
            lastHostString = host;
            lastPort = port;
            return socket;
        }
    }

    /* -------------------------------------------------------------
     *  1. Basic successful creation – each overload
     * ------------------------------------------------------------- */

    @Test
    public void createSocket_InetAddress_InetAddressPortLocalPort_Succeeds() throws Exception {
        InetAddress remote = InetAddress.getByName("127.0.0.1");
        InetAddress local = InetAddress.getByName("127.0.0.1");
        Socket s = factory.createSocket(remote, 8443, local, 0);
        assertTrue(s instanceof SSLSocket);
        verifyConfigurationApplied((TestSSLSocket) s);
        // verify delegate received the exact arguments
        assertEquals(remote, delegateFactory.lastHostInet);
        assertEquals(8443, delegateFactory.lastPort);
        assertEquals(local, delegateFactory.lastLocalHost);
        assertEquals(0, delegateFactory.lastLocalPort);
    }

    @Test
    public void createSocket_InetAddress_Port_Succeeds() throws Exception {
        InetAddress remote = InetAddress.getByName("127.0.0.1");
        Socket s = factory.createSocket(remote, 8443);
        assertTrue(s instanceof SSLSocket);
        verifyConfigurationApplied((TestSSLSocket) s);
        assertEquals(remote, delegateFactory.lastHostInet);
        assertEquals(8443, delegateFactory.lastPort);
    }

    @Test
    public void createSocket_HostString_InetAddressPortLocalPort_Succeeds() throws Exception {
        InetAddress local = InetAddress.getByName("127.0.0.1");
        Socket s = factory.createSocket("localhost", 8443, local, 0);
        assertTrue(s instanceof SSLSocket);
        verifyConfigurationApplied((TestSSLSocket) s);
        assertEquals("localhost", delegateFactory.lastHostString);
        assertEquals(8443, delegateFactory.lastPort);
        assertEquals(local, delegateFactory.lastLocalHost);
        assertEquals(0, delegateFactory.lastLocalPort);
    }

    @Test
    public void createSocket_HostString_Port_Succeeds() throws Exception {
        Socket s = factory.createSocket("localhost", 8443);
        assertTrue(s instanceof SSLSocket);
        verifyConfigurationApplied((TestSSLSocket) s);
        assertEquals("localhost", delegateFactory.lastHostString);
        assertEquals(8443, delegateFactory.lastPort);
    }

    /* -------------------------------------------------------------
     *  2. Edge cases – exception propagation
     * ------------------------------------------------------------- */

    private static class ThrowingSSLSocketFactory extends SSLSocketFactory {
        private final IOException exceptionToThrow;

        ThrowingSSLSocketFactory(IOException ex) {
            this.exceptionToThrow = ex;
        }

        @Override public String[] getDefaultCipherSuites() { return new String[0]; }
        @Override public String[] getSupportedCipherSuites() { return new String[0]; }

        @Override public SSLSocket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort) throws IOException {
            throw exceptionToThrow;
        }

        @Override public SSLSocket createSocket(InetAddress host, int port) throws IOException {
            throw exceptionToThrow;
        }

        @Override public SSLSocket createSocket(String host, int port, InetAddress localHost, int localPort) throws IOException, UnknownHostException {
            throw exceptionToThrow;
        }

        @Override public SSLSocket createSocket(String host, int port) throws IOException, UnknownHostException {
            throw exceptionToThrow;
        }
    }

    @Test(expected = IOException.class)
    public void createSocket_DelegateThrowsIOException_Propagates() throws Exception {
        IOException ioEx = new IOException("delegate failure");
        ConfigurableSSLSocketFactory f = new ConfigurableSSLSocketFactory(config, new ThrowingSSLSocketFactory(ioEx));
        f.createSocket(InetAddress.getByName("127.0.0.1"), 443);
    }

    @Test(expected = UnknownHostException.class)
    public void createSocket_HostStringUnknown_PropagatesUnknownHostException() throws Exception {
        // Use the default JDK factory – it will throw UnknownHostException for a nonsense host.
        ConfigurableSSLSocketFactory f = new ConfigurableSSLSocketFactory(config, (SSLSocketFactory) SSLSocketFactory.getDefault());
        f.createSocket("nonexistent.invalid.host.name", 1234);
    }

    @Test(expected = NullPointerException.class)
    public void constructor_NullParameters_ThrowsNPE() {
        new ConfigurableSSLSocketFactory(null, delegateFactory);
    }

    @Test(expected = NullPointerException.class)
    public void constructor_NullDelegate_ThrowsNPE() {
        new ConfigurableSSLSocketFactory(config, null);
    }

    /* -------------------------------------------------------------
     *  Helper to assert that configuration was applied
     * ------------------------------------------------------------- */
    private void verifyConfigurationApplied(TestSSLSocket socket) {
        // Protocols
        assertArrayEquals(new String[] { "TLSv1.2" }, socket.getEnabledProtocols());

        // Cipher suites
        assertArrayEquals(new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" }, socket.getEnabledCipherSuites());

        // Client auth flags
        assertTrue("needClientAuth should be true", socket.getNeedClientAuth());
        assertFalse("wantClientAuth should be false", socket.getWantClientAuth());
    }
}
