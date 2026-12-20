package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.net.InetAddress;
import java.net.SocketAddress;
import java.net.ServerSocket;
import java.net.SocketException;
import java.util.Arrays;

/**
 * Unit tests for {@link SSLConfigurableServerSocket}.
 *
 * The tests use a lightweight concrete implementation of {@link SSLServerSocket}
 * that stores the values passed to the setters and returns them from the getters.
 * This allows us to verify that {@code SSLConfigurableServerSocket} correctly
 * delegates all calls to the underlying {@code SSLServerSocket} instance.
 */
public class SSLConfigurableServerSocketTest {

    /**
     * Minimal concrete {@link SSLServerSocket} implementation used only for testing.
     * It implements every abstract method with simple in‑memory state.
     */
    private static class DummySSLServerSocket extends SSLServerSocket {

        private String[] supportedProtocols = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        private String[] enabledProtocols = {"TLSv1.2"};

        private String[] supportedCipherSuites = {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };
        private String[] enabledCipherSuites = {
                "TLS_RSA_WITH_AES_128_CBC_SHA"
        };

        private boolean needClientAuth = false;
        private boolean wantClientAuth = false;
        private boolean useClientMode = false;
        private boolean enableSessionCreation = true;

        public DummySSLServerSocket() throws IOException {
            super(); // invokes ServerSocket's protected no‑arg constructor
        }

        /* -----------------------------------------------------------------
         *  SSLServerSocket abstract API – simple in‑memory implementation
         * ----------------------------------------------------------------- */

        @Override
        public String[] getSupportedCipherSuites() {
            return supportedCipherSuites.clone();
        }

        @Override
        public String[] getEnabledCipherSuites() {
            return enabledCipherSuites.clone();
        }

        @Override
        public void setEnabledCipherSuites(String[] suites) {
            this.enabledCipherSuites = suites != null ? suites.clone() : null;
        }

        @Override
        public String[] getSupportedProtocols() {
            return supportedProtocols.clone();
        }

        @Override
        public String[] getEnabledProtocols() {
            return enabledProtocols.clone();
        }

        @Override
        public void setEnabledProtocols(String[] protocols) {
            this.enabledProtocols = protocols != null ? protocols.clone() : null;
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
        public void setUseClientMode(boolean mode) {
            this.useClientMode = mode;
        }

        @Override
        public boolean getUseClientMode() {
            return useClientMode;
        }

        @Override
        public void setEnableSessionCreation(boolean flag) {
            this.enableSessionCreation = flag;
        }

        @Override
        public boolean getEnableSessionCreation() {
            return enableSessionCreation;
        }

        @Override
        public void startHandshake() throws IOException {
            // No real handshake – noop for testing.
        }

        @Override
        public SSLParameters getSSLParameters() {
            return new SSLParameters();
        }

        @Override
        public void setSSLParameters(SSLParameters params) {
            // No-op – not needed for our tests.
        }

        /* -----------------------------------------------------------------
         *  ServerSocket concrete methods – we can delegate to the superclass.
         * ----------------------------------------------------------------- */

        @Override
        public void bind(SocketAddress endpoint) throws IOException {
            super.bind(endpoint);
        }

        @Override
        public void bind(SocketAddress endpoint, int backlog) throws IOException {
            super.bind(endpoint, backlog);
        }

        @Override
        public InetAddress getInetAddress() {
            return super.getInetAddress();
        }

        @Override
        public int getLocalPort() {
            return super.getLocalPort();
        }

        @Override
        public int getSoTimeout() throws SocketException {
            return super.getSoTimeout();
        }

        @Override
        public void setSoTimeout(int timeout) throws SocketException {
            super.setSoTimeout(timeout);
        }

        @Override
        public void close() throws IOException {
            super.close();
        }

        // All other ServerSocket methods are inherited unchanged.
    }

    /* -----------------------------------------------------------------
     *  Test helpers
     * ----------------------------------------------------------------- */

    private SSLConfigurableServerSocket createWrapper() throws IOException {
        DummySSLServerSocket dummy = new DummySSLServerSocket();
        return new SSLConfigurableServerSocket(dummy);
    }

