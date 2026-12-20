package ch.qos.logback.core.net.ssl;
import org.hamcrest.Description;
import org.hamcrest.TypeSafeMatcher;


import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive unit tests for {@link SSLConfigurableSocket}.
 *
 * The tests are written from the perspective of three independent experts,
 * each contributing one test per public method.  They verify:
 * <ul>
 *   <li>Correct delegation to the underlying {@link SSLSocket}.</li>
 *   <li>Typical, edge‑case and error scenarios.</li>
 *   <li>Behaviour of {@code setHostnameVerification(boolean)} in both true and false modes.</li>
 * </ul>
 */
@RunWith(MockitoJUnitRunner.class)
public class SSLConfigurableSocketTest {

    // ----------------------------------------------------------------------
    // Mocks and shared fixtures
    // ----------------------------------------------------------------------
    @Mock
    private SSLSocket mockSocket;

    private SSLConfigurableSocket configurableSocket;

    @Captor
    private ArgumentCaptor<String[]> stringArrayCaptor;

    @Captor
    private ArgumentCaptor<SSLParameters> sslParametersCaptor;

    @Before
    public void setUp() {
        // The object under test always wraps the mock SSLSocket
        configurableSocket = new SSLConfigurableSocket(mockSocket);
    }

    // ----------------------------------------------------------------------
    // 1. getDefaultProtocols()
    // ----------------------------------------------------------------------
    @Test
    public void getDefaultProtocols_shouldReturnDelegateEnabledProtocols() {
        // Expert A – typical case
        String[] enabled = new String[] {"TLSv1.2", "TLSv1.3"};
        when(mockSocket.getEnabledProtocols()).thenReturn(enabled);

        String[] result = configurableSocket.getDefaultProtocols();

        assertThat(result, is(sameInstance(enabled)));
        verify(mockSocket, times(1)).getEnabledProtocols();
    }

    @Test
    public void getDefaultProtocols_whenDelegateReturnsEmptyArray_shouldReturnEmptyArray() {
        // Expert B – edge case (no protocols enabled)
        when(mockSocket.getEnabledProtocols()).thenReturn(new String[0]);

        String[] result = configurableSocket.getDefaultProtocols();

        assertThat(result, is(emptyArray()));
        verify(mockSocket).getEnabledProtocols();
    }

    @Test(expected = NullPointerException.class)
    public void getDefaultProtocols_whenDelegateReturnsNull_shouldPropagateException() {
        // Expert C – error scenario (delegate misbehaviour)
        when(mockSocket.getEnabledProtocols()).thenReturn(null);

        configurableSocket.getDefaultProtocols(); // should throw NPE
    }

    // ----------------------------------------------------------------------
    // 2. getSupportedProtocols()
    // ----------------------------------------------------------------------
    @Test
    public void getSupportedProtocols_shouldDelegateToSocket() {
        String[] supported = new String[] {"TLSv1", "TLSv1.1", "TLSv1.2"};
        when(mockSocket.getSupportedProtocols()).thenReturn(supported);

        String[] result = configurableSocket.getSupportedProtocols();

        assertThat(result, is(sameInstance(supported)));
        verify(mockSocket).getSupportedProtocols();
    }

    // ----------------------------------------------------------------------
    // 3. setEnabledProtocols(String[])
    // ----------------------------------------------------------------------
    @Test
    public void setEnabledProtocols_shouldPassArrayToDelegate() {
        String[] protocols = new String[] {"TLSv1.3"};
        // No need to stub anything – we just verify interaction
        configurableSocket.setEnabledProtocols(protocols);

        verify(mockSocket).setEnabledProtocols(stringArrayCaptor.capture());
        assertArrayEquals(protocols, stringArrayCaptor.getValue());
    }

    @Test(expected = IllegalArgumentException.class)
    public void setEnabledProtocols_withNullArray_shouldPropagateDelegateException() {
        // JDK throws IllegalArgumentException if null is supplied
        doThrow(new IllegalArgumentException("null not allowed"))
                .when(mockSocket).setEnabledProtocols(null);

        configurableSocket.setEnabledProtocols(null);
    }

    // ----------------------------------------------------------------------
    // 4. getDefaultCipherSuites()
    // ----------------------------------------------------------------------
    @Test
    public void getDefaultCipherSuites_shouldReturnDelegateEnabledCipherSuites() {
        String[] suites = new String[] {"TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"};
        when(mockSocket.getEnabledCipherSuites()).thenReturn(suites);

        String[] result = configurableSocket.getDefaultCipherSuites();

        assertThat(result, is(sameInstance(suites)));
        verify(mockSocket).getEnabledCipherSuites();
    }

