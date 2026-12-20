package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLParametersConfiguration#configure(SSLConfigurable)}.
 */
public class SSLParametersConfiguration_configure_1_STest {

    @Test
    public void testConfigure() {
        // Arrange: create a configuration with all possible options set
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        String[] protocols = new String[] { "TLSv1.2", "TLSv1.3" };
        String[] cipherSuites = new String[] {
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"
        };

        config.setEnabledProtocols(protocols);
        config.setEnabledCipherSuites(cipherSuites);
        config.setNeedClientAuth(true);
        config.setWantClientAuth(true);

        // Mock the SSLConfigurable that will receive the configuration
        SSLConfigurable socket = Mockito.mock(SSLConfigurable.class);

        // Act: apply the configuration
        config.configure(socket);

        // Assert: verify that the socket received the expected calls
        Mockito.verify(socket, Mockito.times(1)).setEnabledProtocols(protocols);
        Mockito.verify(socket, Mockito.times(1)).setEnabledCipherSuites(cipherSuites);
        Mockito.verify(socket, Mockito.times(1)).setNeedClientAuth(true);
        Mockito.verify(socket, Mockito.times(1)).setWantClientAuth(true);
    }
}