    private DummySSLServerSocket getDelegate(SSLConfigurableServerSocket wrapper) throws Exception {
        java.lang.reflect.Field f = SSLConfigurableServerSocket.class.getDeclaredField("delegate");
        f.setAccessible(true);
        return (DummySSLServerSocket) f.get(wrapper);
    }

    /* -----------------------------------------------------------------
     *  Tests
     * ----------------------------------------------------------------- */

    @Test
    public void testGetDefaultProtocols() throws Exception {
        SSLConfigurableServerSocket wrapper = createWrapper();
        String[] defaultProtocols = wrapper.getDefaultProtocols();
        assertArrayEquals(new String[]{"TLSv1.2"}, defaultProtocols);
    }

    @Test
    public void testSetEnabledProtocols() throws Exception {
        SSLConfigurableServerSocket wrapper = createWrapper();
        String[] newProtocols = {"TLSv1", "TLSv1.1"};
        wrapper.setEnabledProtocols(newProtocols);

        // Verify that the delegate was updated
        DummySSLServerSocket delegate = getDelegate(wrapper);
        assertArrayEquals(newProtocols, delegate.getEnabledProtocols());

        // Verify that getDefaultProtocols now reflects the change
        assertArrayEquals(newProtocols, wrapper.getDefaultProtocols());
    }

    @Test
    public void testSetEnabledProtocolsWithNull() throws Exception {
        SSLConfigurableServerSocket wrapper = createWrapper();
        wrapper.setEnabledProtocols(null);

        DummySSLServerSocket delegate = getDelegate(wrapper);
        assertNull(delegate.getEnabledProtocols());
        assertNull(wrapper.getDefaultProtocols());
    }

    @Test
    public void testGetSupportedProtocols() throws Exception {
        SSLConfigurableServerSocket wrapper = createWrapper();
        String[] supported = wrapper.getSupportedProtocols();
        assertArrayEquals(new String[]{"TLSv1", "TLSv1.1", "TLSv1.2"}, supported);
    }

    @Test
    public void testGetDefaultCipherSuites() throws Exception {
        SSLConfigurableServerSocket wrapper = createWrapper();
        String[] defaultSuites = wrapper.getDefaultCipherSuites();
        assertArrayEquals(new String[]{"TLS_RSA_WITH_AES_128_CBC_SHA"}, defaultSuites);
    }

    @Test
    public void testSetEnabledCipherSuites() throws Exception {
        SSLConfigurableServerSocket wrapper = createWrapper();
        String[] newSuites = {"TLS_RSA_WITH_AES_256_CBC_SHA"};
        wrapper.setEnabledCipherSuites(newSuites);

        DummySSLServerSocket delegate = getDelegate(wrapper);
        assertArrayEquals(newSuites, delegate.getEnabledCipherSuites());
        assertArrayEquals(newSuites, wrapper.getDefaultCipherSuites());
    }

    @Test
    public void testSetEnabledCipherSuitesWithNull() throws Exception {
        SSLConfigurableServerSocket wrapper = createWrapper();
        wrapper.setEnabledCipherSuites(null);

        DummySSLServerSocket delegate = getDelegate(wrapper);
        assertNull(delegate.getEnabledCipherSuites());
        assertNull(wrapper.getDefaultCipherSuites());
    }

    @Test
    public void testGetSupportedCipherSuites() throws Exception {
        SSLConfigurableServerSocket wrapper = createWrapper();
        String[] supported = wrapper.getSupportedCipherSuites();
        assertArrayEquals(new String[]{
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        }, supported);
    }

    @Test
    public void testSetNeedClientAuth() throws Exception {
        SSLConfigurableServerSocket wrapper = createWrapper();
        wrapper.setNeedClientAuth(true);

        DummySSLServerSocket delegate = getDelegate(wrapper);
        assertTrue(delegate.getNeedClientAuth());
    }

    @Test
    public void testSetWantClientAuth() throws Exception {
        SSLConfigurableServerSocket wrapper = createWrapper();
        wrapper.setWantClientAuth(true);

        DummySSLServerSocket delegate = getDelegate(wrapper);
        assertTrue(delegate.getWantClientAuth());
    }

    @Test
    public void testSetHostnameVerificationDoesNothing() throws Exception {
        SSLConfigurableServerSocket wrapper = createWrapper();
        // Should not throw any exception
        wrapper.setHostnameVerification(true);
        // No observable state – just ensure the call completes.
    }
}
