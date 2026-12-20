package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/**
 * Unit tests for {@link ConfigurableSSLSocketFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public {@code createSocket} overloads with normal parameters.</li>
 *   <li>Edge‑case handling such as unknown host names.</li>
 *   <li>Propagation of {@link IOException} thrown by the delegate factory.</li>
 * </ul>
 */
public class ConfigurableSSLSocketFactoryTest {

    /** Simple {@link SSLSocket} implementation that does not perform any network I/O. */
    private static class SimpleSSLSocket extends SSLSocket {
        @Override public String[] getSupportedCipherSuites() { return new String[0]; }
        @Override public String[] getEnabledCipherSuites() { return new String[0]; }
        @Override public void setEnabledCipherSuites(String[] suites) {}
        @Override public String[] getSupportedProtocols() { return new String[0]; }
        @Override public String[] getEnabledProtocols() { return new String[0]; }
        @Override public void setEnabledProtocols(String[] protocols) {}
        @Override public void startHandshake() throws IOException {}
        @Override public void setUseClientMode(boolean mode) {}
        @Override public boolean getUseClientMode() { return true; }
        @Override public void setNeedClientAuth(boolean need) {}
        @Override public void setWantClientAuth(boolean want) {}
        @Override public boolean getNeedClientAuth() { return false; }
        @Override public boolean getWantClientAuth() { return false; }
        @Override public void setEnableSessionCreation(boolean flag) {}
        @Override public boolean getEnableSessionCreation() { return true; }
        @Override public java.security.cert.Certificate[] getPeerCertificates() throws SSLPeerUnverifiedException { return new java.security.cert.Certificate[0]; }
        @Override public java.security.cert.X509Certificate[] getPeerCertificateChain() throws SSLPeerUnverifiedException { return new java.security.cert.X509Certificate[0]; }
        @Override public String getCipherSuite() { return ""; }
        @Override public java.security.cert.Certificate[] getLocalCertificates() { return new java.security.cert.Certificate[0]; }
        @Override public java.security.Principal getPeerPrincipal() throws SSLPeerUnverifiedException { return null; }
        @Override public java.security.Principal getLocalPrincipal() { return null; }
        @Override public java.net.SocketAddress getRemoteSocketAddress() { return null; }
        @Override public java.net.SocketAddress getLocalSocketAddress() { return null; }
        @Override public java.io.InputStream getInputStream() { return new ByteArrayInputStream(new byte[0]); }
        @Override public java.io.OutputStream getOutputStream() { return new ByteArrayOutputStream(); }
        @Override public void addHandshakeCompletedListener(javax.net.ssl.HandshakeCompletedListener listener) {}
        @Override public void removeHandshakeCompletedListener(javax.net.ssl.HandshakeCompletedListener listener) {}
        @Override public javax.net.ssl.HandshakeCompletedListener[] getHandshakeCompletedListeners() { return new javax.net.ssl.HandshakeCompletedListener[0]; }
        // All other abstract methods are given default (no‑op) implementations.
    }

