package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.net.ssl.SSLServerSocket;

import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

public class SSLConfigurableServerSocketTest {

    private SSLServerSocket mockDelegate;
    private SSLConfigurableServerSocket socketWrapper;

    @Before
    public void setUp() {
        // Create a Mockito mock of the abstract SSLServerSocket
        mockDelegate = Mockito.mock(SSLServerSocket.class);
        socketWrapper = new SSLConfigurableServerSocket(mockDelegate);
    }

    @After
    public void tearDown() {
        mockDelegate = null;
        socketWrapper = null;
    }

    // -----------------------------------------------------------------------
    //  Basic forwarding tests
    // -----------------------------------------------------------------------

    @Test
    public void getDefaultProtocols_ShouldReturnDelegateEnabledProtocols() {
        String[] expected = new String[] { "TLSv1.2", "TLSv1.3" };
        Mockito.when(mockDelegate.getEnabledProtocols()).thenReturn(expected);

        String[] actual = socketWrapper.getDefaultProtocols();

        assertArrayEquals("Returned protocols should match delegate", expected, actual);
        Mockito.verify(mockDelegate).getEnabledProtocols();
    }

    @Test
    public void getSupportedProtocols_ShouldReturnDelegateSupportedProtocols() {
        String[] expected = new String[] { "TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3" };
        Mockito.when(mockDelegate.getSupportedProtocols()).thenReturn(expected);

        String[] actual = socketWrapper.getSupportedProtocols();

        assertArrayEquals(expected, actual);
        Mockito.verify(mockDelegate).getSupportedProtocols();
    }

    @Test
    public void setEnabledProtocols_ShouldForwardArrayToDelegate() {
        String[] protocols = new String[] { "TLSv1.2" };

        socketWrapper.setEnabledProtocols(protocols);

        Mockito.verify(mockDelegate).setEnabledProtocols(protocols);
    }

    @Test
    public void getDefaultCipherSuites_ShouldReturnDelegateEnabledCipherSuites() {
        String[] expected = new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" };
        Mockito.when(mockDelegate.getEnabledCipherSuites()).thenReturn(expected);

        String[] actual = socketWrapper.getDefaultCipherSuites();

        assertArrayEquals(expected, actual);
        Mockito.verify(mockDelegate).getEnabledCipherSuites();
    }

    @Test
    public void getSupportedCipherSuites_ShouldReturnDelegateSupportedCipherSuites() {
        String[] expected = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384" };
        Mockito.when(mockDelegate.getSupportedCipherSuites()).thenReturn(expected);

        String[] actual = socketWrapper.getSupportedCipherSuites();

        assertArrayEquals(expected, actual);
        Mockito.verify(mockDelegate).getSupportedCipherSuites();
    }

    @Test
    public void setEnabledCipherSuites_ShouldForwardArrayToDelegate() {
        String[] suites = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" };

        socketWrapper.setEnabledCipherSuites(suites);

        Mockito.verify(mockDelegate).setEnabledCipherSuites(suites);
    }

    @Test
    public void setNeedClientAuth_ShouldForwardBooleanToDelegate() {
        socketWrapper.setNeedClientAuth(true);
        socketWrapper.setNeedClientAuth(false);

        Mockito.verify(mockDelegate).setNeedClientAuth(true);
        Mockito.verify(mockDelegate).setNeedClientAuth(false);
    }

    @Test
    public void setWantClientAuth_ShouldForwardBooleanToDelegate() {
        socketWrapper.setWantClientAuth(true);
        socketWrapper.setWantClientAuth(false);

        Mockito.verify(mockDelegate).setWantClientAuth(true);
        Mockito.verify(mockDelegate).setWantClientAuth(false);
    }

    @Test
    public void setHostnameVerification_ShouldDoNothing() {
        // Call the method with both true and false – it should NOT interact with the delegate
        socketWrapper.setHostnameVerification(true);
        socketWrapper.setHostnameVerification(false);

        // Verify that no other method on the delegate was invoked
        Mockito.verifyNoMoreInteractions(mockDelegate);
    }

