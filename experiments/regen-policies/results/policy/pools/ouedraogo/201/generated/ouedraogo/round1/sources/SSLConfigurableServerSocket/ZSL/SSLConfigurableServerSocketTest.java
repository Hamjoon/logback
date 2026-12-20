package ch.qos.logback.core.net.ssl;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InOrder;

import javax.net.ssl.SSLServerSocket;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class SSLConfigurableServerSocketTest {

    private SSLServerSocket mockSocket;
    private SSLConfigurableServerSocket wrapper;

    @Before
    public void setUp() {
        // Create a Mockito mock of the JDK class SSLServerSocket.
        mockSocket = mock(SSLServerSocket.class);
        wrapper = new SSLConfigurableServerSocket(mockSocket);
    }

    @Test
    public void testGetDefaultProtocolsDelegates() {
        String[] enabled = new String[] {"TLSv1.2", "TLSv1.3"};
        when(mockSocket.getEnabledProtocols()).thenReturn(enabled);

        String[] result = wrapper.getDefaultProtocols();

        assertArrayEquals("Wrapper should return the same protocols as the delegate",
                enabled, result);
        verify(mockSocket, times(1)).getEnabledProtocols();
        verifyNoMoreInteractions(mockSocket);
    }

    @Test
    public void testGetSupportedProtocolsDelegates() {
        String[] supported = new String[] {"TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3"};
        when(mockSocket.getSupportedProtocols()).thenReturn(supported);

        String[] result = wrapper.getSupportedProtocols();

        assertArrayEquals(supported, result);
        verify(mockSocket, times(1)).getSupportedProtocols();
        verifyNoMoreInteractions(mockSocket);
    }

    @Test
    public void testSetEnabledProtocolsDelegates() {
        String[] protocols = new String[] {"TLSv1.3"};
        // No need to stub; we just verify interaction.
        wrapper.setEnabledProtocols(protocols);
        verify(mockSocket, times(1)).setEnabledProtocols(protocols);
        verifyNoMoreInteractions(mockSocket);
    }

    @Test
    public void testGetDefaultCipherSuitesDelegates() {
        String[] suites = new String[] {"TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384"};
        when(mockSocket.getEnabledCipherSuites()).thenReturn(suites);

        String[] result = wrapper.getDefaultCipherSuites();

        assertArrayEquals(suites, result);
        verify(mockSocket, times(1)).getEnabledCipherSuites();
        verifyNoMoreInteractions(mockSocket);
    }

    @Test
    public void testGetSupportedCipherSuitesDelegates() {
        String[] suites = new String[] {"TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA"};
        when(mockSocket.getSupportedCipherSuites()).thenReturn(suites);

        String[] result = wrapper.getSupportedCipherSuites();

        assertArrayEquals(suites, result);
        verify(mockSocket, times(1)).getSupportedCipherSuites();
        verifyNoMoreInteractions(mockSocket);
    }

    @Test
    public void testSetEnabledCipherSuitesDelegates() {
        String[] suites = new String[] {"TLS_RSA_WITH_AES_128_CBC_SHA"};
        wrapper.setEnabledCipherSuites(suites);
        verify(mockSocket, times(1)).setEnabledCipherSuites(suites);
        verifyNoMoreInteractions(mockSocket);
    }

    @Test
    public void testSetNeedClientAuthDelegates() {
        wrapper.setNeedClientAuth(true);
        wrapper.setNeedClientAuth(false);

        InOrder inOrder = inOrder(mockSocket);
        inOrder.verify(mockSocket).setNeedClientAuth(true);
        inOrder.verify(mockSocket).setNeedClientAuth(false);
        verifyNoMoreInteractions(mockSocket);
    }

    @Test
    public void testSetWantClientAuthDelegates() {
        wrapper.setWantClientAuth(true);
        wrapper.setWantClientAuth(false);

        InOrder inOrder = inOrder(mockSocket);
        inOrder.verify(mockSocket).setWantClientAuth(true);
        inOrder.verify(mockSocket).setWantClientAuth(false);
        verifyNoMoreInteractions(mockSocket);
    }

    @Test
    public void testSetHostnameVerificationDoesNothing() {
        // The method is a no‑op for server sockets; ensure no interaction occurs.
        wrapper.setHostnameVerification(true);
        wrapper.setHostnameVerification(false);

        // No interaction with the delegate should have happened.
        verifyZeroInteractions(mockSocket);
    }

    @Test
    public void testNullArgumentsAreForwarded() {
        // Passing null should be delegated unchanged; the underlying SSLServerSocket
        // will decide whether to throw an exception. We only verify the delegation.
        wrapper.setEnabledProtocols(null);
        wrapper.setEnabledCipherSuites(null);
        verify(mockSocket).setEnabledProtocols(null);
        verify(mockSocket).setEnabledCipherSuites(null);
        verifyNoMoreInteractions(mockSocket);
    }
}
