package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.OptionHelper;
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

        // the setters accept comma‑separated strings (or boolean strings)
        config.setEnabledProtocols("TLSv1.2,TLSv1.3");
        config.setEnabledCipherSuites(
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256,TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384");
        config.setNeedClientAuth("true");
        config.setWantClientAuth("false");
        config.setEndpointIdentificationAlgorithm("HTTPS");

        // mock the target that will receive the configuration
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
        assertArrayEquals(new String[]{"TLSv1.2", "TLSv1.3"}, protocolsCaptor.getValue());

        // enabledCipherSuites
        ArgumentCaptor<String[]> suitesCaptor = ArgumentCaptor.forClass(String[].class);
        Mockito.verify(socket).setEnabledCipherSuites(suitesCaptor.capture());
        assertArrayEquals(
                new String[]{
                        "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                        "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"
                },
                suitesCaptor.getValue());

        // needClientAuth
        Mockito.verify(socket).setNeedClientAuth(true);

        // wantClientAuth
        Mockito.verify(socket).setWantClientAuth(false);

        // endpointIdentificationAlgorithm
        Mockito.verify(socket).setEndpointIdentificationAlgorithm("HTTPS");

        // ensure no other methods were invoked
        Mockito.verifyNoMoreInteractions(socket);
    }
}