    // -----------------------------------------------------------------------
    //  Edge‑case and exception handling tests
    // -----------------------------------------------------------------------

    @Test
    public void setEnabledProtocols_WithNullArray_ShouldForwardNull() {
        socketWrapper.setEnabledProtocols(null);
        Mockito.verify(mockDelegate).setEnabledProtocols((String[]) null);
    }

    @Test
    public void setEnabledProtocols_WithEmptyArray_ShouldForwardEmptyArray() {
        String[] empty = new String[0];
        socketWrapper.setEnabledProtocols(empty);
        Mockito.verify(mockDelegate).setEnabledProtocols(empty);
    }

    @Test
    public void setEnabledCipherSuites_WithNullArray_ShouldForwardNull() {
        socketWrapper.setEnabledCipherSuites(null);
        Mockito.verify(mockDelegate).setEnabledCipherSuites((String[]) null);
    }

    @Test
    public void setEnabledCipherSuites_WithEmptyArray_ShouldForwardEmptyArray() {
        String[] empty = new String[0];
        socketWrapper.setEnabledCipherSuites(empty);
        Mockito.verify(mockDelegate).setEnabledCipherSuites(empty);
    }

    @Test(expected = NullPointerException.class)
    public void methodCalls_WhenDelegateIsNull_ShouldThrowNPE() {
        SSLConfigurableServerSocket broken = new SSLConfigurableServerSocket(null);
        // Any method call should cause a NPE because the delegate is null
        broken.getDefaultProtocols();
    }

    @Test
    public void getDefaultProtocols_WhenDelegateThrowsRuntimeException_ShouldPropagate() {
        RuntimeException ex = new RuntimeException("delegate failure");
        Mockito.when(mockDelegate.getEnabledProtocols()).thenThrow(ex);

        try {
            socketWrapper.getDefaultProtocols();
            fail("Expected RuntimeException to be propagated");
        } catch (RuntimeException e) {
            assertSame("Exception should be the same instance thrown by delegate", ex, e);
        }
    }

    @Test
    public void setEnabledProtocols_WhenDelegateThrowsException_ShouldPropagate() {
        IllegalArgumentException ex = new IllegalArgumentException("invalid protocol");
        Mockito.doThrow(ex).when(mockDelegate).setEnabledProtocols(Mockito.any(String[].class));

        try {
            socketWrapper.setEnabledProtocols(new String[] { "INVALID" });
            fail("Expected IllegalArgumentException to be propagated");
        } catch (IllegalArgumentException e) {
            assertSame(ex, e);
        }
    }

    // -----------------------------------------------------------------------
    //  Verification of internal state via behavior (no direct field access)
    // -----------------------------------------------------------------------

    @Test
    public void multipleCalls_ShouldAlwaysDelegateCorrectly() {
        String[] protocols1 = new String[] { "TLSv1.2" };
        String[] protocols2 = new String[] { "TLSv1.3" };
        String[] suites1 = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" };
        String[] suites2 = new String[] { "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384" };

        socketWrapper.setEnabledProtocols(protocols1);
        socketWrapper.setEnabledProtocols(protocols2);
        socketWrapper.setEnabledCipherSuites(suites1);
        socketWrapper.setEnabledCipherSuites(suites2);

        // Capture the arguments to ensure the correct sequences were passed
        ArgumentCaptor<String[]> protocolCaptor = ArgumentCaptor.forClass(String[].class);
        ArgumentCaptor<String[]> suiteCaptor = ArgumentCaptor.forClass(String[].class);

        Mockito.verify(mockDelegate, Mockito.times(2)).setEnabledProtocols(protocolCaptor.capture());
        Mockito.verify(mockDelegate, Mockito.times(2)).setEnabledCipherSuites(suiteCaptor.capture());

        assertArrayEquals(protocols1, protocolCaptor.getAllValues().get(0));
        assertArrayEquals(protocols2, protocolCaptor.getAllValues().get(1));
        assertArrayEquals(suites1, suiteCaptor.getAllValues().get(0));
        assertArrayEquals(suites2, suiteCaptor.getAllValues().get(1));
    }
}
