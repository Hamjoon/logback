package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLConfigurableServerSocketTest {

    /**
     * Minimal concrete implementation of {@link SSLServerSocket} used only for
     * unit‑testing {@link SSLConfigurableServerSocket}. It stores protocol and
     * cipher suite information in simple fields and validates arguments.
     */
    private static class DummySSLServerSocket extends SSLServerSocket {

        private String[] enabledProtocols = {"TLSv1.2"};
        private final String[] supportedProtocols = {"TLSv1", "TLSv1.1", "TLSv1.2"};

        private String[] enabledCipherSuites = {"TLS_RSA_WITH_AES_128_CBC_SHA"};
        private final String[] supportedCipherSuites = {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };

        private boolean needClientAuth = false;
        private boolean wantClientAuth = false;

        // -----------------------------------------------------------------
        // Helper validation utilities
        // -----------------------------------------------------------------
        private void validateElements(String[] elements, String[] supported, String elementName) {
            if (elements == null) {
                throw new NullPointerException(elementName + " array must not be null");
            }
            for (String e : elements) {
                boolean ok = false;
                for (String s : supported) {
                    if (s.equals(e)) {
                        ok = true;
                        break;
                    }
                }
                if (!ok) {
                    throw new IllegalArgumentException(
                            elementName + " \"" + e + "\" is not supported");
                }
            }
        }

        // -----------------------------------------------------------------
        // Implementations required for the tests
        // -----------------------------------------------------------------
        @Override
        public String[] getEnabledProtocols() {
            return enabledProtocols.clone();
        }

        @Override
        public String[] getSupportedProtocols() {
            return supportedProtocols.clone();
        }

        @Override
        public void setEnabledProtocols(String[] protocols) {
            validateElements(protocols, supportedProtocols, "Protocol");
            this.enabledProtocols = protocols.clone();
        }

        @Override
        public String[] getEnabledCipherSuites() {
            return enabledCipherSuites.clone();
        }

        @Override
        public String[] getSupportedCipherSuites() {
            return supportedCipherSuites.clone();
        }

        @Override
        public void setEnabledCipherSuites(String[] suites) {
            validateElements(suites, supportedCipherSuites, "Cipher suite");
            this.enabledCipherSuites = suites.clone();
        }

        @Override
        public void setNeedClientAuth(boolean state) {
            this.needClientAuth = state;
        }

        @Override
        public void setWantClientAuth(boolean state) {
            this.wantClientAuth = state;
        }

        // -----------------------------------------------------------------
        // The remaining abstract methods are not needed for the current tests.
        // They are stubbed with UnsupportedOperationException.
        // -----------------------------------------------------------------
        @Override public String[] getSupportedCipherSuites() { return supportedCipherSuites.clone(); }
        @Override public void bind(java.net.SocketAddress endpoint) { throw new UnsupportedOperationException(); }
        @Override public void bind(java.net.SocketAddress endpoint, int backlog) { throw new UnsupportedOperationException(); }
        @Override public void close() { throw new UnsupportedOperationException(); }
        @Override public java.net.InetAddress getInetAddress() { throw new UnsupportedOperationException(); }
        @Override public java.io.InputStream getInputStream() { throw new UnsupportedOperationException(); }
        @Override public boolean getEnableSessionCreation() { throw new UnsupportedOperationException(); }
        @Override public java.io.OutputStream getOutputStream() { throw new UnsupportedOperationException(); }
        @Override public java.net.SocketAddress getLocalSocketAddress() { throw new UnsupportedOperationException(); }
        @Override public java.net.SocketAddress getRemoteSocketAddress() { throw new UnsupportedOperationException(); }
        @Override public int getSoTimeout() { throw new UnsupportedOperationException(); }
        @Override public void setSoTimeout(int timeout) { throw new UnsupportedOperationException(); }
        @Override public boolean getReuseAddress() { throw new UnsupportedOperationException(); }
        @Override public void setReuseAddress(boolean on) { throw new UnsupportedOperationException(); }
        @Override public int getReceiveBufferSize() { throw new UnsupportedOperationException(); }
        @Override public void setReceiveBufferSize(int size) { throw new UnsupportedOperationException(); }
        @Override public java.nio.channels.SocketChannel getChannel() { throw new UnsupportedOperationException(); }
        @Override public java.net.Socket accept() { throw new UnsupportedOperationException(); }
        @Override public java.net.SocketAddress getLocalSocketAddress() { throw new UnsupportedOperationException(); }
        @Override public java.net.SocketAddress getRemoteSocketAddress() { throw new UnsupportedOperationException(); }
        @Override public java.io.OutputStream getOutputStream() { throw new UnsupportedOperationException(); }
        @Override public java.io.InputStream getInputStream() { throw new UnsupportedOperationException(); }
        @Override public java.net.InetAddress getInetAddress() { throw new UnsupportedOperationException(); }
        @Override public int getLocalPort() { throw new UnsupportedOperationException(); }
        @Override public boolean getWantClientAuth() { return wantClientAuth; }
        @Override public boolean getNeedClientAuth() { return needClientAuth; }
        // The rest are left as default stubs (no‑op) for compilation.
    }

    // -----------------------------------------------------------------
    // Helper to create a fresh fixture for each test
    // -----------------------------------------------------------------
    private SSLConfigurableServerSocket createFixture() {
        DummySSLServerSocket dummy = new DummySSLServerSocket();
        return new SSLConfigurableServerSocket(dummy);
    }

    // -----------------------------------------------------------------
    // 1. Tests for protocol related methods
    // -----------------------------------------------------------------
    @Test
    public void testGetDefaultProtocolsReturnsEnabledProtocols() {
        SSLConfigurableServerSocket socket = createFixture();
        String[] defaultProtocols = socket.getDefaultProtocols();
        assertArrayEquals(new String[] {"TLSv1.2"}, defaultProtocols);
    }

    @Test
    public void testGetSupportedProtocols() {
        SSLConfigurableServerSocket socket = createFixture();
        String[] supported = socket.getSupportedProtocols();
        assertArrayEquals(new String[] {"TLSv1", "TLSv1.1", "TLSv1.2"}, supported);
    }

    @Test
    public void testSetEnabledProtocolsUpdatesDelegate() {
        SSLConfigurableServerSocket socket = createFixture();
        String[] newProtocols = {"TLSv1", "TLSv1.1"};
        socket.setEnabledProtocols(newProtocols);
        assertArrayEquals(newProtocols, socket.getDefaultProtocols());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetEnabledProtocolsWithUnsupportedValueThrows() {
        SSLConfigurableServerSocket socket = createFixture();
        socket.setEnabledProtocols(new String[] {"SSLv3"}); // not in supported list
    }

    @Test(expected = NullPointerException.class)
    public void testSetEnabledProtocolsWithNullArrayThrows() {
        SSLConfigurableServerSocket socket = createFixture();
        socket.setEnabledProtocols(null);
    }

    // -----------------------------------------------------------------
    // 2. Tests for cipher‑suite related methods
    // -----------------------------------------------------------------
    @Test
    public void testGetDefaultCipherSuitesReturnsEnabledSuites() {
        SSLConfigurableServerSocket socket = createFixture();
        String[] defaultSuites = socket.getDefaultCipherSuites();
        assertArrayEquals(new String[] {"TLS_RSA_WITH_AES_128_CBC_SHA"}, defaultSuites);
    }

    @Test
    public void testGetSupportedCipherSuites() {
        SSLConfigurableServerSocket socket = createFixture();
        String[] supported = socket.getSupportedCipherSuites();
        assertArrayEquals(new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        }, supported);
    }

    @Test
    public void testSetEnabledCipherSuitesUpdatesDelegate() {
        SSLConfigurableServerSocket socket = createFixture();
        String[] newSuites = {"TLS_RSA_WITH_AES_256_CBC_SHA"};
        socket.setEnabledCipherSuites(newSuites);
        assertArrayEquals(newSuites, socket.getDefaultCipherSuites());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetEnabledCipherSuitesWithUnsupportedValueThrows() {
        SSLConfigurableServerSocket socket = createFixture();
        socket.setEnabledCipherSuites(new String[] {"UNKNOWN_CIPHER"});
    }

    @Test(expected = NullPointerException.class)
    public void testSetEnabledCipherSuitesWithNullArrayThrows() {
        SSLConfigurableServerSocket socket = createFixture();
        socket.setEnabledCipherSuites(null);
    }

    // -----------------------------------------------------------------
    // 3. Tests for client‑authentication flags
    // -----------------------------------------------------------------
    @Test
    public void testSetNeedClientAuthUpdatesDelegate() {
        SSLConfigurableServerSocket socket = createFixture();
        socket.setNeedClientAuth(true);
        // Access the underlying dummy via reflection to verify state
        DummySSLServerSocket dummy = (DummySSLServerSocket) getDelegate(socket);
        assertTrue(dummy.getNeedClientAuth());
        socket.setNeedClientAuth(false);
        assertFalse(dummy.getNeedClientAuth());
    }

    @Test
    public void testSetWantClientAuthUpdatesDelegate() {
        SSLConfigurableServerSocket socket = createFixture();
        socket.setWantClientAuth(true);
        DummySSLServerSocket dummy = (DummySSLServerSocket) getDelegate(socket);
        assertTrue(dummy.getWantClientAuth());
        socket.setWantClientAuth(false);
        assertFalse(dummy.getWantClientAuth());
    }

    // -----------------------------------------------------------------
    // 4. Test for hostname verification (no‑op on server side)
    // -----------------------------------------------------------------
    @Test
    public void testSetHostnameVerificationDoesNotThrowOrChangeState() {
        SSLConfigurableServerSocket socket = createFixture();
        // Should be a no‑op; just ensure no exception is thrown.
        socket.setHostnameVerification(true);
        socket.setHostnameVerification(false);
        // Verify that other state remains unchanged (e.g., need client auth flag)
        DummySSLServerSocket dummy = (DummySSLServerSocket) getDelegate(socket);
        assertFalse(dummy.getNeedClientAuth());
        assertFalse(dummy.getWantClientAuth());
    }

    // -----------------------------------------------------------------
    // Utility to reach the private delegate field for verification
    // -----------------------------------------------------------------
    private Object getDelegate(SSLConfigurableServerSocket wrapper) {
        try {
            java.lang.reflect.Field f = SSLConfigurableServerSocket.class.getDeclaredField("delegate");
            f.setAccessible(true);
            return f.get(wrapper);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
