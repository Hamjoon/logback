package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import javax.net.ssl.SSLServerSocket;

/**
 * Unit tests for {@link SSLConfigurableServerSocket}.
 *
 * The tests verify that every method in {@code SSLConfigurableServerSocket}
 * correctly delegates to the underlying {@link SSLServerSocket} instance.
 *
 * No real network resources are created – a Mockito mock of {@code SSLServerSocket}
 * is used because it is not part of the Logback library and therefore allowed
 * by the exercise constraints.
 */
public class SSLConfigurableServerSocketTest {

    private SSLServerSocket mockDelegate;
    private SSLConfigurableServerSocket wrapper;

    @Before
    public void setUp() {
        // Create a Mockito mock for the delegate SSLServerSocket.
        mockDelegate = Mockito.mock(SSLServerSocket.class);
        wrapper = new SSLConfigurableServerSocket(mockDelegate);
    }

    // -------------------------------------------------------------------------
    // Protocol related methods
    // -------------------------------------------------------------------------

    @Test
    public void getDefaultProtocols_ShouldReturnDelegateEnabledProtocols() {
        String[] enabled = new String[] { "TLSv1.2", "TLSv1.3" };
        Mockito.when(mockDelegate.getEnabledProtocols()).thenReturn(enabled);

        String[] result = wrapper.getDefaultProtocols();

        assertThat(result, is(sameInstance(enabled)));
        Mockito.verify(mockDelegate).getEnabledProtocols();
    }

    @Test
    public void getSupportedProtocols_ShouldReturnDelegateSupportedProtocols() {
        String[] supported = new String[] { "SSLv3", "TLSv1", "TLSv1.2", "TLSv1.3" };
        Mockito.when(mockDelegate.getSupportedProtocols()).thenReturn(supported);

        String[] result = wrapper.getSupportedProtocols();

        assertThat(result, is(sameInstance(supported)));
        Mockito.verify(mockDelegate).getSupportedProtocols();
    }

    @Test
    public void setEnabledProtocols_ShouldDelegateArrayToSSLServerSocket() {
        String[] protocols = new String[] { "TLSv1.3" };
        wrapper.setEnabledProtocols(protocols);
        Mockito.verify(mockDelegate).setEnabledProtocols(protocols);
    }

    @Test
    public void setEnabledProtocols_WithNullArray_ShouldDelegateNull() {
        wrapper.setEnabledProtocols(null);
        Mockito.verify(mockDelegate).setEnabledProtocols((String[]) Mockito.isNull());
    }

    // -------------------------------------------------------------------------
    // Cipher suite related methods
    // -------------------------------------------------------------------------

    @Test
    public void getDefaultCipherSuites_ShouldReturnDelegateEnabledCipherSuites() {
        String[] enabledSuites = new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" };
        Mockito.when(mockDelegate.getEnabledCipherSuites()).thenReturn(enabledSuites);

        String[] result = wrapper.getDefaultCipherSuites();

        assertThat(result, is(sameInstance(enabledSuites)));
        Mockito.verify(mockDelegate).getEnabledCipherSuites();
    }

    @Test
    public void getSupportedCipherSuites_ShouldReturnDelegateSupportedCipherSuites() {
        String[] supportedSuites = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_ECDHE_ECDSA_WITH_AES_256_GCM_SHA384" };
        Mockito.when(mockDelegate.getSupportedCipherSuites()).thenReturn(supportedSuites);

        String[] result = wrapper.getSupportedCipherSuites();

        assertThat(result, is(sameInstance(supportedSuites)));
        Mockito.verify(mockDelegate).getSupportedCipherSuites();
    }

    @Test
    public void setEnabledCipherSuites_ShouldDelegateArrayToSSLServerSocket() {
        String[] suites = new String[] { "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "TLS_ECDHE_ECDSA_WITH_AES_128_GCM_SHA256" };
        wrapper.setEnabledCipherSuites(suites);
        Mockito.verify(mockDelegate).setEnabledCipherSuites(suites);
    }

    @Test
    public void setEnabledCipherSuites_WithNullArray_ShouldDelegateNull() {
        wrapper.setEnabledCipherSuites(null);
        Mockito.verify(mockDelegate).setEnabledCipherSuites((String[]) Mockito.isNull());
    }

    // -------------------------------------------------------------------------
    // Client‑auth related methods
    // -------------------------------------------------------------------------

    @Test
    public void setNeedClientAuth_ShouldDelegateBooleanToSSLServerSocket() {
        wrapper.setNeedClientAuth(true);
        Mockito.verify(mockDelegate).setNeedClientAuth(true);

        wrapper.setNeedClientAuth(false);
        Mockito.verify(mockDelegate).setNeedClientAuth(false);
    }

    @Test
    public void setWantClientAuth_ShouldDelegateBooleanToSSLServerSocket() {
        wrapper.setWantClientAuth(true);
        Mockito.verify(mockDelegate).setWantClientAuth(true);

        wrapper.setWantClientAuth(false);
        Mockito.verify(mockDelegate).setWantClientAuth(false);
    }

    // -------------------------------------------------------------------------
    // Hostname verification – no‑op for a server socket
    // -------------------------------------------------------------------------

    @Test
    public void setHostnameVerification_ShouldDoNothing() {
        // Call the method with both true and false – it must not interact with the delegate.
        wrapper.setHostnameVerification(true);
        wrapper.setHostnameVerification(false);

        // Verify that none of the delegate's methods related to hostname verification were called.
        // SSLServerSocket does not expose a hostname‑verification method, so we simply check that
        // there were zero interactions other than those already verified in other tests.
        // Mockito.verifyNoMoreInteractions will succeed if only the interactions we expect have happened.
        Mockito.verifyNoMoreInteractions(mockDelegate);
    }

    // -------------------------------------------------------------------------
    // Defensive checks – ensure wrapper does not expose the delegate directly
    // -------------------------------------------------------------------------

    @Test
    public void wrapperDoesNotExposeDelegateDirectly() {
        // The delegate field is private and final; there is no accessor.
        // The only way to reach it is through the public API, which we have already tested.
        // Here we assert that the class does not implement any additional interfaces.
        assertFalse("Wrapper should not implement extra interfaces",
                SSLConfigurableServerSocket.class.getInterfaces().length > 1);
    }
}
