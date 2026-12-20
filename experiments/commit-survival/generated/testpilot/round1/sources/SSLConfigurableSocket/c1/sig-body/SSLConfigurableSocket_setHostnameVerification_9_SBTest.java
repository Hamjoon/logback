package ch.qos.logback.core.net.ssl;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLParameters;
import static org.mockito.Mockito.*;

public class SSLConfigurableSocket_setHostnameVerification_9_SBTest {

    @Test
    public void testSetHostnameVerification() {
        // -------------------------------------------------
        // 1) hostnameVerification == false  -> no interaction
        // -------------------------------------------------
        SSLSocket delegateFalse = mock(SSLSocket.class);
        SSLConfigurableSocket socketFalse = new SSLConfigurableSocket(delegateFalse);

        socketFalse.setHostnameVerification(false);

        // verify that the delegate was not touched
        verify(delegateFalse, never()).getSSLParameters();
        verify(delegateFalse, never()).setSSLParameters(any(SSLParameters.class));

        // -------------------------------------------------
        // 2) hostnameVerification == true  -> endpoint algorithm set to "HTTPS"
        // -------------------------------------------------
        SSLSocket delegateTrue = mock(SSLSocket.class);
        SSLParameters originalParams = new SSLParameters(); // fresh instance
        when(delegateTrue.getSSLParameters()).thenReturn(originalParams);

        SSLConfigurableSocket socketTrue = new SSLConfigurableSocket(delegateTrue);

        socketTrue.setHostnameVerification(true);

        // delegate should have been asked for its SSLParameters
        verify(delegateTrue, times(1)).getSSLParameters();

        // capture the SSLParameters passed to setSSLParameters
        ArgumentCaptor<SSLParameters> captor = ArgumentCaptor.forClass(SSLParameters.class);
        verify(delegateTrue, times(1)).setSSLParameters(captor.capture());

        SSLParameters capturedParams = captor.getValue();
        assertEquals("HTTPS", capturedParams.getEndpointIdentificationAlgorithm());
    }
}
