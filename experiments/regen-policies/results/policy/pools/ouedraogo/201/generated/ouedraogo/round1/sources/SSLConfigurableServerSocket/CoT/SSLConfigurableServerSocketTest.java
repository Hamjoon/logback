package ch.qos.logback.core.net.ssl;
import org.mockito.InOrder;


import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import javax.net.ssl.SSLServerSocket;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class SSLConfigurableServerSocketTest {

    /*** List of public methods in SSLConfigurableServerSocket ***/
    // 1. SSLConfigurableServerSocket(SSLServerSocket delegate)
    // 2. String[] getDefaultProtocols()
    // 3. String[] getSupportedProtocols()
    // 4. void setEnabledProtocols(String[] protocols)
    // 5. String[] getDefaultCipherSuites()
    // 6. String[] getSupportedCipherSuites()
    // 7. void setEnabledCipherSuites(String[] suites)
    // 8. void setNeedClientAuth(boolean state)
    // 9. void setWantClientAuth(boolean state)
    // 10. void setHostnameVerification(boolean verifyHostname)

    @Mock
    private SSLServerSocket mockDelegate;

    private SSLConfigurableServerSocket wrapper;

    @Before
    public void setUp() {
        // Mockito will create a mock SSLServerSocket for us.
        wrapper = new SSLConfigurableServerSocket(mockDelegate);
    }

    /*** Basic functionality tests ***/

    @Test
    public void testGetDefaultProtocols_DelegatesToDelegate() {
        String[] expected = {"TLSv1.2", "TLSv1.3"};
        when(mockDelegate.getEnabledProtocols()).thenReturn(expected);

        String[] result = wrapper.getDefaultProtocols();

        assertArrayEquals("Default protocols should be delegated", expected, result);
        verify(mockDelegate, times(1)).getEnabledProtocols();
    }

    @Test
    public void testGetSupportedProtocols_DelegatesToDelegate() {
        String[] expected = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        when(mockDelegate.getSupportedProtocols()).thenReturn(expected);

        String[] result = wrapper.getSupportedProtocols();

        assertArrayEquals(expected, result);
        verify(mockDelegate, times(1)).getSupportedProtocols();
    }

    @Test
    public void testSetEnabledProtocols_DelegatesArray() {
        String[] protocols = {"TLSv1.2"};
        wrapper.setEnabledProtocols(protocols);
        verify(mockDelegate, times(1)).setEnabledProtocols(protocols);
    }

    @Test
    public void testGetDefaultCipherSuites_DelegatesToDelegate() {
        String[] expected = {"TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"};
        when(mockDelegate.getEnabledCipherSuites()).thenReturn(expected);

        String[] result = wrapper.getDefaultCipherSuites();

        assertArrayEquals(expected, result);
        verify(mockDelegate, times(1)).getEnabledCipherSuites();
    }

    @Test
    public void testGetSupportedCipherSuites_DelegatesToDelegate() {
        String[] expected = {"TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA"};
        when(mockDelegate.getSupportedCipherSuites()).thenReturn(expected);

        String[] result = wrapper.getSupportedCipherSuites();

        assertArrayEquals(expected, result);
        verify(mockDelegate, times(1)).getSupportedCipherSuites();
    }

    @Test
    public void testSetEnabledCipherSuites_DelegatesArray() {
        String[] suites = {"TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"};
        wrapper.setEnabledCipherSuites(suites);
        verify(mockDelegate, times(1)).setEnabledCipherSuites(suites);
    }

    @Test
    public void testSetNeedClientAuth_DelegatesBoolean() {
        wrapper.setNeedClientAuth(true);
        verify(mockDelegate, times(1)).setNeedClientAuth(true);

        wrapper.setNeedClientAuth(false);
        verify(mockDelegate, times(1)).setNeedClientAuth(false);
    }

    @Test
    public void testSetWantClientAuth_DelegatesBoolean() {
        wrapper.setWantClientAuth(true);
        verify(mockDelegate, times(1)).setWantClientAuth(true);

        wrapper.setWantClientAuth(false);
        verify(mockDelegate, times(1)).setWantClientAuth(false);
    }

    @Test
    public void testSetHostnameVerification_DoesNothing() {
        // The method is a no‑op; ensure it does not interact with the delegate.
        wrapper.setHostnameVerification(true);
        wrapper.setHostnameVerification(false);
        // No interactions with the mockDelegate should have occurred.
        verifyNoMoreInteractions(mockDelegate);
    }

    /*** Edge case and exception handling tests ***/

    @Test
    public void testGetDefaultProtocols_WhenDelegateReturnsNull() {
        when(mockDelegate.getEnabledProtocols()).thenReturn(null);
        assertNull("When delegate returns null, wrapper should return null",
                wrapper.getDefaultProtocols());
        verify(mockDelegate, times(1)).getEnabledProtocols();
    }

    @Test
    public void testGetSupportedProtocols_WhenDelegateReturnsEmptyArray() {
        when(mockDelegate.getSupportedProtocols()).thenReturn(new String[0]);
        assertThat("Should return empty array", wrapper.getSupportedProtocols(), is(emptyArray()));
        verify(mockDelegate, times(1)).getSupportedProtocols();
    }

    @Test
    public void testSetEnabledProtocols_WithNullArray() {
        // Simulate delegate throwing NullPointerException when null is passed.
        doThrow(new NullPointerException("protocols is null"))
                .when(mockDelegate).setEnabledProtocols(null);

        try {
            wrapper.setEnabledProtocols(null);
            fail("Expected NullPointerException to be thrown");
        } catch (NullPointerException e) {
            assertEquals("protocols is null", e.getMessage());
        }

        verify(mockDelegate, times(1)).setEnabledProtocols(null);
    }

    @Test
    public void testSetEnabledCipherSuites_WithNullArray() {
        doThrow(new NullPointerException("suites is null"))
                .when(mockDelegate).setEnabledCipherSuites(null);

        try {
            wrapper.setEnabledCipherSuites(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            assertEquals("suites is null", e.getMessage());
        }

        verify(mockDelegate, times(1)).setEnabledCipherSuites(null);
    }

    @Test
    public void testSetEnabledProtocols_WithEmptyArray() {
        String[] empty = new String[0];
        wrapper.setEnabledProtocols(empty);
        verify(mockDelegate, times(1)).setEnabledProtocols(empty);
    }

    @Test
    public void testSetEnabledCipherSuites_WithEmptyArray() {
        String[] empty = new String[0];
        wrapper.setEnabledCipherSuites(empty);
        verify(mockDelegate, times(1)).setEnabledCipherSuites(empty);
    }

    @Test
    public void testSetNeedClientAuth_VerifyStatePropagation() {
        // Verify both true and false are correctly propagated.
        wrapper.setNeedClientAuth(true);
        wrapper.setNeedClientAuth(false);

        InOrder inOrder = inOrder(mockDelegate);
        inOrder.verify(mockDelegate).setNeedClientAuth(true);
        inOrder.verify(mockDelegate).setNeedClientAuth(false);
    }

    @Test
    public void testSetWantClientAuth_VerifyStatePropagation() {
        wrapper.setWantClientAuth(true);
        wrapper.setWantClientAuth(false);

        InOrder inOrder = inOrder(mockDelegate);
        inOrder.verify(mockDelegate).setWantClientAuth(true);
        inOrder.verify(mockDelegate).setWantClientAuth(false);
    }

    @Test
    public void testGetDefaultCipherSuites_WhenDelegateReturnsNull() {
        when(mockDelegate.getEnabledCipherSuites()).thenReturn(null);
        assertNull(wrapper.getDefaultCipherSuites());
        verify(mockDelegate, times(1)).getEnabledCipherSuites();
    }

    @Test
    public void testGetSupportedCipherSuites_WhenDelegateReturnsEmptyArray() {
        when(mockDelegate.getSupportedCipherSuites()).thenReturn(new String[0]);
        assertThat(wrapper.getSupportedCipherSuites(), is(emptyArray()));
        verify(mockDelegate, times(1)).getSupportedCipherSuites();
    }
}
