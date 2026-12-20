package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;

/**
 * Unit tests for {@link SSLConfigurableSocket}.
 *
 * The tests use a lightweight concrete {@link SSLSocket} implementation
 * ( {@link TestSSLSocket} ) that stores the values passed to the delegate.
 * This allows us to verify that the wrapper forwards calls correctly,
 * handles edge‑cases and respects the contract of {@link SSLConfigurable}.
 */
public class SSLConfigurableSocketTest {

    /**
     * Minimal concrete SSLSocket used only for testing the delegation logic.
     */
    private static class TestSSLSocket extends SSLSocket {

        private String[] enabledProtocols = new String[] {"TLSv1.2"};
        private final String[] supportedProtocols = new String[] {"TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3"};
        private String[] enabledCipherSuites = new String[] {"TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"};
        private final String[] supportedCipherSuites = new String[] {
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"
        };
        private boolean needClientAuth = false;
        private boolean wantClientAuth = false;
        private SSLParameters sslParameters = new SSLParameters();

        @Override
        public String[] getEnabledProtocols() {
            return enabledProtocols.clone();
        }

        @Override
        public void setEnabledProtocols(String[] protocols) {
            if (protocols == null) {
                throw new IllegalArgumentException("protocols must not be null");
            }
            this.enabledProtocols = protocols.clone();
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
            if (suites == null) {
                throw new IllegalArgumentException("cipher suites must not be null");
            }
            this.enabledCipherSuites = suites.clone();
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
        public boolean getNeedClientAuth() {
            return needClientAuth;
        }

        @Override
        public void setWantClientAuth(boolean state) {
            this.wantClientAuth = state;
        }

        @Override
        public boolean getWantClientAuth() {
            return wantClientAuth;
        }

        @Override
        public SSLParameters getSSLParameters() {
            return sslParameters;
        }

        @Override
        public void setSSLParameters(SSLParameters params) {
            if (params == null) {
                throw new IllegalArgumentException("SSLParameters cannot be null");
            }
            this.sslParameters = params;
        }

        // -----------------------------------------------------------------
        // The rest of the abstract methods are not needed for the tests.
        // They simply throw UnsupportedOperationException.
        // -----------------------------------------------------------------
        @Override public String[] getSupportedCipherSuites() { return supportedCipherSuites.clone(); }
        @Override public java.io.InputStream getInputStream() { throw new UnsupportedOperationException(); }
        @Override public java.io.OutputStream getOutputStream() { throw new UnsupportedOperationException(); }
        @Override public void startHandshake() { throw new UnsupportedOperationException(); }
        @Override public void close() { throw new UnsupportedOperationException(); }
        @Override public boolean isClosed() { throw new UnsupportedOperationException(); }
        @Override public boolean isConnected() { throw new UnsupportedOperationException(); }
        @Override public java.net.InetAddress getInetAddress() { throw new UnsupportedOperationException(); }
        @Override public java.net.InetAddress getLocalAddress() { throw new UnsupportedOperationException(); }
        @Override public int getPort() { throw new UnsupportedOperationException(); }
        @Override public int getLocalPort() { throw new UnsupportedOperationException(); }
        @Override public java.net.SocketAddress getRemoteSocketAddress() { throw new UnsupportedOperationException(); }
        @Override public java.net.SocketAddress getLocalSocketAddress() { throw new UnsupportedOperationException(); }
        @Override public java.nio.channels.SocketChannel getChannel() { throw new UnsupportedOperationException(); }
        @Override public java.net.Socket getSocket() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledCipherSuites(String[] suites) { setEnabledCipherSuites(suites); }
        @Override public void setEnabledProtocols(String[] protocols) { setEnabledProtocols(protocols); }
        @Override public void setSoTimeout(int timeout) { throw new UnsupportedOperationException(); }
        @Override public int getSoTimeout() { throw new UnsupportedOperationException(); }
        @Override public void setReuseAddress(boolean on) { throw new UnsupportedOperationException(); }
        @Override public boolean getReuseAddress() { throw new UnsupportedOperationException(); }
        @Override public void setTcpNoDelay(boolean on) { throw new UnsupportedOperationException(); }
        @Override public boolean getTcpNoDelay() { throw new UnsupportedOperationException(); }
        @Override public void setSoLinger(boolean on, int linger) { throw new UnsupportedOperationException(); }
        @Override public int getSoLinger() { throw new UnsupportedOperationException(); }
        @Override public void setKeepAlive(boolean on) { throw new UnsupportedOperationException(); }
        @Override public boolean getKeepAlive() { throw new UnsupportedOperationException(); }
        @Override public void setTrafficClass(int tc) { throw new UnsupportedOperationException(); }
        @Override public int getTrafficClass() { throw new UnsupportedOperationException(); }
        @Override public void setSendBufferSize(int size) { throw new UnsupportedOperationException(); }
        @Override public int getSendBufferSize() { throw new UnsupportedOperationException(); }
        @Override public void setReceiveBufferSize(int size) { throw new UnsupportedOperationException(); }
        @Override public int getReceiveBufferSize() { throw new UnsupportedOperationException(); }
        @Override public void setPerformancePreferences(int connectionTime, int latency, int bandwidth) { throw new UnsupportedOperationException(); }
        @Override public java.util.Set<java.security.cert.Certificate> getSessionCreationTime() { throw new UnsupportedOperationException(); }
        // ... all other abstract methods omitted for brevity
    }

