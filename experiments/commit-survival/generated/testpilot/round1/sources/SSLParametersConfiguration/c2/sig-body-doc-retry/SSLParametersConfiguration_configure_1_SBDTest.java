package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SSLParametersConfiguration_configure_1_SBDTest {

    @Test
    public void testConfigure() {
        // ----- arrange -------------------------------------------------------
        // Create a configuration instance and set all configurable properties.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // enable two protocols, one of which is not supported to test filtering
        config.setEnabledProtocols(new String[]{"TLSv1.2", "TLSv1.3"});

        // enable two cipher suites, both supported
        config.setEnabledCipherSuites(new String[]{
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"
        });

        // client‑auth flags
        config.setNeedClientAuth(Boolean.TRUE);
        config.setWantClientAuth(Boolean.FALSE);

        // hostname verification mode
        config.setHostnameVerification(HostnameVerifier.STRICT);

        // Mock an SSLConfigurable that reports supported/default values.
        SSLConfigurable socket = Mockito.mock(SSLConfigurable.class);
        Mockito.when(socket.getSupportedProtocols())
                .thenReturn(new String[]{"TLSv1", "TLSv1.2", "TLSv1.3"});
        Mockito.when(socket.getDefaultProtocols())
                .thenReturn(new String[]{"TLSv1.2"});
        Mockito.when(socket.getSupportedCipherSuites())
                .thenReturn(new String[]{
                        "TLS_RSA_WITH_AES_128_CBC_SHA",
                        "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"
                });
        Mockito.when(socket.getDefaultCipherSuites())
                .thenReturn(new String[]{"TLS_RSA_WITH_AES_128_CBC_SHA"});

        // ----- act -----------------------------------------------------------
        config.configure(socket);

        // ----- assert ---------------------------------------------------------
        // Verify that only the supported protocols were enabled.
        ArgumentCaptor<String[]> protocolsCaptor = ArgumentCaptor.forClass(String[].class);
        Mockito.verify(socket).setEnabledProtocols(protocolsCaptor.capture());
        assertArrayEquals(
                new String[]{"TLSv1.2", "TLSv1.3"},
                protocolsCaptor.getValue()
        );

        // Verify that only the supported cipher suites were enabled.
        ArgumentCaptor<String[]> cipherCaptor = ArgumentCaptor.forClass(String[].class);
        Mockito.verify(socket).setEnabledCipherSuites(cipherCaptor.capture());
        assertArrayEquals(
                new String[]{
                        "TLS_RSA_WITH_AES_128_CBC_SHA",
                        "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"
                },
                cipherCaptor.getValue()
        );

        // Verify client‑auth flags.
        Mockito.verify(socket).setNeedClientAuth(true);
        Mockito.verify(socket).setWantClientAuth(false);

        // Verify hostname verification mode.
        Mockito.verify(socket).setHostnameVerification(HostnameVerifier.STRICT);
    }
}
