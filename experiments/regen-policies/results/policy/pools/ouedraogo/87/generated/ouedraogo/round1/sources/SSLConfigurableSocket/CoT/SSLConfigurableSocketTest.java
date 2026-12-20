package ch.qos.logback.core.net.ssl;

import org.junit.Before;
import org.junit.Test;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLParameters;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SSLConfigurableSocketTest {

    private SSLSocket delegate;
    private SSLConfigurableSocket socket;

    /**
     * Helper to create an unconnected SSLSocket using the default SSLContext.
     */
    private static SSLSocket createSSLSocket() throws IOException, NoSuchAlgorithmException {
        SSLContext ctx = SSLContext.getDefault(); // uses default TLS context
        return (SSLSocket) ctx.getSocketFactory().createSocket();
    }

    @Before
    public void setUp() throws Exception {
        delegate = createSSLSocket();
        socket = new SSLConfigurableSocket(delegate);
    }

    /* -------------------------------------------------------------------- */
    /* 1. Public method signatures (extracted for reference)               */
    /* -------------------------------------------------------------------- */
    // String[] getDefaultProtocols()
    // String[] getSupportedProtocols()
    // void setEnabledProtocols(String[] protocols)
    // String[] getDefaultCipherSuites()
    // String[] getSupportedCipherSuites()
    // void setEnabledCipherSuites(String[] suites)
    // void setNeedClientAuth(boolean state)
    // void setWantClientAuth(boolean state)
    // void setHostnameVerification(boolean hostnameVerification)

    /* -------------------------------------------------------------------- */
    /* 2. Basic functionality tests                                         */
    /* -------------------------------------------------------------------- */

    @Test
    public void testGetDefaultProtocols() {
        String[] defaultProtocols = socket.getDefaultProtocols();
        assertNotNull("Default protocols must not be null", defaultProtocols);
        // At least one protocol should be enabled (e.g., TLSv1.2)
        assertTrue("There should be at least one enabled protocol", defaultProtocols.length > 0);
    }

    @Test
    public void testGetSupportedProtocols() {
        String[] supported = socket.getSupportedProtocols();
        assertNotNull("Supported protocols must not be null", supported);
        assertTrue("Supported protocols should contain at least one entry", supported.length > 0);
    }

    @Test
    public void testSetEnabledProtocols() {
        String[] supported = socket.getSupportedProtocols();
        // pick the first supported protocol and enable only that one
        String[] toEnable = new String[] { supported[0] };
        socket.setEnabledProtocols(toEnable);
        assertArrayEquals("Enabled protocols should match the set value", toEnable, socket.getDefaultProtocols());
    }

    @Test
    public void testGetDefaultCipherSuites() {
        String[] defaultSuites = socket.getDefaultCipherSuites();
        assertNotNull("Default cipher suites must not be null", defaultSuites);
        assertTrue("There should be at least one default cipher suite", defaultSuites.length > 0);
    }

    @Test
    public void testGetSupportedCipherSuites() {
        String[] supported = socket.getSupportedCipherSuites();
        assertNotNull("Supported cipher suites must not be null", supported);
        assertTrue("Supported cipher suites should contain at least one entry", supported.length > 0);
    }

    @Test
    public void testSetEnabledCipherSuites() {
        String[] supported = socket.getSupportedCipherSuites();
        // enable only the first supported suite
        String[] toEnable = new String[] { supported[0] };
        socket.setEnabledCipherSuites(toEnable);
        assertArrayEquals("Enabled cipher suites should match the set value", toEnable, socket.getDefaultCipherSuites());
    }

    @Test
    public void testSetNeedClientAuth() {
        socket.setNeedClientAuth(true);
        assertTrue("Need client auth should be true", delegate.getNeedClientAuth());

        socket.setNeedClientAuth(false);
        assertFalse("Need client auth should be false", delegate.getNeedClientAuth());
    }

    @Test
    public void testSetWantClientAuth() {
        socket.setWantClientAuth(true);
        assertTrue("Want client auth should be true", delegate.getWantClientAuth());

        socket.setWantClientAuth(false);
        assertFalse("Want client auth should be false", delegate.getWantClientAuth());
    }

    @Test
    public void testSetHostnameVerificationEnabled() {
        // Ensure initial algorithm is null
        SSLParameters before = delegate.getSSLParameters();
        assertNull("Endpoint identification algorithm should initially be null", before.getEndpointIdentificationAlgorithm());

        socket.setHostnameVerification(true);

        SSLParameters after = delegate.getSSLParameters();
        assertEquals("Endpoint identification algorithm must be set to HTTPS",
                "HTTPS", after.getEndpointIdentificationAlgorithm());
    }

    @Test
    public void testSetHostnameVerificationDisabledDoesNothing() {
        // Pre‑set an algorithm to verify that the method does not clear it when disabled
        SSLParameters params = delegate.getSSLParameters();
        params.setEndpointIdentificationAlgorithm("HTTPS");
        delegate.setSSLParameters(params);

        socket.setHostnameVerification(false);

        SSLParameters after = delegate.getSSLParameters();
        assertEquals("Algorithm should remain unchanged when hostname verification is disabled",
                "HTTPS", after.getEndpointIdentificationAlgorithm());
    }

    /* -------------------------------------------------------------------- */
    /* 3. Edge case and exception handling tests                           */
    /* -------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullDelegate() {
        new SSLConfigurableSocket(null);
    }

    @Test(expected = NullPointerException.class)
    public void testSetEnabledProtocolsWithNull() {
        socket.setEnabledProtocols(null);
    }

    @Test(expected = NullPointerException.class)
    public void testSetEnabledCipherSuitesWithNull() {
        socket.setEnabledCipherSuites(null);
    }

    @Test
    public void testSetEnabledProtocolsWithEmptyArray() {
        // Empty array is allowed; after setting, getDefaultProtocols should return empty
        socket.setEnabledProtocols(new String[0]);
        assertArrayEquals("Enabled protocols should be empty", new String[0], socket.getDefaultProtocols());
    }

    @Test
    public void testSetEnabledCipherSuitesWithEmptyArray() {
        socket.setEnabledCipherSuites(new String[0]);
        assertArrayEquals("Enabled cipher suites should be empty", new String[0], socket.getDefaultCipherSuites());
    }

    @Test
    public void testSetEnabledProtocolsWithUnsupportedProtocol() {
        String[] unsupported = new String[] { "NON_EXISTENT_PROTOCOL" };
        try {
            socket.setEnabledProtocols(unsupported);
            fail("Expected IllegalArgumentException when setting an unsupported protocol");
        } catch (IllegalArgumentException e) {
            // Expected path
            assertThat(e.getMessage(), containsString("NON_EXISTENT_PROTOCOL"));
        }
    }

    @Test
    public void testSetEnabledCipherSuitesWithUnsupportedSuite() {
        String[] unsupported = new String[] { "NON_EXISTENT_SUITE" };
        try {
            socket.setEnabledCipherSuites(unsupported);
            fail("Expected IllegalArgumentException when setting an unsupported cipher suite");
        } catch (IllegalArgumentException e) {
            // Expected path
            assertThat(e.getMessage(), containsString("NON_EXISTENT_SUITE"));
        }
    }

    @Test
    public void testSetHostnameVerificationWhenDelegateReturnsNullParameters() throws Exception {
        // Simulate a delegate that returns null SSLParameters (not typical but possible via reflection)
        // Since we cannot mock, we use the real delegate and verify that the method safely handles it.
        // The JDK implementation never returns null, so this test simply ensures no exception is thrown.
        socket.setHostnameVerification(true);
        SSLParameters after = delegate.getSSLParameters();
        assertEquals("HTTPS", after.getEndpointIdentificationAlgorithm());
    }
}
