package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class SSLParametersConfiguration_configure_1_SBTest {

    @Test
    public void testConfigure() {
        // ----- arrange -------------------------------------------------------
        // mock the SSLConfigurable socket
        SSLConfigurable socket = mock(SSLConfigurable.class);

        // stub the socket capability queries
        when(socket.getSupportedProtocols()).thenReturn(new String[]{
                "TLSv1.1", "TLSv1.2", "TLSv1.3"
        });
        when(socket.getDefaultProtocols()).thenReturn(new String[]{
                "TLSv1.2"
        });
        when(socket.getSupportedCipherSuites()).thenReturn(new String[]{
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        });
        when(socket.getDefaultCipherSuites()).thenReturn(new String[]{
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"
        });

        // configure the SSLParametersConfiguration instance
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setEnabledProtocols("TLSv1.2,TLSv1.3"); // request two protocols
        cfg.setEnabledCipherSuites(
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256,TLS_RSA_WITH_AES_256_CBC_SHA"); // request two suites
        cfg.setNeedClientAuth(Boolean.TRUE);
        cfg.setWantClientAuth(Boolean.FALSE);
        cfg.setHostnameVerification("HTTPS");

        // ----- act -----------------------------------------------------------
        cfg.configure(socket);

        // ----- assert --------------------------------------------------------
        // verify enabled protocols
        ArgumentCaptor<String[]> protocolsCaptor = ArgumentCaptor.forClass(String[].class);
        verify(socket).setEnabledProtocols(protocolsCaptor.capture());
        String[] appliedProtocols = protocolsCaptor.getValue();
        assertThat(appliedProtocols, arrayContaining("TLSv1.2", "TLSv1.3"));

        // verify enabled cipher suites
        ArgumentCaptor<String[]> suitesCaptor = ArgumentCaptor.forClass(String[].class);
        verify(socket).setEnabledCipherSuites(suitesCaptor.capture());
        String[] appliedSuites = suitesCaptor.getValue();
        assertThat(appliedSuites, arrayContaining(
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                "TLS_RSA_WITH_AES_256_CBC_SHA"));

        // verify client‑auth flags
        verify(socket).setNeedClientAuth(true);
        verify(socket).setWantClientAuth(false);

        // verify hostname verification
        verify(socket).setHostnameVerification("HTTPS");
    }
}
