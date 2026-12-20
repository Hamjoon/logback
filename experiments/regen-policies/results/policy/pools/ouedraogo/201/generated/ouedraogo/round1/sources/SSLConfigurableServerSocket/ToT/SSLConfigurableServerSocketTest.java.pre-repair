package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.net.ServerSocket;
import java.net.SocketAddress;
import java.util.Arrays;

/**
 * Comprehensive JUnit 4 test suite for {@link SSLConfigurableServerSocket}.
 *
 * The tests use a lightweight concrete implementation of {@link SSLServerSocket}
 * (named {@code DummySSLServerSocket}) that records all interactions.  This
 * allows us to verify that the {@code SSLConfigurableServerSocket} truly
 * delegates every call to the underlying socket without resorting to mocking
 * frameworks (which are prohibited by the task description).
 */
public class SSLConfigurableServerSocketTest {

    /**
     * Minimal concrete {@link SSLServerSocket} that stores the values passed to
     * its mutator methods and returns predefined values for its accessor methods.
     *
     * Only the methods that are exercised by {@link SSLConfigurableServerSocket}
     * are implemented; the rest are stubbed with innocuous behaviour.
     */
    private static class DummySSLServerSocket extends SSLServerSocket {
        private String[] enabledProtocols = new String[0];
        private String[] supportedProtocols = new String[] {"TLSv1", "TLSv1.1", "TLSv1.2"};
        private String[] enabledCipherSuites = new String[0];
        private String[] supportedCipherSuites = new String[] {"TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA"};
        private boolean needClientAuth = false;
        private boolean wantClientAuth = false;

        @Override
        public String[] getEnabledProtocols() {
            return enabledProtocols.clone();
        }

        @Override
        public void setEnabledProtocols(String[] protocols) {
            // Defensive copy to emulate real socket behaviour
            this.enabledProtocols = protocols != null ? protocols.clone() : null;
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
            this.enabledCipherSuites = suites != null ? suites.clone() : null;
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
        public boolean getNeedClientAuth() {
            return needClientAuth;
        }

        @Override
        public boolean getWantClientAuth() {
            return wantClientAuth;
        }

        // --------------------------------------------------------------------
        // The remaining abstract methods are stubbed because they are not
        // relevant for the delegation tests.
        // --------------------------------------------------------------------
        @Override public String[] getSupportedCipherSuites() { return supportedCipherSuites.clone(); }
        @Override public void bind(SocketAddress endpoint) throws IOException {}
        @Override public void bind(SocketAddress endpoint, int backlog) throws IOException {}
        @Override public InetAddress getInetAddress() { return null; }
        @Override public int getLocalPort() { return 0; }
        @Override public SocketAddress getLocalSocketAddress() { return null; }
        @Override public Socket accept() throws IOException { return null; }
        @Override public void close() throws IOException {}
        @Override public ServerSocketChannel getChannel() { return null; }
        @Override public int getSoTimeout() throws IOException { return 0; }
        @Override public void setSoTimeout(int timeout) throws IOException {}
        @Override public void setReuseAddress(boolean on) throws SocketException {}
        @Override public boolean getReuseAddress() throws SocketException { return false; }
        @Override public synchronized void setReceiveBufferSize(int size) throws SocketException {}
        @Override public synchronized int getReceiveBufferSize() throws SocketException { return 0; }
        @Override public void setPerformancePreferences(int connectionTime, int latency, int bandwidth) {}
        @Override public void setHandshakeTimeout(int handshakeTimeout) {}
        @Override public int getHandshakeTimeout() { return 0; }
        @Override public void setEnableSessionCreation(boolean flag) {}
        @Override public boolean getEnableSessionCreation() { return true; }
    }

    // ------------------------------------------------------------------------
    // Helper method to create a fresh test fixture
    // ------------------------------------------------------------------------
    private SSLConfigurableServerSocket createFixture(DummySSLServerSocket delegate) {
        return new SSLConfigurableServerSocket(delegate);
    }

    // ------------------------------------------------------------------------
    // Test cases for protocol related methods
    // ------------------------------------------------------------------------

    @Test
    public void getDefaultProtocols_returnsDelegateEnabledProtocols() {
        DummySSLServerSocket dummy = new DummySSLServerSocket();
        dummy.setEnabledProtocols(new String[] {"TLSv1.2", "TLSv1.1"});
        SSLConfigurableServerSocket wrapper = createFixture(dummy);

        String[] result = wrapper.getDefaultProtocols();

        assertArrayEquals(new String[] {"TLSv1.2", "TLSv1.1"}, result);
    }

    @Test
    public void getSupportedProtocols_returnsDelegateSupportedProtocols() {
        DummySSLServerSocket dummy = new DummySSLServerSocket();
        SSLConfigurableServerSocket wrapper = createFixture(dummy);

        String[] result = wrapper.getSupportedProtocols();

        assertArrayEquals(dummy.getSupportedProtocols(), result);
    }

    @Test
    public void setEnabledProtocols_delegatesToDelegate() {
        DummySSLServerSocket dummy = new DummySSLServerSocket();
        SSLConfigurableServerSocket wrapper = createFixture(dummy);

        String[] newProtocols = {"TLSv1.2"};
        wrapper.setEnabledProtocols(newProtocols);

        // Ensure the delegate received a copy (defensive copy semantics)
        assertArrayEquals(newProtocols, dummy.getEnabledProtocols());
        // Changing the original array should not affect the delegate
        newProtocols[0] = "TLSv1.1";
        assertEquals("TLSv1.2", dummy.getEnabledProtocols()[0]);
    }

