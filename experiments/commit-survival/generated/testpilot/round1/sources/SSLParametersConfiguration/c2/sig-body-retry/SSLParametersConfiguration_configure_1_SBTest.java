package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLParametersConfiguration_configure_1_SBTest {

    @Test
    public void testConfigure() {
        // ----- arrange -------------------------------------------------------
        // mock the SSLConfigurable socket
        SSLConfigurable socket = Mockito.mock(SSLConfigurable.class);
        Mockito.when(socket.getSupportedProtocols())
                .thenReturn(new String[]{"TLSv1.2", "TLSv1.3", "SSLv3"});
        Mockito.when(socket.getDefaultProtocols())
                .thenReturn(new String[]{"TLSv1.2"});
        Mockito.when(socket.getSupportedCipherSuites())
                .thenReturn(new String[]{
                        "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                        "TLS_RSA_WITH_AES_128_GCM_SHA256",
                        "TLS_DHE_RSA_WITH_AES_128_GCM_SHA256"
                });
        Mockito.when(socket.getDefaultCipherSuites())
                .thenReturn(new String[]{"TLS_RSA_WITH_AES_128_GCM_SHA256"});

        // spy the configuration object so we can verify the protected addInfo call
        SSLParametersConfiguration config = Mockito.spy(new SSLParametersConfiguration());

        // set configuration values – the current API expects arrays / booleans
        config.setEnabledProtocols(new String[]{"TLSv1.2", "TLSv1.3"});
        config.setEnabledCipherSuites(new String[]{"TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"});
        config.setNeedClientAuth(true);
        config.setWantClientAuth(false);
        // hostname verification is a boolean flag in this version of the API
        config.setHostnameVerification(true);

        // ----- act -----------------------------------------------------------
        config.configure(socket);

        // ----- assert ---------------------------------------------------------
        // verify enabled protocols
        ArgumentCaptor<String[]> protocolsCaptor = ArgumentCaptor.forClass(String[].class);
        Mockito.verify(socket).setEnabledProtocols(protocolsCaptor.capture());
        String[] enabledProtocols = protocolsCaptor.getValue();
        assertThat(enabledProtocols, arrayContainingInAnyOrder("TLSv1.2", "TLSv1.3"));

        // verify enabled cipher suites
        ArgumentCaptor<String[]> cipherCaptor = ArgumentCaptor.forClass(String[].class);
        Mockito.verify(socket).setEnabledCipherSuites(cipherCaptor.capture());
        String[] enabledCiphers = cipherCaptor.getValue();
        assertThat(enabledCiphers, arrayContaining("TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"));

        // verify client‑auth flags
        Mockito.verify(socket).setNeedClientAuth(true);
        Mockito.verify(socket).setWantClientAuth(false);

        // verify hostname verification flag
        Mockito.verify(socket).setHostnameVerification(true);

        // verify that an informational message about hostname verification was logged
        Mockito.verify(config).addInfo(Mockito.argThat(s -> s.contains("hostnameVerification=true")));
    }
}
