package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SSLParametersConfiguration_configure_1_SDTest {

    @Test
    public void testConfigure() {
        // ------------------------------------------------------------
        // Arrange – create a fully‑populated SSLParametersConfiguration
        // ------------------------------------------------------------
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // The setters expect the concrete types (arrays / Boolean), not
        // comma‑separated strings.
        config.setEnabledProtocols(new String[] { "TLSv1.2", "TLSv1.3" });
        config.setEnabledCipherSuites(new String[] {
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"
        });
        config.setNeedClientAuth(Boolean.TRUE);
        config.setWantClientAuth(Boolean.FALSE);
        // The current version of SSLConfigurable does not expose an
        // endpoint‑identification‑algorithm setter, so we omit it.

        // ------------------------------------------------------------
        // Mock the target that will receive the configuration
        // ------------------------------------------------------------
        SSLConfigurable socket = Mockito.mock(SSLConfigurable.class);

        // ------------------------------------------------------------
        // Act – apply the configuration
        // ------------------------------------------------------------
        config.configure(socket);

        // ------------------------------------------------------------
        // Assert – verify that each setter on the mock was called with
        // the expected values and that no extra interactions occurred.
        // ------------------------------------------------------------
        // enabledProtocols
        ArgumentCaptor<String[]> protocolsCaptor = ArgumentCaptor.forClass(String[].class);
        Mockito.verify(socket).setEnabledProtocols(protocolsCaptor.capture());
        assertArrayEquals(new String[] { "TLSv1.2", "TLSv1.3" }, protocolsCaptor.getValue());

        // enabledCipherSuites
        ArgumentCaptor<String[]> suitesCaptor = ArgumentCaptor.forClass(String[].class);
        Mockito.verify(socket).setEnabledCipherSuites(suitesCaptor.capture());
        assertArrayEquals(
                new String[] {
                        "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                        "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"
                },
                suitesCaptor.getValue());

        // needClientAuth
        Mockito.verify(socket).setNeedClientAuth(true);

        // wantClientAuth
        Mockito.verify(socket).setWantClientAuth(false);

        // ensure no other methods were invoked
        Mockito.verifyNoMoreInteractions(socket);
    }
}
