package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SSLParametersConfiguration_configure_1_STest {

    @Test
    public void testConfigure() {
        // Arrange – create a configuration with all options set
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // The real SSLParametersConfiguration expects arrays, not comma‑separated strings
        String[] enabledProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        config.setEnabledProtocols(enabledProtocols);

        String[] enabledCipherSuites = new String[] {
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"
        };
        config.setEnabledCipherSuites(enabledCipherSuites);

        config.setNeedClientAuth(true);
        config.setWantClientAuth(false);

        // Mock the SSLConfigurable that will receive the configuration
        SSLConfigurable socket = Mockito.mock(SSLConfigurable.class);

        // Act – apply the configuration
        config.configure(socket);

        // Assert – verify that the socket received the expected values

        // enabled protocols
        ArgumentCaptor<String[]> protocolsCaptor = ArgumentCaptor.forClass(String[].class);
        verify(socket, times(1)).setEnabledProtocols(protocolsCaptor.capture());
        assertArrayEquals("Enabled protocols should be set correctly",
                enabledProtocols, protocolsCaptor.getValue());

        // enabled cipher suites
        ArgumentCaptor<String[]> cipherCaptor = ArgumentCaptor.forClass(String[].class);
        verify(socket, times(1)).setEnabledCipherSuites(cipherCaptor.capture());
        assertArrayEquals("Enabled cipher suites should be set correctly",
                enabledCipherSuites, cipherCaptor.getValue());

        // need client auth
        verify(socket, times(1)).setNeedClientAuth(true);
        // want client auth
        verify(socket, times(1)).setWantClientAuth(false);

        // No other interactions should have occurred
        verifyNoMoreInteractions(socket);
    }
}
