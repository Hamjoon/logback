package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link SSLConfigurableSocket}.
 *
 * <p>All tests use a simple concrete {@link SSLSocket} implementation that
 * records the values passed to the delegate methods.  This avoids the need
 * for a real TLS connection while still exercising the logic in
 * {@link SSLConfigurableSocket}.</p>
 */
public class SSLConfigurableSocketTest {

    /**
     * Minimal {@link SSLSocket} implementation that stores the values set by
     * {@link SSLConfigurableSocket}.  Only the methods required by the class
     * under test are overridden; all other abstract methods throw
     * {@link UnsupportedOperationException}.
     */
    private static class TestSSLSocket extends javax.net.ssl.SSLSocket {

        private String[] enabledProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        private final String[] supportedProtocols = new String[] { "TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3" };
        private String[] enabledCipherSuites = new String[] { "TLS_AES_128_GCM_SHA256" };
        private final String[] supportedCipherSuites = new String[] {
                "TLS_AES_128_GCM_SHA256",
                "TLS_AES_256_GCM_SHA384",
                "TLS_CHACHA20_POLY1305_SHA256"
        };
        private boolean needClientAuth = false;
        private boolean wantClientAuth = false;
        private SSLParameters sslParameters = new SSLParameters();

        // -----------------------------------------------------------------
        // Getters / Setters used by SSLConfigurableSocket
        // -----------------------------------------------------------------
        @Override
        public String[] getEnabledProtocols() {
            return enabledProtocols.clone();
        }

        @Override
        public void setEnabledProtocols(String[] protocols) {
            this.enabledProtocols = protocols == null ? null : protocols.clone();
        }

        @Override
        public String[] getSupportedProtocols() {
            return supportedProtocols.clone();
        }

        @Override
        public String[] getEnabledCipherSuites() {
            return enabledCipherSuites.clone();
        }

        @Override
        public void setEnabledCipherSuites(String[] suites) {
            this.enabledCipherSuites = suites == null ? null : suites.clone();
        }

        @Override
        public String[] getSupportedCipherSuites() {
            return supportedCipherSuites.clone();
        }

        @Override
        public void setNeedClientAuth(boolean state) {
            this.needClientAuth = state;
        }

        @Override
        public void setWantClientAuth(boolean state) {
            this.wantClientAuth = state;
        }

        @Override
        public SSLParameters getSSLParameters() {
            return sslParameters;
        }

        @Override
        public void setSSLParameters(SSLParameters params) {
            this.sslParameters = params;
        }