    /** {@link SSLSocketFactory} that always returns a {@link SimpleSSLSocket}. */
    private static class SimpleSSLSocketFactory extends SSLSocketFactory {
        @Override public String[] getDefaultCipherSuites() { return new String[0]; }
        @Override public String[] getSupportedCipherSuites() { return new String[0]; }
        @Override public SSLSocket createSocket() throws IOException { return new SimpleSSLSocket(); }
        @Override public SSLSocket createSocket(String host, int port) throws IOException { return new SimpleSSLSocket(); }
        @Override public SSLSocket createSocket(String host, int port, InetAddress localHost, int localPort) throws IOException { return new SimpleSSLSocket(); }
        @Override public SSLSocket createSocket(InetAddress host, int port) throws IOException { return new SimpleSSLSocket(); }
        @Override public SSLSocket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort) throws IOException { return new SimpleSSLSocket(); }
    }

    /** {@link SSLSocketFactory} that throws {@link IOException} from every create method. */
    private static class ThrowingSSLSocketFactory extends SSLSocketFactory {
        private IOException ex = new IOException("forced exception from delegate");
        @Override public String[] getDefaultCipherSuites() { return new String[0]; }
        @Override public String[] getSupportedCipherSuites() { return new String[0]; }
        @Override public SSLSocket createSocket() throws IOException { throw ex; }
        @Override public SSLSocket createSocket(String host, int port) throws IOException { throw ex; }
        @Override public SSLSocket createSocket(String host, int port, InetAddress localHost, int localPort) throws IOException { throw ex; }
        @Override public SSLSocket createSocket(InetAddress host, int port) throws IOException { throw ex; }
        @Override public SSLSocket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort) throws IOException { throw ex; }
    }

    /**
     * Lists the public API of {@link ConfigurableSSLSocketFactory}.
     *
     * <pre>
     * public ConfigurableSSLSocketFactory(SSLParametersConfiguration parameters,
     *                                      SSLSocketFactory delegate)
     * public Socket createSocket(InetAddress address, int port,
     *                            InetAddress localAddress, int localPort) throws IOException
     * public Socket createSocket(InetAddress host, int port) throws IOException
     * public Socket createSocket(String host, int port,
     *                            InetAddress localHost, int localPort) throws IOException, UnknownHostException
     * public Socket createSocket(String host, int port) throws IOException, UnknownHostException
     * </pre>
     */

    /** Helper to build a factory with default (no‑op) configuration. */
    private ConfigurableSSLSocketFactory newFactory(SSLSocketFactory delegate) {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        // No special configuration – we just need a valid instance.
        return new ConfigurableSSLSocketFactory(cfg, delegate);
    }

    // -------------------------------------------------------------------------
    // Normal operation tests – each overload should return a non‑null SSLSocket.
    // -------------------------------------------------------------------------

    @Test
    public void testCreateSocket_InetAddressFull() throws Exception {
        ConfigurableSSLSocketFactory factory = newFactory(new SimpleSSLSocketFactory());
        InetAddress remote = InetAddress.getByName("127.0.0.1");
        InetAddress local = InetAddress.getByName("127.0.0.1");
        Socket socket = factory.createSocket(remote, 12345, local, 0);
        assertNotNull(socket);
        assertTrue(socket instanceof SSLSocket);
    }

    @Test
    public void testCreateSocket_InetAddressSimple() throws Exception {
        ConfigurableSSLSocketFactory factory = newFactory(new SimpleSSLSocketFactory());
        InetAddress remote = InetAddress.getByName("127.0.0.1");
        Socket socket = factory.createSocket(remote, 12345);
        assertNotNull(socket);
        assertTrue(socket instanceof SSLSocket);
    }

    @Test
    public void testCreateSocket_HostStringFull() throws Exception {
        ConfigurableSSLSocketFactory factory = newFactory(new SimpleSSLSocketFactory());
        InetAddress local = InetAddress.getByName("127.0.0.1");
        Socket socket = factory.createSocket("localhost", 12345, local, 0);
        assertNotNull(socket);
        assertTrue(socket instanceof SSLSocket);
    }

    @Test
    public void testCreateSocket_HostStringSimple() throws Exception {
        ConfigurableSSLSocketFactory factory = newFactory(new SimpleSSLSocketFactory());
        Socket socket = factory.createSocket("localhost", 12345);
        assertNotNull(socket);
        assertTrue(socket instanceof SSLSocket);
    }

    // -------------------------------------------------------------------------
    // Edge‑case / exception handling tests
    // -------------------------------------------------------------------------

    @Test(expected = UnknownHostException.class)
    public void testCreateSocket_UnknownHost() throws Exception {
        ConfigurableSSLSocketFactory factory = newFactory(new SimpleSSLSocketFactory());
        // This host name does not resolve.
        factory.createSocket("nonexistent.invalid.host", 12345);
    }

    @Test
    public void testCreateSocket_DelegateThrowsIOException() {
        ConfigurableSSLSocketFactory factory = newFactory(new ThrowingSSLSocketFactory());
        InetAddress addr = InetAddress.getLoopbackAddress();

        try {
            factory.createSocket(addr, 12345);
            fail("Expected IOException to be propagated from delegate");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("forced exception"));
        }

        try {
            factory.createSocket("localhost", 12345);
            fail("Expected IOException to be propagated from delegate");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("forced exception"));
        }
    }

    @Test
    public void testConstructor_NullParameters() {
        try {
            new ConfigurableSSLSocketFactory(null, new SimpleSSLSocketFactory());
            fail("Expected NullPointerException when parameters is null");
        } catch (NullPointerException expected) {
            // expected – the class does not guard against null, but the test documents the behaviour.
        }

        try {
            new ConfigurableSSLSocketFactory(new SSLParametersConfiguration(), null);
            fail("Expected NullPointerException when delegate is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
