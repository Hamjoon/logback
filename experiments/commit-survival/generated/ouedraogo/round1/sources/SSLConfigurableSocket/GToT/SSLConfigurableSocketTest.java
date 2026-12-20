package ch.qos.logback.core.net.ssl;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLParameters;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SSLConfigurableSocketTest {

    private SSLSocket delegate;
    private SSLConfigurableSocket socket;

    @Before
    public void setUp() throws Exception {
        // Obtain the default SSLContext (no need for a real connection)
        SSLContext sslContext = SSLContext.getDefault();
        // The socket is created un‑connected; this is sufficient for the delegated calls we test.
        delegate = (SSLSocket) sslContext.getSocketFactory().createSocket();
        socket = new SSLConfigurableSocket(delegate);
    }

    @After
    public void tearDown() throws Exception {
        if (delegate != null && !delegate.isClosed()) {
            delegate.close();
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for protocol related methods                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetDefaultProtocols() {
        String[] expected = delegate.getEnabledProtocols();
        String[] actual = socket.getDefaultProtocols();
        assertArrayEquals("Default protocols should be delegated correctly", expected, actual);
    }

    @Test
    public void testGetSupportedProtocols() {
        String[] expected = delegate.getSupportedProtocols();
        String[] actual = socket.getSupportedProtocols();
        assertArrayEquals("Supported protocols should be delegated correctly", expected, actual);
    }

    @Test
    public void testSetEnabledProtocols_ValidProtocols() {
        // Use a protocol that is certainly supported (first one from the supported list)
        String[] supported = delegate.getSupportedProtocols();
        assertTrue("There must be at least one supported protocol", supported.length > 0);
        String[] toEnable = new String[] { supported[0] };

        socket.setEnabledProtocols(toEnable);
        assertArrayEquals("Enabled protocols should be updated on the delegate",
                toEnable, delegate.getEnabledProtocols());
    }

    @Test(expected = NullPointerException.class)
    public void testSetEnabledProtocols_NullArray() {
        socket.setEnabledProtocols(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetEnabledProtocols_UnsupportedProtocol() {
        // Choose a string that is very unlikely to be a real protocol
        String[] bogus = new String[] { "TLS_FOO_BAR" };
        socket.setEnabledProtocols(bogus);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for cipher‑suite related methods                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetDefaultCipherSuites() {
        String[] expected = delegate.getEnabledCipherSuites();
        String[] actual = socket.getDefaultCipherSuites();
        assertArrayEquals("Default cipher suites should be delegated correctly", expected, actual);
    }

    @Test
    public void testGetSupportedCipherSuites() {
        String[] expected = delegate.getSupportedCipherSuites();
        String[] actual = socket.getSupportedCipherSuites();
        assertArrayEquals("Supported cipher suites should be delegated correctly", expected, actual);
    }

    @Test
    public void testSetEnabledCipherSuites_ValidSuites() {
        String[] supported = delegate.getSupportedCipherSuites();
        assertTrue("There must be at least one supported cipher suite", supported.length > 0);
        String[] toEnable = new String[] { supported[0] };

        socket.setEnabledCipherSuites(toEnable);
        assertArrayEquals("Enabled cipher suites should be updated on the delegate",
                toEnable, delegate.getEnabledCipherSuites());
    }

    @Test(expected = NullPointerException.class)
    public void testSetEnabledCipherSuites_NullArray() {
        socket.setEnabledCipherSuites(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetEnabledCipherSuites_UnsupportedSuite() {
        String[] bogus = new String[] { "TLS_FAKE_SUITE" };
        socket.setEnabledCipherSuites(bogus);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for client‑authentication configuration                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetNeedClientAuth() {
        socket.setNeedClientAuth(true);
        assertTrue("needClientAuth should be true after setting true", delegate.getNeedClientAuth());

        socket.setNeedClientAuth(false);
        assertFalse("needClientAuth should be false after setting false", delegate.getNeedClientAuth());
    }

    @Test
    public void testSetWantClientAuth() {
        socket.setWantClientAuth(true);
        assertTrue("wantClientAuth should be true after setting true", delegate.getWantClientAuth());

        socket.setWantClientAuth(false);
        assertFalse("wantClientAuth should be false after setting false", delegate.getWantClientAuth());
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for hostname verification handling                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetHostnameVerification_DisabledDoesNotChangeParameters() {
        SSLParameters before = delegate.getSSLParameters();
        // Clone to avoid reference equality issues
        SSLParameters copyBefore = cloneSSLParameters(before);

        socket.setHostnameVerification(false);

        SSLParameters after = delegate.getSSLParameters();
        assertEquals("Endpoint identification algorithm must stay unchanged when disabled",
                copyBefore.getEndpointIdentificationAlgorithm(),
                after.getEndpointIdentificationAlgorithm());
    }

    @Test
    public void testSetHostnameVerification_EnabledSetsHTTPSAlgorithm() {
        // Ensure we start from a clean state (no algorithm)
        SSLParameters before = delegate.getSSLParameters();
        before.setEndpointIdentificationAlgorithm(null);
        delegate.setSSLParameters(before);

        socket.setHostnameVerification(true);

        SSLParameters after = delegate.getSSLParameters();
        assertEquals("Endpoint identification algorithm must be set to HTTPS when enabled",
                "HTTPS", after.getEndpointIdentificationAlgorithm());
    }

    /* ---------------------------------------------------------------------- */
    /*  Helper methods                                                        */
    /* ---------------------------------------------------------------------- */

    private SSLParameters cloneSSLParameters(SSLParameters original) {
        SSLParameters clone = new SSLParameters();
        clone.setCipherSuites(original.getCipherSuites());
        clone.setProtocols(original.getProtocols());
        clone.setServerNames(original.getServerNames());
        clone.setSNIMatchers(original.getSNIMatchers());
        clone.setAlgorithmConstraints(original.getAlgorithmConstraints());
        clone.setEndpointIdentificationAlgorithm(original.getEndpointIdentificationAlgorithm());
        clone.setNeedClientAuth(original.getNeedClientAuth());
        clone.setWantClientAuth(original.getWantClientAuth());
        return clone;
    }
}
