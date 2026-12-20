package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;

/**
 * Unit tests for {@link SSLConfigurableSocket}.
 *
 * The tests use a lightweight concrete {@link SSLSocket} implementation
 * that only overrides the methods exercised by {@link SSLConfigurableSocket}.
 * All other abstract methods are stubbed out because they are irrelevant
 * for the behaviour under test.
 */
public class SSLConfigurableSocketTest {

    /**
     * Minimal concrete SSLSocket used for testing. It stores the values
     * set via the wrapper and returns them on the corresponding getters.
     */
    private static class DummySSLSocket extends SSLSocket {
        private String[] enabledProtocols;
        private String[] supportedProtocols;
        private String[] enabledCipherSuites;
        private String[] supportedCipherSuites;
        private boolean needClientAuth;
        private boolean wantClientAuth;
        private SSLParameters sslParameters = new SSLParameters();

        DummySSLSocket(String[] enabledProtocols,
                       String[] supportedProtocols,
                       String[] enabledCipherSuites,
                       String[] supportedCipherSuites) {
            this.enabledProtocols = enabledProtocols != null ? enabledProtocols.clone() : null;
            this.supportedProtocols = supportedProtocols != null ? supportedProtocols.clone() : null;
            this.enabledCipherSuites = enabledCipherSuites != null ? enabledCipherSuites.clone() : null;
            this.supportedCipherSuites = supportedCipherSuites != null ? supportedCipherSuites.clone() : null;
        }

        // ---------- SSLSocket abstract method stubs ----------
        @Override public String[] getEnabledCipherSuites() { return enabledCipherSuites != null ? enabledCipherSuites.clone() : null; }
        @Override public void setEnabledCipherSuites(String[] suites) { this.enabledCipherSuites = suites != null ? suites.clone() : null; }

        @Override public String[] getSupportedCipherSuites() { return supportedCipherSuites != null ? supportedCipherSuites.clone() : null; }

        @Override public String[] getEnabledProtocols() { return enabledProtocols != null ? enabledProtocols.clone() : null; }
        @Override public void setEnabledProtocols(String[] protocols) { this.enabledProtocols = protocols != null ? protocols.clone() : null; }

        @Override public String[] getSupportedProtocols() { return supportedProtocols != null ? supportedProtocols.clone() : null; }

        @Override public void setNeedClientAuth(boolean state) { this.needClientAuth = state; }
        @Override public void setWantClientAuth(boolean state) { this.wantClientAuth = state; }

        @Override public SSLParameters getSSLParameters() { return this.sslParameters; }
        @Override public void setSSLParameters(SSLParameters params) { this.sslParameters = params; }

        // The remaining abstract methods are not needed for the wrapper logic.
        @Override public String[] getSupportedCipherSuites() { return supportedCipherSuites != null ? supportedCipherSuites.clone() : null; }
        @Override public void startHandshake() {}
        @Override public void close() {}
        @Override public void connect(java.net.SocketAddress endpoint) {}
        @Override public void connect(java.net.SocketAddress endpoint, int timeout) {}
        @Override public java.io.InputStream getInputStream() { return null; }
        @Override public java.io.OutputStream getOutputStream() { return null; }
        @Override public java.net.InetAddress getInetAddress() { return null; }
        @Override public java.net.InetAddress getLocalAddress() { return null; }
        @Override public int getPort() { return 0; }
        @Override public int getLocalPort() { return 0; }
        @Override public java.net.SocketAddress getRemoteSocketAddress() { return null; }
        @Override public java.net.SocketAddress getLocalSocketAddress() { return null; }
        @Override public java.net.SocketChannel getChannel() { return null; }
        @Override public java.util.Set<java.net.SocketOption<?>> supportedOptions() { return null; }
        @Override public <T> T getOption(java.net.SocketOption<T> name) { return null; }
        @Override public <T> SSLSocket setOption(java.net.SocketOption<T> name, T value) { return this; }
        @Override public java.nio.channels.SocketChannel getChannel() { return null; }
        @Override public java.net.SocketAddress getRemoteSocketAddress() { return null; }
        @Override public java.net.SocketAddress getLocalSocketAddress() { return null; }
        @Override public java.io.InputStream getInputStream() throws java.io.IOException { return null; }
        @Override public java.io.OutputStream getOutputStream() throws java.io.IOException { return null; }
        @Override public void setTcpNoDelay(boolean on) {}
        @Override public boolean getTcpNoDelay() { return false; }
        @Override public void setSoLinger(boolean on, int linger) {}
        @Override public int getSoLinger() { return 0; }
        @Override public void sendUrgentData(int data) {}
        @Override public void setOOBInline(boolean on) {}
        @Override public boolean getOOBInline() { return false; }
        @Override public void setSoTimeout(int timeout) {}
        @Override public int getSoTimeout() { return 0; }
        @Override public void setSendBufferSize(int size) {}
        @Override public int getSendBufferSize() { return 0; }
        @Override public void setReceiveBufferSize(int size) {}
        @Override public int getReceiveBufferSize() { return 0; }
        @Override public void setKeepAlive(boolean on) {}
        @Override public boolean getKeepAlive() { return false; }
        @Override public void setTrafficClass(int tc) {}
        @Override public int getTrafficClass() { return 0; }
        @Override public void setReuseAddress(boolean on) {}
        @Override public boolean getReuseAddress() { return false; }
        @Override public void shutdownInput() {}
        @Override public void shutdownOutput() {}
        @Override public String toString() { return "DummySSLSocket"; }
        @Override public boolean isConnected() { return false; }
        @Override public boolean isBound() { return false; }
        @Override public boolean isClosed() { return false; }
        @Override public boolean isInputShutdown() { return false; }
        @Override public boolean isOutputShutdown() { return false; }
        @Override public void setPerformancePreferences(int connectionTime, int latency, int bandwidth) {}
        // ---------- End of stubs ----------
    }

