package ch.qos.logback.core.net.ssl;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SSLConfigurableServerSocket}.
 *
 * <p>All tests use a real {@link SSLServerSocket} created via the default
 * {@link SSLContext}.  No mocking frameworks are used because the task
 * explicitly forbids mocking or subclassing any library class.</p>
 *
 * <p>Typical use cases, edge cases and error scenarios are covered:</p>
 * <ul>
 *   <li>Retrieving default and supported protocols / cipher suites.</li>
 *   <li>Changing enabled protocols / cipher suites to a valid subset.</li>
 *   <li>Attempting to set {@code null} or empty arrays (expected to throw).</li>
 *   <li>Client‑authentication flags (need / want).</li>
 *   <li>Calling the no‑op {@code setHostnameVerification} method.</li>
 * </ul>
 */
public class SSLConfigurableServerSocketTest {

    private SSLServerSocket realSocket;
    private SSLConfigurableServerSocket wrapper;

    /**
     * Create a real {@link SSLServerSocket} bound to an arbitrary free port.
     * The socket is wrapped by {@link SSLConfigurableServerSocket} for the
     * actual tests.
     */
    @Before
    public void setUp() throws Exception {
        // Use the default SSLContext – it is guaranteed to be available.
        SSLContext ctx = SSLContext.getDefault();
        SSLServerSocketFactory factory = ctx.getServerSocketFactory();

        // Port 0 asks the OS to allocate an unused port.
        realSocket = (SSLServerSocket) factory.createServerSocket(0);
        wrapper = new SSLConfigurableServerSocket(realSocket);
    }

    /**
     * Close the underlying socket after each test to free system resources.
     */
    @After
    public void tearDown() throws IOException {
        if (realSocket != null && !realSocket.isClosed()) {
            realSocket.close();
        }
    }

    /* --------------------------------------------------------------
     *  Protocol related tests
     * -------------------------------------------------------------- */

    @Test
    public void testGetDefaultProtocols() {
        String[] defaultProtocols = wrapper.getDefaultProtocols();
        assertNotNull("Default protocols must not be null", defaultProtocols);
        assertThat("There should be at least one enabled protocol",
                defaultProtocols.length, greaterThan(0));

        // The default protocols must be a subset of the supported ones.
        Set<String> supported = new HashSet<>(Arrays.asList(wrapper.getSupportedProtocols()));
        for (String p : defaultProtocols) {
            assertTrue("Default protocol '" + p + "' must be supported", supported.contains(p));
        }
    }

    @Test
    public void testGetSupportedProtocols() {
        String[] supported = wrapper.getSupportedProtocols();
        assertNotNull("Supported protocols must not be null", supported);
        assertThat("Supported protocols list must not be empty", supported.length, greaterThan(0));
    }

    @Test
    public void testSetEnabledProtocols_ValidSubset() {
        // Choose a protocol that is guaranteed to be supported.
        String[] supported = wrapper.getSupportedProtocols();
        assertTrue("At least one protocol must be supported", supported.length > 0);
        String protocolToEnable = supported[0];

        // Set only this protocol.
        wrapper.setEnabledProtocols(new String[]{protocolToEnable});

        // Verify that the socket reports exactly this protocol as enabled.
        assertArrayEquals("Enabled protocols should match the one we set",
                new String[]{protocolToEnable},
                wrapper.getDefaultProtocols());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetEnabledProtocols_NullArray() {
        wrapper.setEnabledProtocols(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetEnabledProtocols_EmptyArray() {
        wrapper.setEnabledProtocols(new String[0]);
    }

    /* --------------------------------------------------------------
     *  Cipher‑suite related tests
     * -------------------------------------------------------------- */

    @Test
    public void testGetDefaultCipherSuites() {
        String[] defaultSuites = wrapper.getDefaultCipherSuites();
        assertNotNull("Default cipher suites must not be null", defaultSuites);
        assertThat("There should be at least one enabled cipher suite",
                defaultSuites.length, greaterThan(0));

        // Ensure they are part of the supported set.
        Set<String> supported = new HashSet<>(Arrays.asList(wrapper.getSupportedCipherSuites()));
        for (String s : defaultSuites) {
            assertTrue("Default cipher suite '" + s + "' must be supported", supported.contains(s));
        }
    }

    @Test
    public void testGetSupportedCipherSuites() {
        String[] supported = wrapper.getSupportedCipherSuites();
        assertNotNull("Supported cipher suites must not be null", supported);
        assertThat("Supported cipher suites list must not be empty", supported.length, greaterThan(0));
    }

    @Test
    public void testSetEnabledCipherSuites_ValidSubset() {
        // Pick the first supported suite.
        String[] supported = wrapper.getSupportedCipherSuites();
        assertTrue("At least one cipher suite must be supported", supported.length > 0);
        String suiteToEnable = supported[0];

        wrapper.setEnabledCipherSuites(new String[]{suiteToEnable});

        // Verify that only the chosen suite is now enabled.
        assertArrayEquals("Enabled cipher suites should match the one we set",
                new String[]{suiteToEnable},
                wrapper.getDefaultCipherSuites());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetEnabledCipherSuites_NullArray() {
        wrapper.setEnabledCipherSuites(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetEnabledCipherSuites_EmptyArray() {
        wrapper.setEnabledCipherSuites(new String[0]);
    }

    /* --------------------------------------------------------------
     *  Client‑authentication flags
     * -------------------------------------------------------------- */

    @Test
    public void testSetNeedClientAuth() {
        wrapper.setNeedClientAuth(true);
        assertTrue("needClientAuth should be true after setting it", realSocket.getNeedClientAuth());

        wrapper.setNeedClientAuth(false);
        assertFalse("needClientAuth should be false after clearing it", realSocket.getNeedClientAuth());
    }

    @Test
    public void testSetWantClientAuth() {
        wrapper.setWantClientAuth(true);
        assertTrue("wantClientAuth should be true after setting it", realSocket.getWantClientAuth());

        wrapper.setWantClientAuth(false);
        assertFalse("wantClientAuth should be false after clearing it", realSocket.getWantClientAuth());
    }

    /* --------------------------------------------------------------
     *  Hostname verification (no‑op)
     * -------------------------------------------------------------- */

    @Test
    public void testSetHostnameVerification_NoEffect() {
        // The method is intentionally a no‑op for server sockets.
        // Ensure that invoking it does not throw and does not alter any
        // observable state of the underlying SSLServerSocket.
        wrapper.setHostnameVerification(true);
        wrapper.setHostnameVerification(false);

        // No public getter exists for hostname verification on a server socket,
        // so the only verification we can perform is that the socket is still
        // open and its other properties remain unchanged.
        assertFalse("Socket should still be open after hostname verification call",
                realSocket.isClosed());
    }
}
