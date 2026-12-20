package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;
import java.io.IOException;
import java.net.InetAddress;
import java.net.SocketAddress;

/**
 * Unit tests for {@link SSLConfigurableSocket}.
 *
 * The tests use a lightweight concrete {@link SSLSocket} implementation
 * ( {@link TestSSLSocket} ) that records all interactions.  This allows us
 * to verify that {@code SSLConfigurableSocket} correctly delegates to its
 * underlying socket without needing a real network connection or external
 * libraries.
 */
public class SSLConfigurableSocketTest {

    /**
     * Minimal concrete {@link SSLSocket} used only for testing delegation.
     */
    private static class TestSSLSocket extends SSLSocket {

        // State that mimics the real SSLSocket behaviour
        private String[] enabledProtocols = new String[0];
        private final String[] supportedProtocols = new String[] {"TLSv1", "TLSv1.1", "TLSv1.2"};
        private String[] enabledCipherSuites = new String[0];
        private final String[] supportedCipherSuites = new String[] {"TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA"};
        private boolean needClientAuth = false;
        private boolean wantClientAuth = false;
        private SSLParameters sslParameters = new SSLParameters();

        // -----------------------------------------------------------------
        // SSLSocket API required for the test – all other methods are no‑ops
        // -----------------------------------------------------------------
        @Override public String[] getEnabledProtocols() { return enabledProtocols; }
        @Override public void setEnabledProtocols(String[] protocols) { this.enabledProtocols = protocols; }

        @Override public String[] getSupportedProtocols() { return supportedProtocols; }

        @Override public String[] getEnabledCipherSuites() { return enabledCipherSuites; }
        @Override public void setEnabledCipherSuites(String[] suites) { this.enabledCipherSuites = suites; }

        @Override public String[] getSupportedCipherSuites() { return supportedCipherSuites; }

        @Override public void setNeedClientAuth(boolean state) { this.needClientAuth = state; }
        @Override public boolean getNeedClientAuth() { return needClientAuth; }

        @Override public void setWantClientAuth(boolean state) { this.wantClientAuth = state; }
        @Override public boolean getWantClientAuth() { return wantClientAuth; }

        @Override public SSLParameters getSSLParameters() { return sslParameters; }
        @Override public void setSSLParameters(SSLParameters params) { this.sslParameters = params; }

        // The rest of the abstract methods are irrelevant for these tests.
        @Override public String[] getSupportedCipherSuites() { return supportedCipherSuites; }
        @Override public void startHandshake() throws IOException {}
        @Override public void close() throws IOException {}
        @Override public java.io.InputStream getInputStream() throws IOException { return null; }
        @Override public java.io.OutputStream getOutputStream() throws IOException { return null; }
        @Override public void connect(java.net.SocketAddress endpoint) throws IOException {}
        @Override public void connect(java.net.SocketAddress endpoint, int timeout) throws IOException {}
        @Override public void bind(java.net.SocketAddress bindpoint) throws IOException {}
        @Override public InetAddress getInetAddress() { return null; }
        @Override public InetAddress getLocalAddress() { return null; }
        @Override public int getPort() { return 0; }
        @Override public int getLocalPort() { return 0; }
        @Override public java.net.SocketAddress getRemoteSocketAddress() { return null; }
        @Override public java.net.SocketAddress getLocalSocketAddress() { return null; }
        @Override public java.nio.channels.SocketChannel getChannel() { return null; }
        @Override public boolean getTcpNoDelay() { return false; }
        @Override public void setTcpNoDelay(boolean on) {}
        @Override public int getSoLinger() { return -1; }
        @Override public void setSoLinger(boolean on, int linger) {}
        @Override public boolean getReuseAddress() { return false; }
        @Override public void setReuseAddress(boolean on) {}
        @Override public int getReceiveBufferSize() { return 0; }
        @Override public void setReceiveBufferSize(int size) {}
        @Override public int getSendBufferSize() { return 0; }
        @Override public void setSendBufferSize(int size) {}
        @Override public int getTrafficClass() { return 0; }
        @Override public void setTrafficClass(int tc) {}
        @Override public boolean getKeepAlive() { return false; }
        @Override public void setKeepAlive(boolean on) {}
        @Override public boolean getOOBInline() { return false; }
        @Override public void setOOBInline(boolean on) {}
        @Override public int getSoTimeout() { return 0; }
        @Override public void setSoTimeout(int timeout) {}
        @Override public void shutdownInput() throws IOException {}
        @Override public void shutdownOutput() throws IOException {}
        @Override public String[] getSupportedCipherSuites() { return supportedCipherSuites; }
        @Override public java.util.List<String> getApplicationProtocols() { return null; }
        @Override public void setApplicationProtocols(String[] protocols) {}
        @Override public String getApplicationProtocol() { return null; }
    }

    // -----------------------------------------------------------------
    // Helper to create a fresh SSLConfigurableSocket backed by TestSSLSocket
    // -----------------------------------------------------------------
    private SSLConfigurableSocket newSubject() {
        return new SSLConfigurableSocket(new TestSSLSocket());
    }

