package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLParameters;

/**
 * Tests for {@link SSLConfigurableSocket#setHostnameVerification(boolean)}.
 */
public class SSLConfigurableSocket_setHostnameVerification_9_SBTest {

    @Test
    public void testSetHostnameVerification() {
        // -------------------------------------------------
        // Arrange – create a mock delegate SSLSocket
        // -------------------------------------------------
        SSLSocket delegate = Mockito.mock(SSLSocket.class);
        SSLParameters initialParams = new SSLParameters(); // empty, mutable instance
        Mockito.when(delegate.getSSLParameters()).thenReturn(initialParams);

        // The class under test wraps the delegate
        SSLConfigurableSocket socket = new SSLConfigurableSocket(delegate);

        // -------------------------------------------------
        // Act – enable hostname verification
        // -------------------------------------------------
        socket.setHostnameVerification(true);

        // -------------------------------------------------
        // Assert – delegate should receive updated SSLParameters
        // -------------------------------------------------
        ArgumentCaptor<SSLParameters> captor = ArgumentCaptor.forClass(SSLParameters.class);
        Mockito.verify(delegate).setSSLParameters(captor.capture());
        SSLParameters capturedParams = captor.getValue();

        // The endpoint identification algorithm must be set to "HTTPS"
        assertEquals("HTTPS", capturedParams.getEndpointIdentificationAlgorithm());

        // -------------------------------------------------
        // Act – disable hostname verification (should be a no‑op)
        // -------------------------------------------------
        Mockito.reset(delegate); // clear previous interactions
        socket.setHostnameVerification(false);

        // -------------------------------------------------
        // Assert – no interaction with the delegate when disabled
        // -------------------------------------------------
        // In newer versions of Mockito, verifyZeroInteractions has been replaced by verifyNoInteractions
        Mockito.verifyNoInteractions(delegate);
    }
}
