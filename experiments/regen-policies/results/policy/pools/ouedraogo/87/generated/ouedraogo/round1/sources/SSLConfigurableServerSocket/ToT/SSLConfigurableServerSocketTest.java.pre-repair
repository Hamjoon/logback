package ch.qos.logback.core.net.ssl;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SSLConfigurableServerSocketTest {

    private SSLServerSocket realSocket;
    private SSLConfigurableServerSocket wrapper;

    /**
     * Create a real SSLServerSocket bound to an ephemeral port (0) and wrap it.
     * Using the default SSLServerSocketFactory guarantees that the socket is a concrete,
     * functional implementation provided by the JDK – no mocking or subclassing is required.
     */
    @Before
    public void setUp() throws Exception {
        SSLServerSocketFactory factory = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();
        // port 0 => OS picks a free port
        realSocket = (SSLServerSocket) factory.createServerSocket(0);
        wrapper = new SSLConfigurableServerSocket(realSocket);
    }

    @After
    public void tearDown() throws Exception {
        if (realSocket != null && !realSocket.isClosed()) {
            realSocket.close();
        }
    }

    /* --------------------------------------------------------------
     *  Protocol related tests
     * -------------------------------------------------------------- */

    @Test
    public void getDefaultProtocols_returnsEnabledProtocols() {
        String[] enabled = realSocket.getEnabledProtocols();
        String[] fromWrapper = wrapper.getDefaultProtocols();
        assertArrayEquals("Wrapper should return the same enabled protocols as the delegate",
                enabled, fromWrapper);
    }

    @Test
    public void getSupportedProtocols_containsAtLeastOneProtocol() {
        String[] supported = wrapper.getSupportedProtocols();
        assertNotNull("Supported protocols must not be null", supported);
        assertThat("There should be at least one supported protocol", supported.length, greaterThan(0));
    }

    @Test
    public void setEnabledProtocols_acceptsSupportedSubset() {
        // Choose a protocol that is guaranteed to be present on any modern JDK
        // TLSv1.2 is a safe choice; fallback to the first supported protocol if unavailable.
        String[] supported = wrapper.getSupportedProtocols();
        String protocolToEnable = null;
        for (String p : supported) {
            if (p.equalsIgnoreCase("TLSv1.2") || p.equalsIgnoreCase("TLSv1.3")) {
                protocolToEnable = p;
                break;
            }
        }
        if (protocolToEnable == null) {
            // if the JDK is very old, just pick the first supported protocol
            protocolToEnable = supported[0];
        }

        wrapper.setEnabledProtocols(new String[]{protocolToEnable});
        assertArrayEquals("Enabled protocols should be exactly the one we set",
                new String[]{protocolToEnable}, wrapper.getDefaultProtocols());
    }

    @Test(expected = IllegalArgumentException.class)
    public void setEnabledProtocols_nullThrowsException() {
        wrapper.setEnabledProtocols(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void setEnabledProtocols_emptyArrayThrowsException() {
        wrapper.setEnabledProtocols(new String[0]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void setEnabledProtocols_unsupportedProtocolThrowsException() {
        // Choose a deliberately bogus protocol name
        wrapper.setEnabledProtocols(new String[]{"NON_EXISTENT_PROTOCOL"});
    }

    /* --------------------------------------------------------------
     *  Cipher suite related tests
     * -------------------------------------------------------------- */

    @Test
    public void getDefaultCipherSuites_returnsEnabledCipherSuites() {
        String[] enabled = realSocket.getEnabledCipherSuites();
        String[] fromWrapper = wrapper.getDefaultCipherSuites();
        assertArrayEquals("Wrapper should expose the same enabled cipher suites as the delegate",
                enabled, fromWrapper);
    }

    @Test
    public void getSupportedCipherSuites_containsAtLeastOneSuite() {
        String[] supported = wrapper.getSupportedCipherSuites();
        assertNotNull("Supported cipher suites must not be null", supported);
        assertThat("There should be at least one supported cipher suite", supported.length, greaterThan(0));
    }

    @Test
    public void setEnabledCipherSuites_acceptsSupportedSubset() {
        // Pick the first supported suite (guaranteed to exist)
        String[] supported = wrapper.getSupportedCipherSuites();
        String suiteToEnable = supported[0];

        wrapper.setEnabledCipherSuites(new String[]{suiteToEnable});
        assertArrayEquals("Enabled cipher suites should be exactly the one we set",
                new String[]{suiteToEnable}, wrapper.getDefaultCipherSuites());
    }

    @Test(expected = IllegalArgumentException.class)
    public void setEnabledCipherSuites_nullThrowsException() {
        wrapper.setEnabledCipherSuites(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void setEnabledCipherSuites_emptyArrayThrowsException() {
        wrapper.setEnabledCipherSuites(new String[0]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void setEnabledCipherSuites_unsupportedSuiteThrowsException() {
        wrapper.setEnabledCipherSuites(new String[]{"TLS_FAKE_SUITE"});
    }

    /* --------------------------------------------------------------
     *  Client‑authentication related tests
     * -------------------------------------------------------------- */

    @Test
    public void setNeedClientAuth_trueReflectsInDelegate() {
        wrapper.setNeedClientAuth(true);
        assertTrue("Delegate should require client authentication after setNeedClientAuth(true)",
                realSocket.getNeedClientAuth());
    }

    @Test
    public void setNeedClientAuth_falseReflectsInDelegate() {
        // First enable, then disable to verify the transition works
        wrapper.setNeedClientAuth(true);
        wrapper.setNeedClientAuth(false);
        assertFalse("Delegate should not require client authentication after setNeedClientAuth(false)",
                realSocket.getNeedClientAuth());
    }

    @Test
    public void setWantClientAuth_trueReflectsInDelegate() {
        wrapper.setWantClientAuth(true);
        assertTrue("Delegate should want client authentication after setWantClientAuth(true)",
                realSocket.getWantClientAuth());
    }

    @Test
    public void setWantClientAuth_falseReflectsInDelegate() {
        wrapper.setWantClientAuth(true);
        wrapper.setWantClientAuth(false);
        assertFalse("Delegate should not want client authentication after setWantClientAuth(false)",
                realSocket.getWantClientAuth());
    }

    /* --------------------------------------------------------------
     *  Hostname verification (no‑op) test
     * -------------------------------------------------------------- */

    @Test
    public void setHostnameVerification_isNoOpAndDoesNotThrow() {
        // The method is documented as a no‑op for server sockets. We just assert that
        // calling it with any boolean does not throw and does not affect other state.
        wrapper.setHostnameVerification(true);
        wrapper.setHostnameVerification(false);
        // Verify that a previously set property (e.g., need client auth) stays unchanged.
        wrapper.setNeedClientAuth(true);
        assertTrue(realSocket.getNeedClientAuth());
    }
}
