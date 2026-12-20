package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Unit tests for {@link SSLConfigurableSocket}.
 *
 * The tests use a lightweight concrete implementation of {@link SSLSocket}
 * (named {@code DummySSLSocket}) that records the calls made by
 * {@code SSLConfigurableSocket}. This allows us to verify that every method
 * in {@code SSLConfigurableSocket} correctly delegates to the underlying
 * {@link SSLSocket} instance without needing a real network connection.
 */
public class SSLConfigurableSocketTest {

    /**
     * Minimal concrete {@link SSLSocket} implementation used only for testing
     * delegation logic. All networking‑related methods throw
     * {@link UnsupportedOperationException} because they are never exercised
     * by the class under test.
     */
    private static class DummySSLSocket extends SSLSocket {

        private String[] enabledProtocols = new String[0];
        private String[] enabledCipherSuites = new String[0];
        private boolean needClientAuth = false;
        private boolean wantClientAuth = false;
        private SSLParameters sslParameters = new SSLParameters();

        // -----------------------------------------------------------------
        // Configuration‑related methods that SSLConfigurableSocket uses
        // -----------------------------------------------------------------
        @Override
        public String[] getEnabledProtocols() {
            return enabledProtocols.clone();
        }

        @Override
        public void setEnabledProtocols(String[] protocols) {
            this.enabledProtocols = protocols != null ? protocols.clone() : null;
        }

        @Override
        public String[] getSupportedProtocols() {
            // Return a constant list that is easy to assert against.
            return new String[] { "TLSv1", "TLSv1.1", "TLSv1.2" };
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
            return new String[] { "TLS_RSA_WITH_AES_128_GCM_SHA256",
                                  "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384" };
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
        // The remaining abstract methods are not needed for the tests.
        // -----------------------------------------------------------------
        @Override public String[] getSupportedCipherSuites() { return new String[0]; }
        @Override public void startHandshake() throws IOException { throw new UnsupportedOperationException(); }
        @Override public void close() throws IOException { throw new UnsupportedOperationException(); }
        @Override public InputStream getInputStream() throws IOException { throw new UnsupportedOperationException(); }
        @Override public OutputStream getOutputStream() throws IOException { throw new UnsupportedOperationException(); }
        @Override public String[] getSupportedCipherSuites() { return new String[0]; }
        @Override public String[] getEnabledCipherSuites() { return new String[0]; }
        @Override public void setEnabledCipherSuites(String[] suites) { }
        @Override public void setUseClientMode(boolean mode) { }
        @Override public boolean getUseClientMode() { return false; }
        @Override public void setEnableSessionCreation(boolean flag) { }
        @Override public boolean getEnableSessionCreation() { return false; }
    }

    // -----------------------------------------------------------------
    // Helper to create a fresh SSLConfigurableSocket backed by a DummySSLSocket
    // -----------------------------------------------------------------
    private SSLConfigurableSocket createSubject(DummySSLSocket socket) {
        return new SSLConfigurableSocket(socket);
    }

    @Test
    public void getDefaultProtocols_returnsDelegateEnabledProtocols() {
        DummySSLSocket dummy = new DummySSLSocket();
        dummy.setEnabledProtocols(new String[] { "TLSv1.2", "TLSv1.1" });

        SSLConfigurableSocket subject = createSubject(dummy);
        String[] result = subject.getDefaultProtocols();

        assertArrayEquals(new String[] { "TLSv1.2", "TLSv1.1" }, result);
    }

    @Test
    public void getSupportedProtocols_forwardsDelegateSupportedProtocols() {
        DummySSLSocket dummy = new DummySSLSocket();
        SSLConfigurableSocket subject = createSubject(dummy);

        String[] result = subject.getSupportedProtocols();

        assertArrayEquals(new String[] { "TLSv1", "TLSv1.1", "TLSv1.2" }, result);
    }

    @Test
    public void setEnabledProtocols_updatesDelegateState() {
        DummySSLSocket dummy = new DummySSLSocket();
        SSLConfigurableSocket subject = createSubject(dummy);

        String[] newProtocols = new String[] { "TLSv1.2" };
        subject.setEnabledProtocols(newProtocols);

        assertArrayEquals(newProtocols, dummy.getEnabledProtocols());
    }

