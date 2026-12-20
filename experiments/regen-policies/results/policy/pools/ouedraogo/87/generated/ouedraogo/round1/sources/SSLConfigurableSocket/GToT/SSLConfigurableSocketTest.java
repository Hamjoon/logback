package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;

/**
 * JUnit‑4 test suite for {@link SSLConfigurableSocket}.
 *
 * The tests use a lightweight concrete implementation of {@link javax.net.ssl.SSLSocket}
 * (named {@code StubSSLSocket}) that records the values passed to it.  This satisfies the
 * requirement to avoid mocking frameworks while still exercising the delegation logic
 * of {@code SSLConfigurableSocket}.
 */
public class SSLConfigurableSocketTest {

    /* -------------------------------------------------------------
     *  A very small concrete SSLSocket implementation used only for
     *  testing the delegation performed by SSLConfigurableSocket.
     * ------------------------------------------------------------- */
    private static class StubSSLSocket extends javax.net.ssl.SSLSocket {

        private String[] enabledProtocols = new String[] {"TLSv1.2"};
        private String[] enabledCipherSuites = new String[] {"TLS_RSA_WITH_AES_128_CBC_SHA"};
        private boolean needClientAuth = false;
        private boolean wantClientAuth = false;
        private SSLParameters sslParameters = new SSLParameters();

        /* ---------- getters / setters used by the wrapper ---------- */
        @Override
        public String[] getEnabledProtocols() {
            return enabledProtocols.clone();
        }

        @Override
        public void setEnabledProtocols(String[] protocols) {
            if (protocols == null) {
                throw new NullPointerException("protocols is null");
            }
            // store a defensive copy
            enabledProtocols = protocols.clone();
        }

        @Override
        public String[] getSupportedProtocols() {
            return new String[] {"SSLv3", "TLSv1", "TLSv1.1", "TLSv1.2"};
        }

        @Override
        public String[] getEnabledCipherSuites() {
            return enabledCipherSuites.clone();
        }

        @Override
        public void setEnabledCipherSuites(String[] suites) {
            if (suites == null) {
                throw new NullPointerException("cipher suites is null");
            }
            enabledCipherSuites = suites.clone();
        }

        @Override
        public String[] getSupportedCipherSuites() {
            return new String[] {
                    "TLS_RSA_WITH_AES_128_CBC_SHA",
                    "TLS_RSA_WITH_AES_256_CBC_SHA"
            };
        }

        @Override
        public void setNeedClientAuth(boolean state) {
            needClientAuth = state;
        }

        @Override
        public boolean getNeedClientAuth() {
            return needClientAuth;
        }

        @Override
        public void setWantClientAuth(boolean state) {
            wantClientAuth = state;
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
                throw new NullPointerException("SSLParameters is null");
            }
            // keep a reference – the test checks the algorithm later
            this.sslParameters = params;
        }