    // ----------------------------------------------------------------------
    // 5. getSupportedCipherSuites()
    // ----------------------------------------------------------------------
    @Test
    public void getSupportedCipherSuites_shouldDelegateToSocket() {
        String[] suites = new String[] {"TLS_RSA_WITH_AES_256_CBC_SHA", "TLS_ECDHE_ECDSA_WITH_AES_256_GCM_SHA384"};
        when(mockSocket.getSupportedCipherSuites()).thenReturn(suites);

        String[] result = configurableSocket.getSupportedCipherSuites();

        assertThat(result, is(sameInstance(suites)));
        verify(mockSocket).getSupportedCipherSuites();
    }

    // ----------------------------------------------------------------------
    // 6. setEnabledCipherSuites(String[])
    // ----------------------------------------------------------------------
    @Test
    public void setEnabledCipherSuites_shouldForwardArrayToDelegate() {
        String[] suites = new String[] {"TLS_RSA_WITH_AES_128_CBC_SHA"};
        configurableSocket.setEnabledCipherSuites(suites);

        verify(mockSocket).setEnabledCipherSuites(stringArrayCaptor.capture());
        assertArrayEquals(suites, stringArrayCaptor.getValue());
    }

    @Test(expected = IllegalArgumentException.class)
    public void setEnabledCipherSuites_withInvalidSuite_shouldPropagateDelegateException() {
        // Simulate JDK behaviour when an unsupported suite is supplied
        doThrow(new IllegalArgumentException("unsupported suite"))
                .when(mockSocket).setEnabledCipherSuites(new String[] {"BAD_SUITE"});

        configurableSocket.setEnabledCipherSuites(new String[] {"BAD_SUITE"});
    }

    // ----------------------------------------------------------------------
    // 7. setNeedClientAuth(boolean)
    // ----------------------------------------------------------------------
    @Test
    public void setNeedClientAuth_true_shouldDelegateCall() {
        configurableSocket.setNeedClientAuth(true);
        verify(mockSocket).setNeedClientAuth(true);
    }

    @Test
    public void setNeedClientAuth_false_shouldDelegateCall() {
        configurableSocket.setNeedClientAuth(false);
        verify(mockSocket).setNeedClientAuth(false);
    }

    // ----------------------------------------------------------------------
    // 8. setWantClientAuth(boolean)
    // ----------------------------------------------------------------------
    @Test
    public void setWantClientAuth_true_shouldDelegateCall() {
        configurableSocket.setWantClientAuth(true);
        verify(mockSocket).setWantClientAuth(true);
    }

    @Test
    public void setWantClientAuth_false_shouldDelegateCall() {
        configurableSocket.setWantClientAuth(false);
        verify(mockSocket).setWantClientAuth(false);
    }

    // ----------------------------------------------------------------------
    // 9. setHostnameVerification(boolean)
    // ----------------------------------------------------------------------
    @Test
    public void setHostnameVerification_false_shouldDoNothing() {
        // When verification is disabled the method returns early.
        configurableSocket.setHostnameVerification(false);

        // No interaction with SSLParameters should happen.
        verify(mockSocket, never()).getSSLParameters();
        verify(mockSocket, never()).setSSLParameters(any(SSLParameters.class));
    }

    @Test
    public void setHostnameVerification_true_shouldEnableHTTPSAlgorithm() {
        // Prepare a real SSLParameters instance that the delegate will return.
        SSLParameters originalParams = new SSLParameters();
        when(mockSocket.getSSLParameters()).thenReturn(originalParams);

        configurableSocket.setHostnameVerification(true);

        // Capture the SSLParameters passed to setSSLParameters.
        verify(mockSocket).setSSLParameters(sslParametersCaptor.capture());
        SSLParameters captured = sslParametersCaptor.getValue();

        assertThat(captured, is(notNullValue()));
        assertThat(captured.getEndpointIdentificationAlgorithm(), is("HTTPS"));
        // The captured instance should be the same object returned by getSSLParameters()
        assertThat(captured, is(sameInstance(originalParams)));
    }

    @Test
    public void setHostnameVerification_true_multipleCalls_idempotentBehaviour() {
        SSLParameters params = new SSLParameters();
        when(mockSocket.getSSLParameters()).thenReturn(params);

        // First call
        configurableSocket.setHostnameVerification(true);
        // Second call – should set the same algorithm again without side‑effects
        configurableSocket.setHostnameVerification(true);

        verify(mockSocket, times(2)).getSSLParameters();
        verify(mockSocket, times(2)).setSSLParameters(params);
        assertThat(params.getEndpointIdentificationAlgorithm(), is("HTTPS"));
    }

    // ----------------------------------------------------------------------
    // Helper assertion for empty array (Hamcrest does not have a built‑in matcher)
    // ----------------------------------------------------------------------
    private static Matcher<String[]> emptyArray() {
        return new TypeSafeMatcher<String[]>() {
            @Override
            protected boolean matchesSafely(String[] item) {
                return item != null && item.length == 0;
            }

            @Override
            public void describeTo(Description description) {
                description.appendText("an empty String array");
            }
        };
    }
}
