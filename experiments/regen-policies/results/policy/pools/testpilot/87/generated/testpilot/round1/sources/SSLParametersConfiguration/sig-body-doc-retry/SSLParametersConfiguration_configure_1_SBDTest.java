package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class SSLParametersConfiguration_configure_1_SBDTest {

    @Test
    public void testConfigure() {
        // ----- arrange -------------------------------------------------------
        // mock the SSLConfigurable that will receive the configuration
        SSLConfigurable socket = mock(SSLConfigurable.class);
        when(socket.getSupportedProtocols()).thenReturn(new String[]{"TLSv1.2", "TLSv1.3"});
        when(socket.getDefaultProtocols()).thenReturn(new String[]{"TLSv1.2"});
        when(socket.getSupportedCipherSuites()).thenReturn(new String[]{
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                "TLS_RSA_WITH_AES_128_GCM_SHA256"
        });
        when(socket.getDefaultCipherSuites()).thenReturn(new String[]{
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"
        });

        // spy on the configuration object so we can verify addInfo()
        SSLParametersConfiguration config = spy(new SSLParametersConfiguration());

        // set the configuration values that we want to be applied
        // the current Logback API expects arrays for protocols / cipher suites
        config.setEnabledProtocols(new String[]{"TLSv1.2"});
        config.setEnabledCipherSuites(new String[]{"TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"});
        config.setNeedClientAuth(Boolean.TRUE);          // non‑null → should be applied
        config.setWantClientAuth(null);                  // null → should be ignored
        // hostname verification is a boolean flag in this version of the API
        config.setHostnameVerification(true);            // enable verification

        // ----- act -----------------------------------------------------------
        config.configure(socket);

        // ----- assert ---------------------------------------------------------
        // verify that the socket received the expected enabled protocols
        ArgumentCaptor<String[]> protocolsCaptor = ArgumentCaptor.forClass(String[].class);
        verify(socket).setEnabledProtocols(protocolsCaptor.capture());
        assertThat(protocolsCaptor.getValue(), arrayContaining("TLSv1.2"));

        // verify that the socket received the expected enabled cipher suites
        ArgumentCaptor<String[]> cipherCaptor = ArgumentCaptor.forClass(String[].class);
        verify(socket).setEnabledCipherSuites(cipherCaptor.capture());
        assertThat(cipherCaptor.getValue(),
                arrayContaining("TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"));

        // verify client‑auth flags
        verify(socket).setNeedClientAuth(true);
        verify(socket, never()).setWantClientAuth(anyBoolean());

        // verify hostname verification handling
        verify(socket).setHostnameVerification(true);
        verify(config).addInfo(contains("hostnameVerification=true"));
    }
}