    // -----------------------------------------------------------------
    // 1. Public method signatures (extracted for reference)
    // -----------------------------------------------------------------
    // String[] getDefaultProtocols()
    // String[] getSupportedProtocols()
    // void setEnabledProtocols(String[] protocols)
    // String[] getDefaultCipherSuites()
    // String[] getSupportedCipherSuites()
    // void setEnabledCipherSuites(String[] suites)
    // void setNeedClientAuth(boolean state)
    // void setWantClientAuth(boolean state)
    // void setHostnameVerification(boolean hostnameVerification)

    // -----------------------------------------------------------------
    // 2. Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void testGetDefaultProtocols() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        assertArrayEquals(delegate.getEnabledProtocols(), wrapper.getDefaultProtocols());
    }

    @Test
    public void testGetSupportedProtocols() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        assertArrayEquals(delegate.getSupportedProtocols(), wrapper.getSupportedProtocols());
    }

    @Test
    public void testSetEnabledProtocols() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        String[] newProtocols = new String[] {"TLSv1.3", "TLSv1.2"};
        wrapper.setEnabledProtocols(newProtocols);

        assertArrayEquals(newProtocols, delegate.getEnabledProtocols());
        // also verify wrapper now reflects the change
        assertArrayEquals(newProtocols, wrapper.getDefaultProtocols());
    }

    @Test
    public void testGetDefaultCipherSuites() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        assertArrayEquals(delegate.getEnabledCipherSuites(), wrapper.getDefaultCipherSuites());
    }

    @Test
    public void testGetSupportedCipherSuites() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        assertArrayEquals(delegate.getSupportedCipherSuites(), wrapper.getSupportedCipherSuites());
    }

    @Test
    public void testSetEnabledCipherSuites() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        String[] newSuites = new String[] {"TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"};
        wrapper.setEnabledCipherSuites(newSuites);

        assertArrayEquals(newSuites, delegate.getEnabledCipherSuites());
        assertArrayEquals(newSuites, wrapper.getDefaultCipherSuites());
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
    public void testSetHostnameVerificationEnabled() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        // pre‑condition: algorithm is null
        assertNull(delegate.getSSLParameters().getEndpointIdentificationAlgorithm());

        wrapper.setHostnameVerification(true);

        assertEquals("HTTPS", delegate.getSSLParameters().getEndpointIdentificationAlgorithm());
    }

    @Test
    public void testSetHostnameVerificationDisabledDoesNothing() {
        TestSSLSocket delegate = new TestSSLSocket();
        // set a non‑null algorithm first to see that it stays unchanged
        SSLParameters params = delegate.getSSLParameters();
        params.setEndpointIdentificationAlgorithm("FOO");
        delegate.setSSLParameters(params);

        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);
        wrapper.setHostnameVerification(false);

        // Should remain "FOO"
        assertEquals("FOO", delegate.getSSLParameters().getEndpointIdentificationAlgorithm());
    }

    // -----------------------------------------------------------------
    // 3. Edge‑case and exception handling tests
    // -----------------------------------------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void testSetEnabledProtocolsWithNullThrows() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        wrapper.setEnabledProtocols(null);
    }

    @Test
    public void testSetEnabledProtocolsWithEmptyArray() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        String[] empty = new String[0];
        wrapper.setEnabledProtocols(empty);

        assertArrayEquals(empty, delegate.getEnabledProtocols());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetEnabledCipherSuitesWithNullThrows() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        wrapper.setEnabledCipherSuites(null);
    }

    @Test
    public void testSetEnabledCipherSuitesWithEmptyArray() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        String[] empty = new String[0];
        wrapper.setEnabledCipherSuites(empty);

        assertArrayEquals(empty, delegate.getEnabledCipherSuites());
    }

    @Test
    public void testRepeatedHostnameVerificationCallsAreIdempotent() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        wrapper.setHostnameVerification(true);
        String firstAlg = delegate.getSSLParameters().getEndpointIdentificationAlgorithm();

        // Call again – the algorithm should stay the same and no exception should be thrown
        wrapper.setHostnameVerification(true);
        String secondAlg = delegate.getSSLParameters().getEndpointIdentificationAlgorithm();

        assertEquals(firstAlg, secondAlg);
        assertEquals("HTTPS", firstAlg);
    }

    @Test
    public void testGetSupportedProtocolsIsImmutable() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        String[] supported = wrapper.getSupportedProtocols();
        // Mutate the returned array – it must not affect the delegate
        supported[0] = "MUTATED";

        assertNotEquals("MUTATED", delegate.getSupportedProtocols()[0]);
    }

    @Test
    public void testGetSupportedCipherSuitesIsImmutable() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        String[] supported = wrapper.getSupportedCipherSuites();
        supported[0] = "MUTATED";

        assertNotEquals("MUTATED", delegate.getSupportedCipherSuites()[0]);
    }
}
