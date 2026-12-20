package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import javax.net.ssl.*;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;

/**
 * JUnit‑4 test suite for {@link SSLConfigurableSocket}.
 *
 * The tests create a real {@link SSLSocket} instance using a
 * {@link SSLContext} with a permissive trust manager (so no external
 * resources are required).  No mocking frameworks are used – the
 * wrapper is exercised against an actual socket implementation.
 */
public class SSLConfigurableSocketTest {

    /** Helper method that builds an un‑connected SSLSocket for testing. */
    private SSLSocket createTestSSLSocket() throws Exception {
        SSLContext ctx = SSLContext.getInstance("TLS");
        // Trust manager that accepts any certificate – safe for unit tests.
        TrustManager[] trustAll = new TrustManager[]{
                new X509TrustManager() {
                    public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
                    public void checkClientTrusted(X509Certificate[] chain, String authType) { }
                    public void checkServerTrusted(X509Certificate[] chain, String authType) { }
                }
        };
        ctx.init(null, trustAll, new SecureRandom());
        // Create an *unconnected* socket – no network I/O will happen.
        return (SSLSocket) ctx.getSocketFactory().createSocket();
    }

    /* --------------------------------------------------------------------- */
    /* 1.  List of public methods (extracted from SSLConfigurableSocket)    */
    /* --------------------------------------------------------------------- */
    // public SSLConfigurableSocket(SSLSocket delegate)
    // public String[] getDefaultProtocols()
    // public String[] getSupportedProtocols()
    // public void setEnabledProtocols(String[] protocols)
    // public String[] getDefaultCipherSuites()
    // public String[] getSupportedCipherSuites()
    // public void setEnabledCipherSuites(String[] suites)
    // public void setNeedClientAuth(boolean state)
    // public void setWantClientAuth(boolean state)
    // public void setHostnameVerification(boolean hostnameVerification)

    /* --------------------------------------------------------------------- */
    /* 2.  Basic functionality tests                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetDefaultAndSupportedProtocols() throws Exception {
        SSLSocket socket = createTestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(socket);

        String[] enabled = wrapper.getDefaultProtocols();
        String[] supported = wrapper.getSupportedProtocols();

        assertNotNull("Enabled protocols must not be null", enabled);
        assertNotNull("Supported protocols must not be null", supported);
        assertTrue("There should be at least one enabled protocol", enabled.length > 0);
        assertTrue("Supported protocols must contain all enabled ones",
                asList(supported).containsAll(asList(enabled)));
    }

    @Test
    public void testSetEnabledProtocolsValid() throws Exception {
        SSLSocket socket = createTestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(socket);

        String[] original = wrapper.getDefaultProtocols();
        // Choose a subset (or the same array) – must be a protocol that the socket supports.
        String[] subset = new String[] { original[0] };
        wrapper.setEnabledProtocols(subset);

        assertArrayEquals("Enabled protocols should be updated to the subset", subset,
                wrapper.getDefaultProtocols());
    }

    @Test
    public void testGetDefaultAndSupportedCipherSuites() throws Exception {
        SSLSocket socket = createTestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(socket);

        String[] enabled = wrapper.getDefaultCipherSuites();
        String[] supported = wrapper.getSupportedCipherSuites();

        assertNotNull("Enabled cipher suites must not be null", enabled);
        assertNotNull("Supported cipher suites must not be null", supported);
        assertTrue("There should be at least one enabled cipher suite", enabled.length > 0);
        assertTrue("Supported suites must contain all enabled ones",
                asList(supported).containsAll(asList(enabled)));
    }

    @Test
    public void testSetEnabledCipherSuitesValid() throws Exception {
        SSLSocket socket = createTestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(socket);

        String[] original = wrapper.getDefaultCipherSuites();
        // Pick the first suite – guaranteed to be supported.
        String[] subset = new String[] { original[0] };
        wrapper.setEnabledCipherSuites(subset);

        assertArrayEquals("Enabled cipher suites should be updated to the subset", subset,
                wrapper.getDefaultCipherSuites());
    }

    @Test
    public void testSetNeedClientAuth() throws Exception {
        SSLSocket socket = createTestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(socket);

        wrapper.setNeedClientAuth(true);
        assertTrue("Socket should require client auth after setNeedClientAuth(true)",
                socket.getNeedClientAuth());

        wrapper.setNeedClientAuth(false);
        assertFalse("Socket should not require client auth after setNeedClientAuth(false)",
                socket.getNeedClientAuth());
    }

    @Test
    public void testSetWantClientAuth() throws Exception {
        SSLSocket socket = createTestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(socket);

        wrapper.setWantClientAuth(true);
        assertTrue("Socket should want client auth after setWantClientAuth(true)",
                socket.getWantClientAuth());

        wrapper.setWantClientAuth(false);
        assertFalse("Socket should not want client auth after setWantClientAuth(false)",
                socket.getWantClientAuth());
    }

    @Test
    public void testSetHostnameVerificationFalseDoesNotChangeParameters() throws Exception {
        SSLSocket socket = createTestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(socket);

        SSLParameters before = socket.getSSLParameters();
        String beforeAlgo = before.getEndpointIdentificationAlgorithm();

        wrapper.setHostnameVerification(false);

        SSLParameters after = socket.getSSLParameters();
        String afterAlgo = after.getEndpointIdentificationAlgorithm();

        assertEquals("Algorithm must stay unchanged when verification is disabled",
                beforeAlgo, afterAlgo);
    }

    @Test
    public void testSetHostnameVerificationTrueSetsAlgorithm() throws Exception {
        SSLSocket socket = createTestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(socket);

        // Ensure we start from a clean state
        SSLParameters params = socket.getSSLParameters();
        params.setEndpointIdentificationAlgorithm(null);
        socket.setSSLParameters(params);

        wrapper.setHostnameVerification(true);

        SSLParameters after = socket.getSSLParameters();
        assertEquals("Endpoint identification algorithm must be set to HTTPS",
                "HTTPS", after.getEndpointIdentificationAlgorithm());
    }

    /* --------------------------------------------------------------------- */
    /* 3.  Edge‑case and exception handling tests                            */
    /* --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testSetEnabledProtocolsNullThrows() throws Exception {
        SSLSocket socket = createTestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(socket);
        wrapper.setEnabledProtocols(null); // should throw IllegalArgumentException per SSLSocket spec
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetEnabledProtocolsUnsupportedValueThrows() throws Exception {
        SSLSocket socket = createTestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(socket);
        // Use a bogus protocol name that is guaranteed not to be supported.
        wrapper.setEnabledProtocols(new String[] { "NON_EXISTENT_PROTOCOL_12345" });
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetEnabledCipherSuitesNullThrows() throws Exception {
        SSLSocket socket = createTestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(socket);
        wrapper.setEnabledCipherSuites(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetEnabledCipherSuitesUnsupportedValueThrows() throws Exception {
        SSLSocket socket = createTestSSLSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(socket);
        wrapper.setEnabledCipherSuites(new String[] { "NON_EXISTENT_SUITE_ABC" });
    }

    /* --------------------------------------------------------------------- */
    /* Helper conversion method – makes the test code a bit cleaner            */
    /* --------------------------------------------------------------------- */
    private static java.util.List<String> asList(String[] array) {
        return java.util.Arrays.asList(array);
    }
}