    @Test
    public void testGetDefaultProtocols() {
        String[] enabled = {"TLSv1.2", "TLSv1.3"};
        DummySSLSocket dummy = new DummySSLSocket(enabled, null, null, null);
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(dummy);

        assertArrayEquals("Wrapper should return the delegate's enabled protocols",
                enabled, wrapper.getDefaultProtocols());
    }

    @Test
    public void testGetSupportedProtocols() {
        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3"};
        DummySSLSocket dummy = new DummySSLSocket(null, supported, null, null);
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(dummy);

        assertArrayEquals("Wrapper should return the delegate's supported protocols",
                supported, wrapper.getSupportedProtocols());
    }

    @Test
    public void testSetEnabledProtocols() {
        String[] initial = {"TLSv1.2"};
        DummySSLSocket dummy = new DummySSLSocket(initial, null, null, null);
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(dummy);

        String[] newProtocols = {"TLSv1.3", "TLSv1.2"};
        wrapper.setEnabledProtocols(newProtocols);

        assertArrayEquals("Delegate should have updated enabled protocols",
                newProtocols, dummy.getEnabledProtocols());
    }

    @Test
    public void testSetEnabledProtocolsWithNull() {
        String[] initial = {"TLSv1.2"};
        DummySSLSocket dummy = new DummySSLSocket(initial, null, null, null);
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(dummy);

        wrapper.setEnabledProtocols(null);
        assertNull("Delegate's enabled protocols should become null when null is passed",
                dummy.getEnabledProtocols());
    }

    @Test
    public void testGetDefaultCipherSuites() {
        String[] enabled = {"TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384"};
        DummySSLSocket dummy = new DummySSLSocket(null, null, enabled, null);
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(dummy);

        assertArrayEquals("Wrapper should return delegate's enabled cipher suites",
                enabled, wrapper.getDefaultCipherSuites());
    }

    @Test
    public void testGetSupportedCipherSuites() {
        String[] supported = {"TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384", "TLS_CHACHA20_POLY1305_SHA256"};
        DummySSLSocket dummy = new DummySSLSocket(null, null, null, supported);
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(dummy);

        assertArrayEquals("Wrapper should return delegate's supported cipher suites",
                supported, wrapper.getSupportedCipherSuites());
    }

    @Test
    public void testSetEnabledCipherSuites() {
        String[] initial = {"TLS_AES_128_GCM_SHA256"};
        DummySSLSocket dummy = new DummySSLSocket(null, null, initial, null);
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(dummy);

        String[] newSuites = {"TLS_AES_256_GCM_SHA384", "TLS_CHACHA20_POLY1305_SHA256"};
        wrapper.setEnabledCipherSuites(newSuites);

        assertArrayEquals("Delegate should have updated enabled cipher suites",
                newSuites, dummy.getEnabledCipherSuites());
    }

    @Test
    public void testSetNeedClientAuth() {
        DummySSLSocket dummy = new DummySSLSocket(null, null, null, null);
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(dummy);

        wrapper.setNeedClientAuth(true);
        assertTrue("needClientAuth flag should be true after setting to true", dummy.needClientAuth);

        wrapper.setNeedClientAuth(false);
        assertFalse("needClientAuth flag should be false after setting to false", dummy.needClientAuth);
    }

    @Test
    public void testSetWantClientAuth() {
        DummySSLSocket dummy = new DummySSLSocket(null, null, null, null);
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(dummy);

        wrapper.setWantClientAuth(true);
        assertTrue("wantClientAuth flag should be true after setting to true", dummy.wantClientAuth);

        wrapper.setWantClientAuth(false);
        assertFalse("wantClientAuth flag should be false after setting to false", dummy.wantClientAuth);
    }

    @Test
    public void testSetHostnameVerificationDisabledDoesNothing() {
        DummySSLSocket dummy = new DummySSLSocket(null, null, null, null);
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(dummy);

        // Record the initial algorithm (should be null)
        String initialAlg = dummy.getSSLParameters().getEndpointIdentificationAlgorithm();

        wrapper.setHostnameVerification(false);

        String afterAlg = dummy.getSSLParameters().getEndpointIdentificationAlgorithm();
        assertEquals("When hostname verification is disabled, algorithm must stay unchanged",
                initialAlg, afterAlg);
    }

    @Test
    public void testSetHostnameVerificationEnabledSetsAlgorithm() {
        DummySSLSocket dummy = new DummySSLSocket(null, null, null, null);
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(dummy);

        // Ensure initial state is null
        assertNull("Pre‑condition: endpoint identification algorithm should be null",
                dummy.getSSLParameters().getEndpointIdentificationAlgorithm());

        wrapper.setHostnameVerification(true);

        SSLParameters params = dummy.getSSLParameters();
        assertThat("Hostname verification should set HTTPS algorithm",
                params.getEndpointIdentificationAlgorithm(), equalTo("HTTPS"));
    }

    @Test
    public void testSetHostnameVerificationIdempotentWhenAlreadySet() {
        DummySSLSocket dummy = new DummySSLSocket(null, null, null, null);
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(dummy);

        // First call sets the algorithm
        wrapper.setHostnameVerification(true);
        String firstAlg = dummy.getSSLParameters().getEndpointIdentificationAlgorithm();
        assertEquals("HTTPS", firstAlg);

        // Second call should keep the same value (no side effects)
        wrapper.setHostnameVerification(true);
        String secondAlg = dummy.getSSLParameters().getEndpointIdentificationAlgorithm();
        assertEquals("Algorithm should remain HTTPS after second call", "HTTPS", secondAlg);
    }
}