        // -----------------------------------------------------------------
        // Unused abstract methods – they are not exercised by the wrapper.
        // -----------------------------------------------------------------
        @Override public String[] getSupportedCipherSuites() { return supportedCipherSuites.clone(); }
        @Override public java.io.InputStream getInputStream() { throw new UnsupportedOperationException(); }
        @Override public java.io.OutputStream getOutputStream() { throw new UnsupportedOperationException(); }
        @Override public java.lang.String[] getSupportedCipherSuites() { return supportedCipherSuites.clone(); }
        @Override public java.lang.String[] getEnabledCipherSuites() { return enabledCipherSuites.clone(); }
        @Override public void startHandshake() throws java.io.IOException { throw new UnsupportedOperationException(); }
        @Override public java.security.cert.Certificate[] getPeerCertificates() throws javax.net.ssl.SSLPeerUnverifiedException { throw new UnsupportedOperationException(); }
        @Override public javax.security.auth.x500.X500Principal getPeerPrincipal() throws javax.net.ssl.SSLPeerUnverifiedException { throw new UnsupportedOperationException(); }
        @Override public javax.security.auth.x500.X500Principal getLocalPrincipal() { throw new UnsupportedOperationException(); }
        @Override public java.security.cert.Certificate[] getLocalCertificates() { throw new UnsupportedOperationException(); }
        @Override public java.security.SecureRandom getSecureRandom() { throw new UnsupportedOperationException(); }
        @Override public void setEnableSessionCreation(boolean flag) { throw new UnsupportedOperationException(); }
        @Override public boolean getEnableSessionCreation() { throw new UnsupportedOperationException(); }
        @Override public void setUseClientMode(boolean mode) { throw new UnsupportedOperationException(); }
        @Override public boolean getUseClientMode() { throw new UnsupportedOperationException(); }
        @Override public void setNeedClientAuth(boolean need) { this.needClientAuth = need; }
        @Override public boolean getNeedClientAuth() { return needClientAuth; }
        @Override public void setWantClientAuth(boolean want) { this.wantClientAuth = want; }
        @Override public boolean getWantClientAuth() { return wantClientAuth; }
        @Override public void setEnableSessionCreation(boolean flag) { throw new UnsupportedOperationException(); }
        @Override public boolean getEnableSessionCreation() { throw new UnsupportedOperationException(); }
        @Override public java.net.Socket getChannel() { throw new UnsupportedOperationException(); }
        @Override public java.nio.channels.SocketChannel getChannel() { throw new UnsupportedOperationException(); }
        @Override public void close() throws java.io.IOException { /* no‑op for test */ }
        @Override public void connect(java.net.SocketAddress endpoint) throws java.io.IOException { throw new UnsupportedOperationException(); }
        @Override public void connect(java.net.SocketAddress endpoint, int timeout) throws java.io.IOException { throw new UnsupportedOperationException(); }
        @Override public java.net.SocketAddress getRemoteSocketAddress() { throw new UnsupportedOperationException(); }
        @Override public java.net.SocketAddress getLocalSocketAddress() { throw new UnsupportedOperationException(); }
        @Override public java.net.InetAddress getInetAddress() { throw new UnsupportedOperationException(); }
        @Override public java.net.InetAddress getLocalAddress() { throw new UnsupportedOperationException(); }
        @Override public int getPort() { throw new UnsupportedOperationException(); }
        @Override public int getLocalPort() { throw new UnsupportedOperationException(); }
        @Override public java.io.InputStream getInputStream() throws java.io.IOException { throw new UnsupportedOperationException(); }
        @Override public java.io.OutputStream getOutputStream() throws java.io.IOException { throw new UnsupportedOperationException(); }
        @Override public java.net.SocketOptions getOption(int optID) throws java.net.SocketException { throw new UnsupportedOperationException(); }
        @Override public void setOption(int optID, java.net.SocketOptions value) throws java.net.SocketException { throw new UnsupportedOperationException(); }
        @Override public void setSoTimeout(int timeout) throws java.net.SocketException { throw new UnsupportedOperationException(); }
        @Override public int getSoTimeout() throws java.net.SocketException { throw new UnsupportedOperationException(); }
        @Override public void setSendBufferSize(int size) throws java.net.SocketException { throw new UnsupportedOperationException(); }
        @Override public int getSendBufferSize() throws java.net.SocketException { throw new UnsupportedOperationException(); }
        @Override public void setReceiveBufferSize(int size) throws java.net.SocketException { throw new UnsupportedOperationException(); }
        @Override public int getReceiveBufferSize() throws java.net.SocketException { throw new UnsupportedOperationException(); }
        @Override public void setKeepAlive(boolean on) throws java.net.SocketException { throw new UnsupportedOperationException(); }
        @Override public boolean getKeepAlive() throws java.net.SocketException { throw new UnsupportedOperationException(); }
        @Override public void setTrafficClass(int tc) throws java.net.SocketException { throw new UnsupportedOperationException(); }
        @Override public int getTrafficClass() throws java.net.SocketException { throw new UnsupportedOperationException(); }
        @Override public void setReuseAddress(boolean on) throws java.net.SocketException { throw new UnsupportedOperationException(); }
        @Override public boolean getReuseAddress() throws java.net.SocketException { throw new UnsupportedOperationException(); }
        @Override public void setPerformancePreferences(int connectionTime, int latency, int bandwidth) { throw new UnsupportedOperationException(); }
        @Override public java.nio.channels.SocketChannel getChannel() { throw new UnsupportedOperationException(); }
        @Override public java.io.FileDescriptor getFileDescriptor() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.Executor getExecutor() { throw new UnsupportedOperationException(); }
        @Override public void setExecutor(java.util.concurrent.Executor executor) { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.Executor getHandshakeExecutor() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeExecutor(java.util.concurrent.Executor executor) { throw new UnsupportedOperationException(); }
    }

    // -----------------------------------------------------------------
    // Helper to create a fresh wrapper for each test
    // -----------------------------------------------------------------
    private SSLConfigurableSocket newWrapper() {
        return new SSLConfigurableSocket(new TestSSLSocket());
    }

