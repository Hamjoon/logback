package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLParameters;

/**
 * Tests for {@link SSLConfigurableSocket#setHostnameVerification(boolean)}.
 */
public class SSLConfigurableSocket_setHostnameVerification_9_SBTest {

    @Test
    public void testSetHostnameVerification() {
        // ------------------------------------------------------------
        // Scenario 1: hostnameVerification == false
        // ------------------------------------------------------------
        SSLSocket delegateFalse = mock(SSLSocket.class);
        SSLConfigurableSocket socketFalse = new SSLConfigurableSocket(delegateFalse);

        // invoke with false – method should return immediately
        socketFalse.setHostnameVerification(false);

        // verify that no SSL‑related methods were called on the delegate
        verify(delegateFalse, never()).getSSLParameters();
        verify(delegateFalse, never()).setSSLParameters(any(SSLParameters.class));

        // ------------------------------------------------------------
        // Scenario 2: hostnameVerification == true
        // ------------------------------------------------------------
        SSLSocket delegateTrue = mock(SSLSocket.class);
        SSLParameters mockParams = mock(SSLParameters.class);

        // stub the delegate to return our mock SSLParameters
        when(delegateTrue.getSSLParameters()).thenReturn(mockParams);

        SSLConfigurableSocket socketTrue = new SSLConfigurableSocket(delegateTrue);

        // invoke with true – method should configure endpoint identification
        socketTrue.setHostnameVerification(true);

        // verify that the delegate's SSLParameters were retrieved
        verify(delegateTrue).getSSLParameters();

        // verify that the endpoint identification algorithm was set to "HTTPS"
        verify(mockParams).setEndpointIdentificationAlgorithm("HTTPS");

        // verify that the (modified) SSLParameters were set back on the delegate
        verify(delegateTrue).setSSLParameters(mockParams);
    }
}
