package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.net.ssl.SSLConfigurable;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class SSLParametersConfiguration_configure_1_SDTest {

    @Test
    public void testConfigure() {
        // Arrange – create a configuration with a mixture of values
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        config.setEnabledProtocols("TLSv1.2,TLSv1.3");
        config.setEnabledCipherSuites("TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256");
        config.setNeedClientAuth(true);
        config.setWantClientAuth(false);

        // Mock the SSLConfigurable that will receive the configuration
        SSLConfigurable socket = Mockito.mock(SSLConfigurable.class);

        // Act – apply the configuration
        config.configure(socket);

        // Assert – verify that the socket received the expected calls

        // enabled protocols
        ArgumentCaptor<String[]> protocolsCaptor = ArgumentCaptor.forClass(String[].class);
        Mockito.verify(socket).setEnabledProtocols(protocolsCaptor.capture());
        assertArrayEquals(new String[]{"TLSv1.2", "TLSv1.3"}, protocolsCaptor.getValue());

        // enabled cipher suites
        ArgumentCaptor<String[]> suitesCaptor = ArgumentCaptor.forClass(String[].class);
        Mockito.verify(socket).setEnabledCipherSuites(suitesCaptor.capture());
        assertArrayEquals(new String[]{"TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"}, suitesCaptor.getValue());

        // client‑auth flags
        Mockito.verify(socket).setNeedClientAuth(true);
        Mockito.verify(socket).setWantClientAuth(false);

        // No SSLParameters should be set when none are configured
        Mockito.verify(socket, Mockito.never()).setSSLParameters(Mockito.any());
    }
}
