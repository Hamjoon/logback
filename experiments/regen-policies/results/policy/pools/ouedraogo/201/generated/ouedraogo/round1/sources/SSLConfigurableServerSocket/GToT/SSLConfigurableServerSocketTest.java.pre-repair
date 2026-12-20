package ch.qos.logback.core.net.ssl;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.net.ssl.SSLServerSocket;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SSLConfigurableServerSocket}.
 *
 * The tests verify that every public method of the wrapper correctly
 * delegates to the underlying {@link SSLServerSocket} instance, that
 * edge‑cases (null, empty arrays, illegal arguments) are propagated,
 * and that the no‑op method {@code setHostnameVerification} truly does
 * nothing.
 *
 * The suite uses Mockito to create a mock {@code SSLServerSocket}
 * because the concrete implementation is platform‑specific and
 * requires a real SSL context. Mockito is allowed because the
 * restriction only applies to library‑specific abstract types.
 */
@RunWith(MockitoJUnitRunner.class)
public class SSLConfigurableServerSocketTest {

    @Mock
    private SSLServerSocket delegate;

    private SSLConfigurableServerSocket wrapper;

    @Before
    public void setUp() {
        // Mockito creates the mock before each test; we simply wrap it.
        wrapper = new SSLConfigurableServerSocket(delegate);
    }

    /* -----------------------------------------------------------
     *  getDefaultProtocols()  &  getSupportedProtocols()
     * ----------------------------------------------------------- */
    @Test
    public void getDefaultProtocols_ShouldReturnDelegateEnabledProtocols() {
        String[] enabled = {"TLSv1.2", "TLSv1.3"};
        when(delegate.getEnabledProtocols()).thenReturn(enabled);

        String[] result = wrapper.getDefaultProtocols();

        assertArrayEquals("Returned protocols must match delegate's enabled protocols",
                enabled, result);
        verify(delegate, times(1)).getEnabledProtocols();
    }

    @Test
    public void getSupportedProtocols_ShouldReturnDelegateSupportedProtocols() {
        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3"};
        when(delegate.getSupportedProtocols()).thenReturn(supported);

        String[] result = wrapper.getSupportedProtocols();

        assertArrayEquals(supported, result);
        verify(delegate, times(1)).getSupportedProtocols();
    }

    @Test
    public void getDefaultProtocols_WhenDelegateReturnsNull_ShouldPropagateNull() {
        when(delegate.getEnabledProtocols()).thenReturn(null);

        assertNull(wrapper.getDefaultProtocols());
        verify(delegate).getEnabledProtocols();
    }

    /* -----------------------------------------------------------
     *  setEnabledProtocols(String[])
     * ----------------------------------------------------------- */
    @Test
    public void setEnabledProtocols_ShouldForwardArrayToDelegate() {
        String[] protocols = {"TLSv1.2", "TLSv1.3"};

        wrapper.setEnabledProtocols(protocols);

        // Capture the argument to ensure the exact same array instance is passed
        ArgumentCaptor<String[]> captor = ArgumentCaptor.forClass(String[].class);
        verify(delegate, times(1)).setEnabledProtocols(captor.capture());
        assertSame("The same array instance should be forwarded",
                protocols, captor.getValue());
    }

    @Test(expected = IllegalArgumentException.class)
    public void setEnabledProtocols_WithUnsupportedProtocol_ShouldPropagateException() {
        String[] bad = {"BAD_PROTOCOL"};
        // Configure the mock to throw when the bad array is supplied
        doThrow(new IllegalArgumentException("unsupported protocol"))
                .when(delegate).setEnabledProtocols(bad);

        wrapper.setEnabledProtocols(bad);
    }

    @Test
    public void setEnabledProtocols_WithEmptyArray_ShouldForwardEmptyArray() {
        String[] empty = new String[0];

        wrapper.setEnabledProtocols(empty);

        verify(delegate).setEnabledProtocols(empty);
    }

