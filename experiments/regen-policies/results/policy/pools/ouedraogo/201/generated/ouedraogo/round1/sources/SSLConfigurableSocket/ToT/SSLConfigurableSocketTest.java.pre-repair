package ch.qos.logback.core.net.ssl;

import org.junit.Before;
import org.junit.Test;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLParameters;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SSLConfigurableSocketTest {

    private SSLConfigurableSocket configurableSocket;
    private SSLSocket delegate;

    /**
     * Creates a fresh, *unconnected* {@link SSLSocket} using a default {@link SSLContext}.
     * The socket is not linked to any remote host, which makes the test suite fast,
     * deterministic and free from external network dependencies.
     */
    @Before
    public void setUp() throws Exception {
        SSLContext ctx = SSLContext.getInstance("TLS");
        // Initialise with the default (null) key‑ and trust‑managers – this works for an
        // unconnected socket created solely for introspection.
        ctx.init(null, null, new SecureRandom());
        delegate = (SSLSocket) ctx.getSocketFactory().createSocket();
        configurableSocket = new SSLConfigurableSocket(delegate);
    }

    /* --------------------------------------------------------------
     *  Protocol related tests
     * -------------------------------------------------------------- */

    @Test
    public void testGetDefaultProtocols() {
        String[] enabled = delegate.getEnabledProtocols();
        assertArrayEquals(enabled, configurableSocket.getDefaultProtocols());
    }

    @Test
    public void testGetSupportedProtocols() {
        String[] supported = delegate.getSupportedProtocols();
        assertArrayEquals(supported, configurableSocket.getSupportedProtocols());
    }

    @Test
    public void testSetEnabledProtocols() {
        // Choose a protocol that is guaranteed to be supported by most JVMs.
        String[] protocols = new String[] { "TLSv1.2" };
        configurableSocket.setEnabledProtocols(protocols);
        assertArrayEquals(protocols, delegate.getEnabledProtocols());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetEnabledProtocols_NullArray_Throws() {
        configurableSocket.setEnabledProtocols(null);
    }

    @Test
    public void testSetEnabledProtocols_EmptyArray() {
        String[] empty = new String[0];
        configurableSocket.setEnabledProtocols(empty);
        assertArrayEquals(empty, delegate.getEnabledProtocols());
    }

    /* --------------------------------------------------------------
     *  Cipher suite related tests
     * -------------------------------------------------------------- */

    @Test
    public void testGetDefaultCipherSuites() {
        String[] enabled = delegate.getEnabledCipherSuites();
        assertArrayEquals(enabled, configurableSocket.getDefaultCipherSuites());
    }

    @Test
    public void testGetSupportedCipherSuites() {
        String[] supported = delegate.getSupportedCipherSuites();
        assertArrayEquals(supported, configurableSocket.getSupportedCipherSuites());
    }

    @Test
    public void testSetEnabledCipherSuites() {
        // Pick the first supported suite – it must be accepted.
        String[] suites = new String[] { delegate.getSupportedCipherSuites()[0] };
        configurableSocket.setEnabledCipherSuites(suites);
        assertArrayEquals(suites, delegate.getEnabledCipherSuites());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetEnabledCipherSuites_NullArray_Throws() {
        configurableSocket.setEnabledCipherSuites(null);
    }

    @Test
    public void testSetEnabledCipherSuites_EmptyArray() {
        String[] empty = new String[0];
        configurableSocket.setEnabledCipherSuites(empty);
        assertArrayEquals(empty, delegate.getEnabledCipherSuites());
    }

    /* --------------------------------------------------------------
     *  Client‑authentication related tests
     * -------------------------------------------------------------- */

    @Test
    public void testSetNeedClientAuth_True() {
        configurableSocket.setNeedClientAuth(true);
        assertTrue(delegate.getNeedClientAuth());
    }

    @Test
    public void testSetNeedClientAuth_False() {
        // first enable, then disable – we must see the change.
        configurableSocket.setNeedClientAuth(true);
        configurableSocket.setNeedClientAuth(false);
        assertFalse(delegate.getNeedClientAuth());
    }

    @Test
    public void testSetWantClientAuth_True() {
        configurableSocket.setWantClientAuth(true);
        assertTrue(delegate.getWantClientAuth());
    }

    @Test
    public void testSetWantClientAuth_False() {
        configurableSocket.setWantClientAuth(true);
        configurableSocket.setWantClientAuth(false);
        assertFalse(delegate.getWantClientAuth());
    }

    /* --------------------------------------------------------------
     *  Hostname verification tests
     * -------------------------------------------------------------- */

    @Test
    public void testSetHostnameVerification_Enabled() {
        // At start the endpoint identification algorithm should be null.
        SSLParameters before = delegate.getSSLParameters();
        assertNull(before.getEndpointIdentificationAlgorithm());

        configurableSocket.setHostnameVerification(true);

        SSLParameters after = delegate.getSSLParameters();
        assertThat(after.getEndpointIdentificationAlgorithm(), is("HTTPS"));
    }

    @Test
    public void testSetHostnameVerification_Disabled_NoChange() {
        // Pre‑set a non‑null algorithm to ensure the method truly does nothing.
        SSLParameters pre = delegate.getSSLParameters();
        pre.setEndpointIdentificationAlgorithm("HTTPS");
        delegate.setSSLParameters(pre);

        configurableSocket.setHostnameVerification(false);

        SSLParameters after = delegate.getSSLParameters();
        // The algorithm must remain unchanged.
        assertThat(after.getEndpointIdentificationAlgorithm(), is("HTTPS"));
    }

    @Test
    public void testSetHostnameVerification_EnabledIdempotent() {
        // Call twice – the algorithm should stay "HTTPS" and not be duplicated or cleared.
        configurableSocket.setHostnameVerification(true);
        SSLParameters first = delegate.getSSLParameters();
        assertThat(first.getEndpointIdentificationAlgorithm(), is("HTTPS"));

        configurableSocket.setHostnameVerification(true);
        SSLParameters second = delegate.getSSLParameters();
        assertThat(second.getEndpointIdentificationAlgorithm(), is("HTTPS"));
    }
}
