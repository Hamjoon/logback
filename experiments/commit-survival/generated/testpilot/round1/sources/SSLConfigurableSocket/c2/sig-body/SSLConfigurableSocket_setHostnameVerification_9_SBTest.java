package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLParameters;

/**
 * Tests for {@link SSLConfigurableSocket#setHostnameVerification(boolean)}.
 * The test verifies both the “enabled” and “disabled” branches in a single
 * {@code @Test} method as required.
 */
public class SSLConfigurableSocket_setHostnameVerification_9_SBTest {

    @Test
    public void testSetHostnameVerification() throws Exception {
        // --------------------------------------------------------------------
        // 1. Verify that when hostname verification is disabled, the method
        //    returns early and does not touch the delegate.
        // --------------------------------------------------------------------
        SSLSocket delegateFalse = mock(SSLSocket.class);
        SSLConfigurableSocket socketFalse = new SSLConfigurableSocket(delegateFalse);

        socketFalse.setHostnameVerification(false);

        // No interaction with the delegate should have happened.
        verifyNoInteractions(delegateFalse);

        // --------------------------------------------------------------------
        // 2. Verify that when hostname verification is enabled, the delegate's
        //    SSLParameters are obtained, modified and set back.
        // --------------------------------------------------------------------
        SSLSocket delegateTrue = mock(SSLSocket.class);
        SSLParameters mockParams = mock(SSLParameters.class);
        when(delegateTrue.getSSLParameters()).thenReturn(mockParams);

        SSLConfigurableSocket socketTrue = new SSLConfigurableSocket(delegateTrue);

        socketTrue.setHostnameVerification(true);

        // The delegate must have been asked for its SSLParameters.
        verify(delegateTrue, times(1)).getSSLParameters();

        // The endpoint identification algorithm must be set to "HTTPS".
        verify(mockParams, times(1)).setEndpointIdentificationAlgorithm("HTTPS");

        // The modified parameters must be set back on the delegate.
        verify(delegateTrue, times(1)).setSSLParameters(mockParams);
    }
}
