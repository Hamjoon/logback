package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.hamcrest.Matchers.arrayContaining;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.*;

public class SSLParametersConfiguration_configure_1_SBTest {

    @Test
    public void testConfigure() {
        // ----- arrange -------------------------------------------------------
        // mock SSLConfigurable
        SSLConfigurable socket = mock(SSLConfigurable.class);

        // supported / default protocol lists
        String[] supportedProtocols = new String[]{"TLSv1", "TLSv1.2"};
        String[] defaultProtocols   = new String[]{"TLSv1.2"};
        when(socket.getSupportedProtocols()).thenReturn(supportedProtocols);
        when(socket.getDefaultProtocols()).thenReturn(defaultProtocols);

        // supported / default cipher suite lists
        String[] supportedCiphers = new String[]{
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };
        String[] defaultCiphers   = new String[]{
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };
        when(socket.getSupportedCipherSuites()).thenReturn(supportedCiphers);
        when(socket.getDefaultCipherSuites()).thenReturn(defaultCiphers);

        // ----- configure SSLParametersConfiguration ---------------------------
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // we want to enable a protocol that is *partially* supported
        cfg.setEnabledProtocols(new String[]{"TLSv1", "TLSv1.3"}); // TLSv1.3 is not supported -> should be filtered out
        // we want to enable a cipher suite that is partially supported
        cfg.setEnabledCipherSuites(new String[]{
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_128_GCM_SHA256" // not supported
        });

        // client‑auth and hostname verification
        cfg.setNeedClientAuth(Boolean.TRUE);
        cfg.setWantClientAuth(null); // leave unchanged
        cfg.setHostnameVerification(true); // strict verification

        // ----- act ------------------------------------------------------------
        cfg.configure(socket);

        // ----- assert ---------------------------------------------------------
        // verify that the enabled protocols are the intersection of the configured
        // list and the supported list (i.e. only TLSv1)
        ArgumentCaptor<String[]> protocolsCaptor = ArgumentCaptor.forClass(String[].class);
        verify(socket).setEnabledProtocols(protocolsCaptor.capture());
        String[] usedProtocols = protocolsCaptor.getValue();
        assertThat(usedProtocols, arrayContaining("TLSv1"));

        // verify that the enabled cipher suites are the intersection (i.e. only the first one)
        ArgumentCaptor<String[]> ciphersCaptor = ArgumentCaptor.forClass(String[].class);
        verify(socket).setEnabledCipherSuites(ciphersCaptor.capture());
        String[] usedCiphers = ciphersCaptor.getValue();
        assertThat(usedCiphers, arrayContaining("TLS_RSA_WITH_AES_128_CBC_SHA"));

        // verify client‑auth flags
        verify(socket).setNeedClientAuth(true);
        // wantClientAuth should not be called because the configuration value is null
        verify(socket, never()).setWantClientAuth(anyBoolean());

        // verify hostname verification
        verify(socket).setHostnameVerification(true);
    }
}
