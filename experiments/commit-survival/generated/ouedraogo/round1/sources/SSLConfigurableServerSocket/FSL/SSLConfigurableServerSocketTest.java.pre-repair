package ch.qos.logback.core.net.ssl;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SSLConfigurableServerSocketTest {

    private SSLServerSocket sslServerSocket;
    private SSLConfigurableServerSocket wrapper;

    @Before
    public void setUp() throws Exception {
        // Create a real SSLServerSocket on an ephemeral port.
        SSLServerSocketFactory factory = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();
        sslServerSocket = (SSLServerSocket) factory.createServerSocket(0);
        wrapper = new SSLConfigurableServerSocket(sslServerSocket);
    }

    @After
    public void tearDown() throws Exception {
        if (sslServerSocket != null && !sslServerSocket.isClosed()) {
            sslServerSocket.close();
        }
    }

    // -----------------------------------------------------------------
    // Protocol related tests
    // -----------------------------------------------------------------
    @Test
    public void testGetDefaultProtocolsMatchesDelegate() {
        String[] expected = sslServerSocket.getEnabledProtocols();
        String[] actual = wrapper.getDefaultProtocols();
        assertArrayEquals("Default protocols should be identical to delegate's enabled protocols", expected, actual);
    }

    @Test
    public void testSetEnabledProtocolsUpdatesDelegate() {
        String[] supported = sslServerSocket.getSupportedProtocols();
        assertTrue("There must be at least two supported protocols for this test", supported.length >= 2);

        // Choose a sub‑set (first two) of supported protocols
        String[] subset = new String[] { supported[0], supported[1] };
        wrapper.setEnabledProtocols(subset);

        // Verify both wrapper and delegate now report the subset
        assertArrayEquals("Wrapper should report the newly enabled protocols", subset, wrapper.getDefaultProtocols());
        assertArrayEquals("Delegate should report the newly enabled protocols", subset, sslServerSocket.getEnabledProtocols());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetEnabledProtocolsWithNullThrows() {
        wrapper.setEnabledProtocols(null);
    }

    @Test
    public void testSetEnabledProtocolsWithEmptyArray() {
        wrapper.setEnabledProtocols(new String[0]);
        assertEquals("Enabled protocols array length should be zero", 0, wrapper.getDefaultProtocols().length);
        assertEquals("Delegate enabled protocols array length should be zero", 0, sslServerSocket.getEnabledProtocols().length);
    }

    // -----------------------------------------------------------------
    // Cipher suite related tests
    // -----------------------------------------------------------------
    @Test
    public void testGetDefaultCipherSuitesMatchesDelegate() {
        String[] expected = sslServerSocket.getEnabledCipherSuites();
        String[] actual = wrapper.getDefaultCipherSuites();
        assertArrayEquals("Default cipher suites should match delegate's enabled suites", expected, actual);
    }

    @Test
    public void testSetEnabledCipherSuitesUpdatesDelegate() {
        String[] supported = sslServerSocket.getSupportedCipherSuites();
        assertTrue("There must be at least two supported cipher suites for this test", supported.length >= 2);

        // Pick a sub‑set (first two) of supported suites
        String[] subset = new String[] { supported[0], supported[1] };
        wrapper.setEnabledCipherSuites(subset);

        // Verify both wrapper and delegate now report the subset
        assertArrayEquals("Wrapper should report the newly enabled cipher suites", subset, wrapper.getDefaultCipherSuites());
        assertArrayEquals("Delegate should report the newly enabled cipher suites", subset, sslServerSocket.getEnabledCipherSuites());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetEnabledCipherSuitesWithNullThrows() {
        wrapper.setEnabledCipherSuites(null);
    }

    @Test
    public void testSetEnabledCipherSuitesWithEmptyArray() {
        wrapper.setEnabledCipherSuites(new String[0]);
        assertEquals("Enabled cipher suites array length should be zero", 0, wrapper.getDefaultCipherSuites().length);
        assertEquals("Delegate enabled cipher suites array length should be zero", 0, sslServerSocket.getEnabledCipherSuites().length);
    }

    // -----------------------------------------------------------------
    // Client authentication tests
    // -----------------------------------------------------------------
    @Test
    public void testSetNeedClientAuth() {
        wrapper.setNeedClientAuth(true);
        assertTrue("Delegate should require client authentication after setNeedClientAuth(true)", sslServerSocket.getNeedClientAuth());

        wrapper.setNeedClientAuth(false);
        assertFalse("Delegate should not require client authentication after setNeedClientAuth(false)", sslServerSocket.getNeedClientAuth());
    }

    @Test
    public void testSetWantClientAuth() {
        wrapper.setWantClientAuth(true);
        assertTrue("Delegate should want client authentication after setWantClientAuth(true)", sslServerSocket.getWantClientAuth());

        wrapper.setWantClientAuth(false);
        assertFalse("Delegate should not want client authentication after setWantClientAuth(false)", sslServerSocket.getWantClientAuth());
    }

    // -----------------------------------------------------------------
    // Hostname verification (no‑op) test
    // -----------------------------------------------------------------
    @Test
    public void testSetHostnameVerificationIsNoOp() {
        // The method is a no‑op for server sockets; we simply ensure it does not throw.
        wrapper.setHostnameVerification(true);
        wrapper.setHostnameVerification(false);
        // No assertions – the absence of an exception is the success condition.
    }
}