        /* ---------- The remaining abstract methods are not needed -----
         *  for the delegation tests; they are implemented as stubs.
         */
        @Override public String[] getSupportedCipherSuites() { return new String[0]; }
        @Override public String[] getEnabledCipherSuites() { return new String[0]; }
        @Override public void setEnabledCipherSuites(String[] suites) {}
        @Override public void startHandshake() {}
        @Override public void close() {}
        @Override public java.io.InputStream getInputStream() { return null; }
        @Override public java.io.OutputStream getOutputStream() { return null; }
        @Override public java.net.InetAddress getInetAddress() { return null; }
        @Override public java.net.InetAddress getLocalAddress() { return null; }
        @Override public int getPort() { return 0; }
        @Override public int getLocalPort() { return 0; }
        @Override public java.net.SocketAddress getRemoteSocketAddress() { return null; }
        @Override public java.net.SocketAddress getLocalSocketAddress() { return null; }
        @Override public java.net.SocketChannel getChannel() { return null; }
        @Override public java.nio.channels.SocketChannel getChannel() { return null; }
        @Override public boolean getTcpNoDelay() { return false; }
        @Override public void setTcpNoDelay(boolean on) {}
        @Override public void setPerformancePreferences(int connectionTime, int latency, int bandwidth) {}
        @Override public int getSendBufferSize() { return 0; }
        @Override public void setSendBufferSize(int size) {}
        @Override public int getReceiveBufferSize() { return 0; }
        @Override public void setReceiveBufferSize(int size) {}
        @Override public void setKeepAlive(boolean on) {}
        @Override public boolean getKeepAlive() { return false; }
        @Override public void setTrafficClass(int tc) {}
        @Override public int getTrafficClass() { return 0; }
        @Override public void setReuseAddress(boolean on) {}
        @Override public boolean getReuseAddress() { return false; }
        @Override public void setSoLinger(boolean on, int linger) {}
        @Override public int getSoLinger() { return 0; }
        @Override public void setOOBInline(boolean on) {}
        @Override public boolean getOOBInline() { return false; }
        @Override public void sendUrgentData(int data) {}
        @Override public void setSoTimeout(int timeout) {}
        @Override public int getSoTimeout() { return 0; }
        @Override public void setSendBufferSize(int size) {}
        @Override public void setReceiveBufferSize(int size) {}
        @Override public void setKeepAlive(boolean on) {}
        @Override public void setTcpNoDelay(boolean on) {}
        @Override public void shutdownInput() {}
        @Override public void shutdownOutput() {}
        @Override public java.lang.String toString() { return "StubSSLSocket"; }
        @Override public java.net.SocketAddress getRemoteSocketAddress() { return null; }
        @Override public java.net.SocketAddress getLocalSocketAddress() { return null; }
        @Override public java.nio.channels.SocketChannel getChannel() { return null; }
        @Override public boolean isConnected() { return true; }
        @Override public boolean isBound() { return true; }
        @Override public boolean isClosed() { return false; }
        @Override public boolean isInputShutdown() { return false; }
        @Override public boolean isOutputShutdown() { return false; }
    }

    /* -------------------------------------------------------------
     *  Helper method to create a fresh SSLConfigurableSocket for each test
     * ------------------------------------------------------------- */
    private SSLConfigurableSocket newWrapper() {
        return new SSLConfigurableSocket(new StubSSLSocket());
    }

    /* ====================  Basic delegation tests  ==================== */

    @Test
    public void getDefaultProtocols_returnsDelegateValue() {
        SSLConfigurableSocket wrapper = newWrapper();
        String[] protocols = wrapper.getDefaultProtocols();
        assertArrayEquals(new String[] {"TLSv1.2"}, protocols);
    }

    @Test
    public void getSupportedProtocols_returnsDelegateValue() {
        SSLConfigurableSocket wrapper = newWrapper();
        String[] supported = wrapper.getSupportedProtocols();
        assertThat(supported, arrayContainingInAnyOrder("SSLv3", "TLSv1", "TLSv1.1", "TLSv1.2"));
    }

    @Test
    public void setEnabledProtocols_delegatesArrayCorrectly() {
        SSLConfigurableSocket wrapper = newWrapper();
        String[] newProtocols = new String[] {"TLSv1.1", "TLSv1.2"};
        wrapper.setEnabledProtocols(newProtocols);

        // retrieve again via the delegate to verify the change
        String[] after = wrapper.getDefaultProtocols();
        assertArrayEquals(newProtocols, after);
    }

    @Test
    public void getDefaultCipherSuites_returnsDelegateValue() {
        SSLConfigurableSocket wrapper = newWrapper();
        String[] suites = wrapper.getDefaultCipherSuites();
        assertArrayEquals(new String[] {"TLS_RSA_WITH_AES_128_CBC_SHA"}, suites);
    }

    @Test
    public void getSupportedCipherSuites_returnsDelegateValue() {
        SSLConfigurableSocket wrapper = newWrapper();
        String[] supported = wrapper.getSupportedCipherSuites();
        assertThat(supported, arrayContainingInAnyOrder(
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"));
    }

    @Test
    public void setEnabledCipherSuites_delegatesArrayCorrectly() {
        SSLConfigurableSocket wrapper = newWrapper();
        String[] newSuites = new String[] {"TLS_RSA_WITH_AES_256_CBC_SHA"};
        wrapper.setEnabledCipherSuites(newSuites);

        String[] after = wrapper.getDefaultCipherSuites();
        assertArrayEquals(newSuites, after);
    }

    @Test
    public void setNeedClientAuth_delegatesBoolean() {
        StubSSLSocket stub = new StubSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(stub);
        wrapper.setNeedClientAuth(true);
        assertTrue(stub.getNeedClientAuth());

        wrapper.setNeedClientAuth(false);
        assertFalse(stub.getNeedClientAuth());
    }

    @Test
    public void setWantClientAuth_delegatesBoolean() {
        StubSSLSocket stub = new StubSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(stub);
        wrapper.setWantClientAuth(true);
        assertTrue(stub.getWantClientAuth());

        wrapper.setWantClientAuth(false);
        assertFalse(stub.getWantClientAuth());
    }

    @Test
    public void setHostnameVerification_true_enablesHttpsAlgorithm() {
        StubSSLSocket stub = new StubSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(stub);
        wrapper.setHostnameVerification(true);

        SSLParameters params = stub.getSSLParameters();
        assertEquals("HTTPS", params.getEndpointIdentificationAlgorithm());
    }

    @Test
    public void setHostnameVerification_false_doesNotChangeParameters() {
        StubSSLSocket stub = new StubSSLSocket();
        // preset a non‑null algorithm to detect any unwanted change
        SSLParameters pre = new SSLParameters();
        pre.setEndpointIdentificationAlgorithm("NONE");
        stub.setSSLParameters(pre);

        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(stub);
        wrapper.setHostnameVerification(false);

        SSLParameters after = stub.getSSLParameters();
        // algorithm must stay exactly as we set it before
        assertEquals("NONE", after.getEndpointIdentificationAlgorithm());
    }

    /* ====================  Edge‑case / exception tests  ==================== */

    @Test(expected = NullPointerException.class)
    public void setEnabledProtocols_nullArray_throwsNPE() {
        SSLConfigurableSocket wrapper = newWrapper();
        wrapper.setEnabledProtocols(null);
    }

    @Test(expected = NullPointerException.class)
    public void setEnabledCipherSuites_nullArray_throwsNPE() {
        SSLConfigurableSocket wrapper = newWrapper();
        wrapper.setEnabledCipherSuites(null);
    }

    @Test
    public void setEnabledProtocols_emptyArray_isAccepted() {
        SSLConfigurableSocket wrapper = newWrapper();
        wrapper.setEnabledProtocols(new String[0]);

        // The stub simply stores the empty array; we verify that no exception is thrown
        assertEquals(0, wrapper.getDefaultProtocols().length);
    }

    @Test
    public void setEnabledCipherSuites_emptyArray_isAccepted() {
        SSLConfigurableSocket wrapper = newWrapper();
        wrapper.setEnabledCipherSuites(new String[0]);

        assertEquals(0, wrapper.getDefaultCipherSuites().length);
    }

    @Test
    public void setHostnameVerification_true_multipleCalls_idempotent() {
        StubSSLSocket stub = new StubSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(stub);

        wrapper.setHostnameVerification(true);
        SSLParameters first = stub.getSSLParameters();

        wrapper.setHostnameVerification(true);
        SSLParameters second = stub.getSSLParameters();

        // Both invocations must result in the same algorithm value and the same object reference
        assertSame(first, second);
        assertEquals("HTTPS", second.getEndpointIdentificationAlgorithm());
    }
}
