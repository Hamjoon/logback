package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.net.ssl.SSLServerSocket;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class SSLConfigurableServerSocketTest {

    @Mock
    private SSLServerSocket mockDelegate;

    @Captor
    private ArgumentCaptor<String[]> stringArrayCaptor;

    /**
     * Helper to create the wrapper under test.
     */
    private SSLConfigurableServerSocket createWrapper() {
        return new SSLConfigurableServerSocket(mockDelegate);
    }

    /* ---------------------------------------------------------------------- */
    /*  getDefaultProtocols()                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getDefaultProtocols_ShouldReturnDelegateEnabledProtocols() {
        // arrange
        String[] expected = new String[] { "TLSv1.2", "TLSv1.3" };
        when(mockDelegate.getEnabledProtocols()).thenReturn(expected);
        SSLConfigurableServerSocket wrapper = createWrapper();

        // act
        String[] actual = wrapper.getDefaultProtocols();

        // assert
        assertArrayEquals("Wrapper should return the same array as delegate",
                expected, actual);
        verify(mockDelegate, times(1)).getEnabledProtocols();
    }

    @Test
    public void getDefaultProtocols_WhenDelegateReturnsNull_ShouldReturnNull() {
        // arrange
        when(mockDelegate.getEnabledProtocols()).thenReturn(null);
        SSLConfigurableServerSocket wrapper = createWrapper();

        // act
        String[] actual = wrapper.getDefaultProtocols();

        // assert
        assertNull(actual);
        verify(mockDelegate).getEnabledProtocols();
    }

    /* ---------------------------------------------------------------------- */
    /*  getSupportedProtocols()                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getSupportedProtocols_ShouldReturnDelegateSupportedProtocols() {
        // arrange
        String[] expected = new String[] { "TLSv1", "TLSv1.1", "TLSv1.2" };
        when(mockDelegate.getSupportedProtocols()).thenReturn(expected);
        SSLConfigurableServerSocket wrapper = createWrapper();

        // act
        String[] actual = wrapper.getSupportedProtocols();

        // assert
        assertArrayEquals(expected, actual);
        verify(mockDelegate).getSupportedProtocols();
    }

    /* ---------------------------------------------------------------------- */
    /*  setEnabledProtocols(String[])                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void setEnabledProtocols_ShouldDelegateCall() {
        // arrange
        String[] protocols = new String[] { "TLSv1.3" };
        SSLConfigurableServerSocket wrapper = createWrapper();

        // act
        wrapper.setEnabledProtocols(protocols);

        // assert
        verify(mockDelegate).setEnabledProtocols(protocols);
    }

    @Test
    public void setEnabledProtocols_WithEmptyArray_ShouldDelegateEmptyArray() {
        // arrange
        String[] empty = new String[0];
        SSLConfigurableServerSocket wrapper = createWrapper();

        // act
        wrapper.setEnabledProtocols(empty);

        // assert
        verify(mockDelegate).setEnabledProtocols(empty);
    }

    @Test(expected = NullPointerException.class)
    public void setEnabledProtocols_WithNull_ShouldPropagateException() {
        // arrange
        doThrow(new NullPointerException("null protocols")).when(mockDelegate)
                .setEnabledProtocols(null);
        SSLConfigurableServerSocket wrapper = createWrapper();

        // act
        wrapper.setEnabledProtocols(null);
        // exception expected
    }

    /* ---------------------------------------------------------------------- */
    /*  getDefaultCipherSuites()                                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getDefaultCipherSuites_ShouldReturnDelegateEnabledCipherSuites() {
        // arrange
        String[] expected = new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" };
        when(mockDelegate.getEnabledCipherSuites()).thenReturn(expected);
        SSLConfigurableServerSocket wrapper = createWrapper();

        // act
        String[] actual = wrapper.getDefaultCipherSuites();

        // assert
        assertArrayEquals(expected, actual);
        verify(mockDelegate).getEnabledCipherSuites();
    }

    @Test
    public void getDefaultCipherSuites_WhenDelegateReturnsNull_ShouldReturnNull() {
        // arrange
        when(mockDelegate.getEnabledCipherSuites()).thenReturn(null);
        SSLConfigurableServerSocket wrapper = createWrapper();

        // act
        String[] actual = wrapper.getDefaultCipherSuites();

        // assert
        assertNull(actual);
        verify(mockDelegate).getEnabledCipherSuites();
    }

    /* ---------------------------------------------------------------------- */
    /*  getSupportedCipherSuites()                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getSupportedCipherSuites_ShouldReturnDelegateSupportedCipherSuites() {
        // arrange
        String[] expected = new String[] { "TLS_RSA_WITH_AES_256_CBC_SHA" };
        when(mockDelegate.getSupportedCipherSuites()).thenReturn(expected);
        SSLConfigurableServerSocket wrapper = createWrapper();

        // act
        String[] actual = wrapper.getSupportedCipherSuites();

        // assert
        assertArrayEquals(expected, actual);
        verify(mockDelegate).getSupportedCipherSuites();
    }

    /* ---------------------------------------------------------------------- */
    /*  setEnabledCipherSuites(String[])                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void setEnabledCipherSuites_ShouldDelegateCall() {
        // arrange
        String[] suites = new String[] { "TLS_ECDHE_ECDSA_WITH_AES_256_GCM_SHA384" };
        SSLConfigurableServerSocket wrapper = createWrapper();

        // act
        wrapper.setEnabledCipherSuites(suites);

        // assert
        verify(mockDelegate).setEnabledCipherSuites(suites);
    }

    @Test
    public void setEnabledCipherSuites_WithEmptyArray_ShouldDelegateEmptyArray() {
        // arrange
        String[] empty = new String[0];
        SSLConfigurableServerSocket wrapper = createWrapper();

        // act
        wrapper.setEnabledCipherSuites(empty);

        // assert
        verify(mockDelegate).setEnabledCipherSuites(empty);
    }

    @Test(expected = IllegalArgumentException.class)
    public void setEnabledCipherSuites_WithNull_ShouldPropagateException() {
        // arrange
        doThrow(new IllegalArgumentException("null suites")).when(mockDelegate)
                .setEnabledCipherSuites(null);
        SSLConfigurableServerSocket wrapper = createWrapper();

        // act
        wrapper.setEnabledCipherSuites(null);
        // exception expected
    }

    /* ---------------------------------------------------------------------- */
    /*  setNeedClientAuth(boolean)                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void setNeedClientAuth_ShouldDelegateBoolean() {
        // arrange
        SSLConfigurableServerSocket wrapper = createWrapper();

        // act
        wrapper.setNeedClientAuth(true);
        wrapper.setNeedClientAuth(false);

        // assert
        verify(mockDelegate).setNeedClientAuth(true);
        verify(mockDelegate).setNeedClientAuth(false);
    }

    /* ---------------------------------------------------------------------- */
    /*  setWantClientAuth(boolean)                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void setWantClientAuth_ShouldDelegateBoolean() {
        // arrange
        SSLConfigurableServerSocket wrapper = createWrapper();

        // act
        wrapper.setWantClientAuth(true);
        wrapper.setWantClientAuth(false);

        // assert
        verify(mockDelegate).setWantClientAuth(true);
        verify(mockDelegate).setWantClientAuth(false);
    }

    /* ---------------------------------------------------------------------- */
    /*  setHostnameVerification(boolean) – no‑op for server sockets           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void setHostnameVerification_ShouldDoNothing() {
        // arrange
        SSLConfigurableServerSocket wrapper = createWrapper();

        // act (both true and false should be no‑ops)
        wrapper.setHostnameVerification(true);
        wrapper.setHostnameVerification(false);

        // assert – delegate must not be interacted with for this method
        verifyNoMoreInteractions(mockDelegate);
    }
}