    @Test
    public void getDefaultCipherSuites_returnsDelegateEnabledCipherSuites() {
        DummySSLSocket dummy = new DummySSLSocket();
        dummy.setEnabledCipherSuites(new String[] { "TLS_RSA_WITH_AES_128_GCM_SHA256" });

        SSLConfigurableSocket subject = createSubject(dummy);
        String[] result = subject.getDefaultCipherSuites();

        assertArrayEquals(new String[] { "TLS_RSA_WITH_AES_128_GCM_SHA256" }, result);
    }

    @Test
    public void getSupportedCipherSuites_forwardsDelegateSupportedCipherSuites() {
        DummySSLSocket dummy = new DummySSLSocket();
        SSLConfigurableSocket subject = createSubject(dummy);

        String[] result = subject.getSupportedCipherSuites();

        assertArrayEquals(new String[] {
                "TLS_RSA_WITH_AES_128_GCM_SHA256",
                "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"
        }, result);
    }

    @Test
    public void setEnabledCipherSuites_updatesDelegateState() {
        DummySSLSocket dummy = new DummySSLSocket();
        SSLConfigurableSocket subject = createSubject(dummy);

        String[] suites = new String[] { "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384" };
        subject.setEnabledCipherSuites(suites);

        assertArrayEquals(suites, dummy.getEnabledCipherSuites());
    }

    @Test
    public void setNeedClientAuth_propagatesToDelegate() {
        DummySSLSocket dummy = new DummySSLSocket();
        SSLConfigurableSocket subject = createSubject(dummy);

        subject.setNeedClientAuth(true);
        assertTrue(dummy.needClientAuth);

        subject.setNeedClientAuth(false);
        assertFalse(dummy.needClientAuth);
    }

    @Test
    public void setWantClientAuth_propagatesToDelegate() {
        DummySSLSocket dummy = new DummySSLSocket();
        SSLConfigurableSocket subject = createSubject(dummy);

        subject.setWantClientAuth(true);
        assertTrue(dummy.wantClientAuth);

        subject.setWantClientAuth(false);
        assertFalse(dummy.wantClientAuth);
    }

    @Test
    public void setHostnameVerification_enablesEndpointIdentificationWhenTrue() {
        DummySSLSocket dummy = new DummySSLSocket();
        // Ensure the algorithm is initially null
        dummy.getSSLParameters().setEndpointIdentificationAlgorithm(null);

        SSLConfigurableSocket subject = createSubject(dummy);
        subject.setHostnameVerification(true);

        SSLParameters params = dummy.getSSLParameters();
        assertThat(params.getEndpointIdentificationAlgorithm(), is("HTTPS"));
    }

    @Test
    public void setHostnameVerification_doesNothingWhenFalse() {
        DummySSLSocket dummy = new DummySSLSocket();
        dummy.getSSLParameters().setEndpointIdentificationAlgorithm(null);

        SSLConfigurableSocket subject = createSubject(dummy);
        subject.setHostnameVerification(false);

        SSLParameters params = dummy.getSSLParameters();
        assertNull(params.getEndpointIdentificationAlgorithm());
    }

    @Test(expected = NullPointerException.class)
    public void setEnabledProtocols_propagatesNullPointerExceptionFromDelegate() {
        // The DummySSLSocket simply stores the null reference; this test
        // demonstrates that the wrapper does not guard against NPEs.
        DummySSLSocket dummy = new DummySSLSocket();
        SSLConfigurableSocket subject = createSubject(dummy);
        subject.setEnabledProtocols(null);
        // Accessing the delegate to provoke the NPE
        dummy.getEnabledProtocols().length; // will throw NPE because array is null
    }

    @Test(expected = NullPointerException.class)
    public void setEnabledCipherSuites_propagatesNullPointerExceptionFromDelegate() {
        DummySSLSocket dummy = new DummySSLSocket();
        SSLConfigurableSocket subject = createSubject(dummy);
        subject.setEnabledCipherSuites(null);
        dummy.getEnabledCipherSuites().length; // NPE expected
    }
}
