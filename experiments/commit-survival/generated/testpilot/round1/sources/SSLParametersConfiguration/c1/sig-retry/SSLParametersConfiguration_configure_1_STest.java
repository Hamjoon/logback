package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ssl.SSLParameters;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SSLParametersConfiguration_configure_1_STest {

    @Test
    public void testConfigure() {
        // Arrange: create a configuration with a few non‑default values
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // The current Logback API expects arrays for these setters
        cfg.setEnabledProtocols(new String[] { "TLSv1.2", "TLSv1.3" });
        cfg.setEnabledCipherSuites(new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" });
        cfg.setNeedClientAuth(true);
        cfg.setWantClientAuth(false);

        // Mock an SSLConfigurable that will receive the configuration
        SSLConfigurable socket = Mockito.mock(SSLConfigurable.class);

        // Act: apply the configuration
        cfg.configure(socket);

        // Assert: verify that the socket received the expected values
        verify(socket, times(1)).setEnabledProtocols(
                new String[] { "TLSv1.2", "TLSv1.3" });
        verify(socket, times(1)).setEnabledCipherSuites(
                new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" });
        verify(socket, times(1)).setNeedClientAuth(true);
        verify(socket, times(1)).setWantClientAuth(false);

        // No SSLParameters should be set when none are supplied
        verify(socket, never()).setSSLParameters(Mockito.<SSLParameters>any());
    }
}