    @Test
    public void testGetDefaultProtocols() {
        SSLConfigurableSocket wrapper = newWrapper();
        String[] protocols = wrapper.getDefaultProtocols();
        assertArrayEquals(new String[] { "TLSv1.2", "TLSv1.3" }, protocols);
    }

    @Test
    public void testGetSupportedProtocols() {
        SSLConfigurableSocket wrapper = newWrapper();
        String[] supported = wrapper.getSupportedProtocols();
        assertArrayEquals(new String[] { "TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3" }, supported);
    }

    @Test
    public void testSetEnabledProtocols() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        String[] newProtocols = new String[] { "TLSv1", "TLSv1.1" };
        wrapper.setEnabledProtocols(newProtocols);

        // Verify the delegate received a copy (not the same reference)
        assertArrayEquals(newProtocols, delegate.getEnabledProtocols());
        assertNotSame(newProtocols, delegate.getEnabledProtocols());
    }

    @Test
    public void testSetEnabledProtocolsWithNull() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        wrapper.setEnabledProtocols(null);
        assertNull(delegate.getEnabledProtocols());
    }

    @Test
    public void testGetDefaultCipherSuites() {
        SSLConfigurableSocket wrapper = newWrapper();
        String[] suites = wrapper.getDefaultCipherSuites();
        assertArrayEquals(new String[] { "TLS_AES_128_GCM_SHA256" }, suites);
    }

    @Test
    public void testGetSupportedCipherSuites() {
        SSLConfigurableSocket wrapper = newWrapper();
        String[] supported = wrapper.getSupportedCipherSuites();
        assertArrayEquals(new String[] {
                "TLS_AES_128_GCM_SHA256",
                "TLS_AES_256_GCM_SHA384",
                "TLS_CHACHA20_POLY1305_SHA256"
        }, supported);
    }

    @Test
    public void testSetEnabledCipherSuites() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        String[] newSuites = new String[] {
                "TLS_AES_256_GCM_SHA384",
                "TLS_CHACHA20_POLY1305_SHA256"
        };
        wrapper.setEnabledCipherSuites(newSuites);

        assertArrayEquals(newSuites, delegate.getEnabledCipherSuites());
        assertNotSame(newSuites, delegate.getEnabledCipherSuites());
    }

    @Test
    public void testSetEnabledCipherSuitesWithNull() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        wrapper.setEnabledCipherSuites(null);
        assertNull(delegate.getEnabledCipherSuites());
    }

    @Test
    public void testSetNeedClientAuth() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        wrapper.setNeedClientAuth(true);
        assertTrue(delegate.getNeedClientAuth());

        wrapper.setNeedClientAuth(false);
        assertFalse(delegate.getNeedClientAuth());
    }

    @Test
    public void testSetWantClientAuth() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        wrapper.setWantClientAuth(true);
        assertTrue(delegate.getWantClientAuth());

        wrapper.setWantClientAuth(false);
        assertFalse(delegate.getWantClientAuth());
    }

    @Test
    public void testSetHostnameVerificationDisabledDoesNothing() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        // Ensure the algorithm is initially null
        assertNull(delegate.getSSLParameters().getEndpointIdentificationAlgorithm());

        wrapper.setHostnameVerification(false);

        // Still null – method should have returned early
        assertNull(delegate.getSSLParameters().getEndpointIdentificationAlgorithm());
    }

    @Test
    public void testSetHostnameVerificationEnabledSetsAlgorithm() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        // Pre‑condition: algorithm not set
        assertNull(delegate.getSSLParameters().getEndpointIdentificationAlgorithm());

        wrapper.setHostnameVerification(true);

        // Post‑condition: algorithm must be "HTTPS"
        assertThat(delegate.getSSLParameters().getEndpointIdentificationAlgorithm(),
                is("HTTPS"));
    }

    @Test
    public void testSetHostnameVerificationIdempotent() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        // Call twice – the second call should keep the same value
        wrapper.setHostnameVerification(true);
        String first = delegate.getSSLParameters().getEndpointIdentificationAlgorithm();
        wrapper.setHostnameVerification(true);
        String second = delegate.getSSLParameters().getEndpointIdentificationAlgorithm();

        assertEquals("HTTPS", first);
        assertEquals(first, second);
    }
}
