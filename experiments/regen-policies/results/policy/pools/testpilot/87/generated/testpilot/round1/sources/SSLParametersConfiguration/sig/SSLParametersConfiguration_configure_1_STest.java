package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.net.ssl.SSLConfigurable;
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
        config.setEnabledProtocols("TLSv1.2,TLSv1.3");
        config.setEnabledCipherSuites(
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256,TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384");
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
        String[] expectedProtocols = new String[]{"TLSv1.2", "TLSv1.3"};
        assertArrayEquals("Enabled protocols should be set correctly", expectedProtocols,
                protocolsCaptor.getValue());

        // enabled cipher suites
        ArgumentCaptor<String[]> cipherCaptor = ArgumentCaptor.forClass(String[].class);
        verify(socket, times(1)).setEnabledCipherSuites(cipherCaptor.capture());
        String[] expectedCiphers = new String[]{
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"
        };
        assertArrayEquals("Enabled cipher suites should be set correctly", expectedCiphers,
                cipherCaptor.getValue());

        // need client auth
        verify(socket, times(1)).setNeedClientAuth(true);
        // want client auth
        verify(socket, times(1)).setWantClientAuth(false);

        // No other interactions should have occurred
        verifyNoMoreInteractions(socket);
    }
}
