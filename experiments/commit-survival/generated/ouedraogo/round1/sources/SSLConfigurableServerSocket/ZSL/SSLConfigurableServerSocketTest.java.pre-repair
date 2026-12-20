package ch.qos.logback.core.net.ssl;

import javax.net.ssl.SSLServerSocket;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class SSLConfigurableServerSocketTest {

    private SSLServerSocket mockSocket;
    private SSLConfigurableServerSocket wrapper;

    @Before
    public void setUp() {
        mockSocket = mock(SSLServerSocket.class);
        wrapper = new SSLConfigurableServerSocket(mockSocket);
    }

    @After
    public void tearDown() {
        // Verify that no unexpected interactions happened
        verifyNoMoreInteractions(mockSocket);
    }

    @Test
    public void testGetDefaultProtocolsReturnsDelegateValue() {
        String[] protocols = new String[] { "TLSv1.2", "TLSv1.3" };
        when(mockSocket.getEnabledProtocols()).thenReturn(protocols);

        String[] result = wrapper.getDefaultProtocols();

        assertThat(result, is(sameInstance(protocols)));
        verify(mockSocket).getEnabledProtocols();
    }

    @Test
    public void testGetSupportedProtocolsReturnsDelegateValue() {
        String[] supported = new String[] { "TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3" };
        when(mockSocket.getSupportedProtocols()).thenReturn(supported);

        String[] result = wrapper.getSupportedProtocols();

        assertThat(result, is(sameInstance(supported)));
        verify(mockSocket).getSupportedProtocols();
    }

    @Test
    public void testSetEnabledProtocolsForwardsArray() {
        String[] newProtocols = new String[] { "TLSv1.3" };
        wrapper.setEnabledProtocols(newProtocols);

        ArgumentCaptor<String[]> captor = ArgumentCaptor.forClass(String[].class);
        verify(mockSocket).setEnabledProtocols(captor.capture());

        assertArrayEquals(newProtocols, captor.getValue());
    }

    @Test
    public void testSetEnabledProtocolsAcceptsNull() {
        // According to the wrapper contract, null should be passed through unchanged
        wrapper.setEnabledProtocols(null);
        verify(mockSocket).setEnabledProtocols(isNull());
    }

    @Test
    public void testGetDefaultCipherSuitesReturnsDelegateValue() {
        String[] suites = new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" };
        when(mockSocket.getEnabledCipherSuites()).thenReturn(suites);

        String[] result = wrapper.getDefaultCipherSuites();

        assertThat(result, is(sameInstance(suites)));
        verify(mockSocket).getEnabledCipherSuites();
    }

    @Test
    public void testGetSupportedCipherSuitesReturnsDelegateValue() {
        String[] supported = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384" };
        when(mockSocket.getSupportedCipherSuites()).thenReturn(supported);

        String[] result = wrapper.getSupportedCipherSuites();

        assertThat(result, is(sameInstance(supported)));
        verify(mockSocket).getSupportedCipherSuites();
    }

    @Test
    public void testSetEnabledCipherSuitesForwardsArray() {
        String[] newSuites = new String[] { "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384" };
        wrapper.setEnabledCipherSuites(newSuites);

        ArgumentCaptor<String[]> captor = ArgumentCaptor.forClass(String[].class);
        verify(mockSocket).setEnabledCipherSuites(captor.capture());

        assertArrayEquals(newSuites, captor.getValue());
    }

    @Test
    public void testSetEnabledCipherSuitesAcceptsNull() {
        wrapper.setEnabledCipherSuites(null);
        verify(mockSocket).setEnabledCipherSuites(isNull());
    }

    @Test
    public void testSetNeedClientAuthForwardsFlag() {
        wrapper.setNeedClientAuth(true);
        verify(mockSocket).setNeedClientAuth(true);

        wrapper.setNeedClientAuth(false);
        verify(mockSocket).setNeedClientAuth(false);
    }

    @Test
    public void testSetWantClientAuthForwardsFlag() {
        wrapper.setWantClientAuth(true);
        verify(mockSocket).setWantClientAuth(true);

        wrapper.setWantClientAuth(false);
        verify(mockSocket).setWantClientAuth(false);
    }

    @Test
    public void testSetHostnameVerificationIsNoOp() {
        // The method should not interact with the delegate at all
        wrapper.setHostnameVerification(true);
        wrapper.setHostnameVerification(false);

        // No interaction with mockSocket for hostname verification
        // verifyNoMoreInteractions already called in tearDown will ensure this
    }

    @Test
    public void testMultipleCallsMaintainStateIndependently() {
        // Configure mock responses
        when(mockSocket.getEnabledProtocols()).thenReturn(new String[] { "TLSv1.2" });
        when(mockSocket.getSupportedProtocols()).thenReturn(new String[] { "TLSv1", "TLSv1.2", "TLSv1.3" });
        when(mockSocket.getEnabledCipherSuites()).thenReturn(new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" });
        when(mockSocket.getSupportedCipherSuites()).thenReturn(new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384" });

        // First call
        assertArrayEquals(new String[] { "TLSv1.2" }, wrapper.getDefaultProtocols());
        // Second call
        assertArrayEquals(new String[] { "TLSv1", "TLSv1.2", "TLSv1.3" }, wrapper.getSupportedProtocols());

        // Set new protocols and verify forwarding
        String[] newProtocols = new String[] { "TLSv1.3" };
        wrapper.setEnabledProtocols(newProtocols);
        verify(mockSocket).setEnabledProtocols(newProtocols);

        // Cipher suites
        assertArrayEquals(new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" }, wrapper.getDefaultCipherSuites());
        assertArrayEquals(new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384" }, wrapper.getSupportedCipherSuites());

        String[] newSuites = new String[] { "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384" };
        wrapper.setEnabledCipherSuites(newSuites);
        verify(mockSocket).setEnabledCipherSuites(newSuites);

        // Client auth flags
        wrapper.setNeedClientAuth(true);
        wrapper.setWantClientAuth(false);
        verify(mockSocket).setNeedClientAuth(true);
        verify(mockSocket).setWantClientAuth(false);
    }
}
