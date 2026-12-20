package ch.qos.logback.core.net.ssl;

import java.net.ssl.SSLParameters;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.assertArrayEquals;

/**
 * Fixed test for {@link SSLParametersConfiguration#configure(SSLConfigurable)}.
 *
 * The original test used setters that accept a single {@code String} and
 * verified a non‑existent {@code setSSLParameters(Object)} method.  The
 * Logback API provides array‑based setters and the {@code setSSLParameters}
 * method expects an {@link SSLParameters} instance.  This version uses the
 * correct signatures and type‑safe Mockito matchers.
 */
public class SSLParametersConfiguration_configure_1_SDTest {

    @Test
    public void testConfigure() {
        // Arrange – create a configuration with a mixture of values
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        config.setEnabledProtocols(new String[] { "TLSv1.2", "TLSv1.3" });
        config.setEnabledCipherSuites(new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" });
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
        assertArrayEquals(new String[] { "TLSv1.2", "TLSv1.3" }, protocolsCaptor.getValue());

        // enabled cipher suites
        ArgumentCaptor<String[]> suitesCaptor = ArgumentCaptor.forClass(String[].class);
        Mockito.verify(socket).setEnabledCipherSuites(suitesCaptor.capture());
        assertArrayEquals(new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" }, suitesCaptor.getValue());

        // client‑auth flags
        Mockito.verify(socket).setNeedClientAuth(true);
        Mockito.verify(socket).setWantClientAuth(false);

        // No SSLParameters should be set when none are configured
        Mockito.verify(socket, Mockito.never()).setSSLParameters(Mockito.any(SSLParameters.class));
    }
}