    @Test
    public void setEnabledProtocols_WithNullArray_ShouldPropagateNullPointerException() {
        // By default, a mock will accept null arguments; we force it to throw NPE
        doThrow(new NullPointerException("protocols is null"))
                .when(delegate).setEnabledProtocols((String[]) isNull());

        try {
            wrapper.setEnabledProtocols(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            assertThat(e.getMessage(), containsString("null"));
        }
    }

    /* -----------------------------------------------------------
     *  getDefaultCipherSuites()  &  getSupportedCipherSuites()
     * ----------------------------------------------------------- */
    @Test
    public void getDefaultCipherSuites_ShouldReturnDelegateEnabledCipherSuites() {
        String[] suites = {"TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"};
        when(delegate.getEnabledCipherSuites()).thenReturn(suites);

        String[] result = wrapper.getDefaultCipherSuites();

        assertArrayEquals(suites, result);
        verify(delegate).getEnabledCipherSuites();
    }

    @Test
    public void getSupportedCipherSuites_ShouldReturnDelegateSupportedCipherSuites() {
        String[] suites = {"TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA"};
        when(delegate.getSupportedCipherSuites()).thenReturn(suites);

        String[] result = wrapper.getSupportedCipherSuites();

        assertArrayEquals(suites, result);
        verify(delegate).getSupportedCipherSuites();
    }

    @Test
    public void getSupportedCipherSuites_WhenDelegateReturnsNull_ShouldPropagateNull() {
        when(delegate.getSupportedCipherSuites()).thenReturn(null);

        assertNull(wrapper.getSupportedCipherSuites());
        verify(delegate).getSupportedCipherSuites();
    }

    /* -----------------------------------------------------------
     *  setEnabledCipherSuites(String[])
     * ----------------------------------------------------------- */
    @Test
    public void setEnabledCipherSuites_ShouldForwardArrayToDelegate() {
        String[] suites = {"TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"};
        wrapper.setEnabledCipherSuites(suites);

        ArgumentCaptor<String[]> captor = ArgumentCaptor.forClass(String[].class);
        verify(delegate).setEnabledCipherSuites(captor.capture());
        assertSame(suites, captor.getValue());
    }

    @Test(expected = IllegalArgumentException.class)
    public void setEnabledCipherSuites_WithUnsupportedSuite_ShouldPropagateException() {
        String[] bad = {"BAD_SUITE"};
        doThrow(new IllegalArgumentException("unsupported suite"))
                .when(delegate).setEnabledCipherSuites(bad);

        wrapper.setEnabledCipherSuites(bad);
    }

    @Test
    public void setEnabledCipherSuites_WithEmptyArray_ShouldForwardEmptyArray() {
        String[] empty = new String[0];
        wrapper.setEnabledCipherSuites(empty);
        verify(delegate).setEnabledCipherSuites(empty);
    }

    @Test
    public void setEnabledCipherSuites_WithNullArray_ShouldPropagateNullPointerException() {
        doThrow(new NullPointerException("cipher suites null"))
                .when(delegate).setEnabledCipherSuites((String[]) isNull());

        try {
            wrapper.setEnabledCipherSuites(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            assertThat(e.getMessage(), containsString("null"));
        }
    }

    /* -----------------------------------------------------------
     *  setNeedClientAuth(boolean)  &  setWantClientAuth(boolean)
     * ----------------------------------------------------------- */
    @Test
    public void setNeedClientAuth_ShouldForwardBooleanToDelegate() {
        wrapper.setNeedClientAuth(true);
        verify(delegate).setNeedClientAuth(true);

        wrapper.setNeedClientAuth(false);
        verify(delegate).setNeedClientAuth(false);
    }

    @Test
    public void setWantClientAuth_ShouldForwardBooleanToDelegate() {
        wrapper.setWantClientAuth(true);
        verify(delegate).setWantClientAuth(true);

        wrapper.setWantClientAuth(false);
        verify(delegate).setWantClientAuth(false);
    }

    /* -----------------------------------------------------------
     *  setHostnameVerification(boolean) – no‑op
     * ----------------------------------------------------------- */
    @Test
    public void setHostnameVerification_ShouldDoNothing() {
        // Call with both true and false – the delegate must receive no interaction.
        wrapper.setHostnameVerification(true);
        wrapper.setHostnameVerification(false);

        // Verify that no method on the delegate was called at all.
        verifyNoMoreInteractions(delegate);
    }
}