    // -----------------------------------------------------------------
    // Tests for protocol related delegation
    // -----------------------------------------------------------------
    @Test
    public void getDefaultProtocols_delegatesToDelegate() {
        TestSSLSocket delegate = new TestSSLSocket();
        delegate.setEnabledProtocols(new String[] {"TLSv1.2", "TLSv1.1"});
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        assertArrayEquals(new String[] {"TLSv1.2", "TLSv1.1"},
                wrapper.getDefaultProtocols());
    }

    @Test
    public void getSupportedProtocols_delegatesToDelegate() {
        SSLConfigurableSocket wrapper = newSubject();
        // The stub reports a fixed set of supported protocols
        assertArrayEquals(new String[] {"TLSv1", "TLSv1.1", "TLSv1.2"},
                wrapper.getSupportedProtocols());
    }

    @Test
    public void setEnabledProtocols_updatesDelegateState() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        String[] newProtocols = {"TLSv1.2"};
        wrapper.setEnabledProtocols(newProtocols);

        assertArrayEquals(newProtocols, delegate.getEnabledProtocols());
    }

    @Test
    public void setEnabledProtocols_acceptsNullAndEmptyArray() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        wrapper.setEnabledProtocols(null);
        assertNull(delegate.getEnabledProtocols());

        wrapper.setEnabledProtocols(new String[0]);
        assertEquals(0, delegate.getEnabledProtocols().length);
    }

    // -----------------------------------------------------------------
    // Tests for cipher‑suite related delegation
    // -----------------------------------------------------------------
    @Test
    public void getDefaultCipherSuites_delegatesToDelegate() {
        TestSSLSocket delegate = new TestSSLSocket();
        delegate.setEnabledCipherSuites(new String[] {"TLS_RSA_WITH_AES_128_CBC_SHA"});
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        assertArrayEquals(new String[] {"TLS_RSA_WITH_AES_128_CBC_SHA"},
                wrapper.getDefaultCipherSuites());
    }

    @Test
    public void getSupportedCipherSuites_delegatesToDelegate() {
        SSLConfigurableSocket wrapper = newSubject();
        assertArrayEquals(new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        }, wrapper.getSupportedCipherSuites());
    }

    @Test
    public void setEnabledCipherSuites_updatesDelegateState() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        String[] suites = {"TLS_RSA_WITH_AES_256_CBC_SHA"};
        wrapper.setEnabledCipherSuites(suites);

        assertArrayEquals(suites, delegate.getEnabledCipherSuites());
    }

    @Test
    public void setEnabledCipherSuites_acceptsNullAndEmptyArray() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        wrapper.setEnabledCipherSuites(null);
        assertNull(delegate.getEnabledCipherSuites());

        wrapper.setEnabledCipherSuites(new String[0]);
        assertEquals(0, delegate.getEnabledCipherSuites().length);
    }

    // -----------------------------------------------------------------
    // Tests for client‑auth related delegation
    // -----------------------------------------------------------------
    @Test
    public void setNeedClientAuth_propagatesToDelegate() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        wrapper.setNeedClientAuth(true);
        assertTrue(delegate.getNeedClientAuth());

        wrapper.setNeedClientAuth(false);
        assertFalse(delegate.getNeedClientAuth());
    }

    @Test
    public void setWantClientAuth_propagatesToDelegate() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);

        wrapper.setWantClientAuth(true);
        assertTrue(delegate.getWantClientAuth());

        wrapper.setWantClientAuth(false);
        assertFalse(delegate.getWantClientAuth());
    }

    // -----------------------------------------------------------------
    // Tests for hostname verification handling
    // -----------------------------------------------------------------
    @Test
    public void setHostnameVerification_falseDoesNothing() {
        TestSSLSocket delegate = new TestSSLSocket();
        // preset a non‑null algorithm to ensure we don't accidentally clear it
        delegate.getSSLParameters().setEndpointIdentificationAlgorithm("CUSTOM");

        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);
        wrapper.setHostnameVerification(false);

        // algorithm must stay unchanged
        assertThat(delegate.getSSLParameters().getEndpointIdentificationAlgorithm(),
                is("CUSTOM"));
    }

    @Test
    public void setHostnameVerification_trueEnablesHttpsAlgorithm() {
        TestSSLSocket delegate = new TestSSLSocket();
        // start with no algorithm
        delegate.getSSLParameters().setEndpointIdentificationAlgorithm(null);

        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);
        wrapper.setHostnameVerification(true);

        SSLParameters params = delegate.getSSLParameters();
        assertThat(params.getEndpointIdentificationAlgorithm(), is("HTTPS"));
    }

    @Test
    public void setHostnameVerification_truePreservesOtherSslParameters() {
        TestSSLSocket delegate = new TestSSLSocket();
        SSLParameters original = new SSLParameters();
        original.setCipherSuites(new String[] {"TLS_RSA_WITH_AES_128_CBC_SHA"});
        original.setProtocols(new String[] {"TLSv1.2"});
        delegate.setSSLParameters(original);

        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(delegate);
        wrapper.setHostnameVerification(true);

        SSLParameters after = delegate.getSSLParameters();
        // the algorithm should be set, everything else should be unchanged
        assertArrayEquals(original.getCipherSuites(), after.getCipherSuites());
        assertArrayEquals(original.getProtocols(), after.getProtocols());
        assertThat(after.getEndpointIdentificationAlgorithm(), is("HTTPS"));
    }
}