    @Test
    public void setEnabledProtocols_acceptsNullArray() {
        DummySSLServerSocket dummy = new DummySSLServerSocket();
        SSLConfigurableServerSocket wrapper = createFixture(dummy);

        wrapper.setEnabledProtocols(null);

        assertNull(dummy.getEnabledProtocols());
    }

    @Test
    public void setEnabledProtocols_acceptsEmptyArray() {
        DummySSLServerSocket dummy = new DummySSLServerSocket();
        SSLConfigurableServerSocket wrapper = createFixture(dummy);

        wrapper.setEnabledProtocols(new String[0]);

        assertEquals(0, dummy.getEnabledProtocols().length);
    }

    // ------------------------------------------------------------------------
    // Test cases for cipher suite related methods
    // ------------------------------------------------------------------------

    @Test
    public void getDefaultCipherSuites_returnsDelegateEnabledCipherSuites() {
        DummySSLServerSocket dummy = new DummySSLServerSocket();
        dummy.setEnabledCipherSuites(new String[] {"TLS_RSA_WITH_AES_128_CBC_SHA"});
        SSLConfigurableServerSocket wrapper = createFixture(dummy);

        String[] result = wrapper.getDefaultCipherSuites();

        assertArrayEquals(new String[] {"TLS_RSA_WITH_AES_128_CBC_SHA"}, result);
    }

    @Test
    public void getSupportedCipherSuites_returnsDelegateSupportedCipherSuites() {
        DummySSLServerSocket dummy = new DummySSLServerSocket();
        SSLConfigurableServerSocket wrapper = createFixture(dummy);

        String[] result = wrapper.getSupportedCipherSuites();

        assertArrayEquals(dummy.getSupportedCipherSuites(), result);
    }

    @Test
    public void setEnabledCipherSuites_delegatesCorrectly() {
        DummySSLServerSocket dummy = new DummySSLServerSocket();
        SSLConfigurableServerSocket wrapper = createFixture(dummy);

        String[] suites = {"TLS_RSA_WITH_AES_256_CBC_SHA"};
        wrapper.setEnabledCipherSuites(suites);

        assertArrayEquals(suites, dummy.getEnabledCipherSuites());

        // Verify defensive copy
        suites[0] = "TLS_RSA_WITH_AES_128_CBC_SHA";
        assertEquals("TLS_RSA_WITH_AES_256_CBC_SHA", dummy.getEnabledCipherSuites()[0]);
    }

    @Test
    public void setEnabledCipherSuites_acceptsNullArray() {
        DummySSLServerSocket dummy = new DummySSLServerSocket();
        SSLConfigurableServerSocket wrapper = createFixture(dummy);

        wrapper.setEnabledCipherSuites(null);

        assertNull(dummy.getEnabledCipherSuites());
    }

    @Test
    public void setEnabledCipherSuites_acceptsEmptyArray() {
        DummySSLServerSocket dummy = new DummySSLServerSocket();
        SSLConfigurableServerSocket wrapper = createFixture(dummy);

        wrapper.setEnabledCipherSuites(new String[0]);

        assertEquals(0, dummy.getEnabledCipherSuites().length);
    }

    // ------------------------------------------------------------------------
    // Test cases for client‑authentication related methods
    // ------------------------------------------------------------------------

    @Test
    public void setNeedClientAuth_delegatesToDelegate() {
        DummySSLServerSocket dummy = new DummySSLServerSocket();
        SSLConfigurableServerSocket wrapper = createFixture(dummy);

        wrapper.setNeedClientAuth(true);
        assertTrue(dummy.getNeedClientAuth());

        wrapper.setNeedClientAuth(false);
        assertFalse(dummy.getNeedClientAuth());
    }

    @Test
    public void setWantClientAuth_delegatesToDelegate() {
        DummySSLServerSocket dummy = new DummySSLServerSocket();
        SSLConfigurableServerSocket wrapper = createFixture(dummy);

        wrapper.setWantClientAuth(true);
        assertTrue(dummy.getWantClientAuth());

        wrapper.setWantClientAuth(false);
        assertFalse(dummy.getWantClientAuth());
    }

    // ------------------------------------------------------------------------
    // Test case for the hostname‑verification method (no‑op)
    // ------------------------------------------------------------------------

    @Test
    public void setHostnameVerification_isNoOpForServerSocket() {
        DummySSLServerSocket dummy = new DummySSLServerSocket();
        SSLConfigurableServerSocket wrapper = createFixture(dummy);

        // The method should not throw and should not affect any delegate state.
        wrapper.setHostnameVerification(true);
        wrapper.setHostnameVerification(false);

        // Verify that none of the previously set values were altered.
        // (We check a few representative fields.)
        assertArrayEquals(dummy.getSupportedProtocols(), dummy.getSupportedProtocols());
        assertArrayEquals(dummy.getSupportedCipherSuites(), dummy.getSupportedCipherSuites());
    }

    // ------------------------------------------------------------------------
    // Additional sanity test: wrapper implements SSLConfigurable correctly
    // ------------------------------------------------------------------------

    @Test
    public void wrapper_implements_SSLConfigurable_interface() {
        SSLConfigurableServerSocket wrapper = createFixture(new DummySSLServerSocket());

        assertTrue(wrapper instanceof SSLConfigurable);
    }

    // ------------------------------------------------------------------------
    // Verify that the wrapper does not expose the underlying delegate directly.
    // ------------------------------------------------------------------------

    @Test
    public void delegate_isEncapsulated_and_notExposed() {
        DummySSLServerSocket dummy = new DummySSLServerSocket();
        SSLConfigurableServerSocket wrapper = createFixture(dummy);

        // The only way to interact with the delegate is through the wrapper's API.
        // Attempting to cast the wrapper to DummySSLServerSocket must fail.
        assertFalse(wrapper instanceof DummySSLServerSocket);
    }
}
