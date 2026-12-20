package ch.qos.logback.core.net.ssl;

import org.junit.After;
import org.junit.Test;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

import static org.junit.Assert.*;

public class SSLConfigurableServerSocketTest {

    private SSLServerSocket realSocket;
    private SSLConfigurableServerSocket wrapper;

    /**
     * Helper that creates a real {@link SSLServerSocket} bound to an
     * automatically‑assigned port and wraps it in the class under test.
     */
    private void initWrapper() throws Exception {
        SSLServerSocketFactory factory = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();
        // port 0 ⇒ let the OS pick a free port
        realSocket = (SSLServerSocket) factory.createServerSocket(0);
        wrapper = new SSLConfigurableServerSocket(realSocket);
    }

    @After
    public void tearDown() throws Exception {
        if (realSocket != null && !realSocket.isClosed()) {
            realSocket.close();
        }
    }

    /* --------------------------------------------------------------------- */
    /* Protocol related tests                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void getDefaultProtocols_returnsDelegateEnabledProtocols() throws Exception {
        initWrapper();

        String[] expected = realSocket.getEnabledProtocols();
        String[] actual = wrapper.getDefaultProtocols();

        assertArrayEquals("Wrapper should return the delegate's enabled protocols",
                expected, actual);
    }

    @Test
    public void getSupportedProtocols_returnsDelegateSupportedProtocols() throws Exception {
        initWrapper();

        String[] expected = realSocket.getSupportedProtocols();
        String[] actual = wrapper.getSupportedProtocols();

        assertArrayEquals("Wrapper should return the delegate's supported protocols",
                expected, actual);
    }

    @Test
    public void setEnabledProtocols_changesDelegateState() throws Exception {
        initWrapper();

        String[] original = realSocket.getEnabledProtocols();
        assertNotNull("Enabled protocols must not be null on a real socket", original);
        assertTrue("There must be at least one protocol to test with", original.length > 0);

        // Choose a subset (first protocol only) to set
        String[] subset = new String[] { original[0] };
        wrapper.setEnabledProtocols(subset);

        assertArrayEquals("Delegate should now have the subset as enabled protocols",
                subset, realSocket.getEnabledProtocols());

        // Restore original to avoid side effects for other tests
        wrapper.setEnabledProtocols(original);
    }

    @Test(expected = IllegalArgumentException.class)
    public void setEnabledProtocols_nullThrowsIllegalArgumentException() throws Exception {
        initWrapper();
        // According to the JDK spec, passing null is illegal
        wrapper.setEnabledProtocols(null);
    }

    /* --------------------------------------------------------------------- */
    /* Cipher suite related tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void getDefaultCipherSuites_returnsDelegateEnabledCipherSuites() throws Exception {
        initWrapper();

        String[] expected = realSocket.getEnabledCipherSuites();
        String[] actual = wrapper.getDefaultCipherSuites();

        assertArrayEquals("Wrapper should return the delegate's enabled cipher suites",
                expected, actual);
    }

    @Test
    public void getSupportedCipherSuites_returnsDelegateSupportedCipherSuites() throws Exception {
        initWrapper();

        String[] expected = realSocket.getSupportedCipherSuites();
        String[] actual = wrapper.getSupportedCipherSuites();

        assertArrayEquals("Wrapper should return the delegate's supported cipher suites",
                expected, actual);
    }

    @Test
    public void setEnabledCipherSuites_changesDelegateState() throws Exception {
        initWrapper();

        String[] original = realSocket.getEnabledCipherSuites();
        assertNotNull("Enabled cipher suites must not be null on a real socket", original);
        assertTrue("There must be at least one cipher suite to test with", original.length > 0);

        // Use a single cipher suite (the first one) as the new configuration
        String[] subset = new String[] { original[0] };
        wrapper.setEnabledCipherSuites(subset);

        assertArrayEquals("Delegate should now have the subset as enabled cipher suites",
                subset, realSocket.getEnabledCipherSuites());

        // Restore original to keep the socket usable for other tests
        wrapper.setEnabledCipherSuites(original);
    }

    @Test(expected = IllegalArgumentException.class)
    public void setEnabledCipherSuites_nullThrowsIllegalArgumentException() throws Exception {
        initWrapper();
        wrapper.setEnabledCipherSuites(null);
    }

    /* --------------------------------------------------------------------- */
    /* Client‑authentication related tests                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void setNeedClientAuth_updatesDelegate() throws Exception {
        initWrapper();

        // Ensure a known starting state
        realSocket.setNeedClientAuth(false);
        assertFalse(realSocket.getNeedClientAuth());

        wrapper.setNeedClientAuth(true);
        assertTrue("setNeedClientAuth(true) must be reflected on the delegate",
                realSocket.getNeedClientAuth());

        wrapper.setNeedClientAuth(false);
        assertFalse("setNeedClientAuth(false) must be reflected on the delegate",
                realSocket.getNeedClientAuth());
    }

    @Test
    public void setWantClientAuth_updatesDelegate() throws Exception {
        initWrapper();

        // Ensure a known starting state
        realSocket.setWantClientAuth(false);
        assertFalse(realSocket.getWantClientAuth());

        wrapper.setWantClientAuth(true);
        assertTrue("setWantClientAuth(true) must be reflected on the delegate",
                realSocket.getWantClientAuth());

        wrapper.setWantClientAuth(false);
        assertFalse("setWantClientAuth(false) must be reflected on the delegate",
                realSocket.getWantClientAuth());
    }

    /* --------------------------------------------------------------------- */
    /* Hostname verification – no‑op verification                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void setHostnameVerification_isNoOpAndDoesNotThrow() throws Exception {
        initWrapper();

        // The method is defined as a no‑op for server sockets; just verify that it
        // executes without throwing and does not alter any observable state.
        wrapper.setHostnameVerification(true);
        wrapper.setHostnameVerification(false);

        // No observable state to check – the test passes if no exception is thrown.
    }
}
