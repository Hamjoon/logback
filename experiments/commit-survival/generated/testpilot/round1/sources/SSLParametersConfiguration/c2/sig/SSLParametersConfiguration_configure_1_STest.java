package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.net.ssl.SSLConfigurable;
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
        config.setEnabledProtocols("TLSv1.2,TLSv1.3");
        config.setEnabledCipherSuites("TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256,TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384");
        config.setNeedClientAuth(true);
        config.setWantClientAuth(true);

        // Mock the SSLConfigurable that will receive the configuration
        SSLConfigurable socket = Mockito.mock(SSLConfigurable.class);

        // Act: apply the configuration
        config.configure(socket);

        // Assert: verify that the socket received the expected calls
        Mockito.verify(socket, Mockito.times(1))
                .setEnabledProtocols(new String[] { "TLSv1.2", "TLSv1.3" });

        Mockito.verify(socket, Mockito.times(1))
                .setEnabledCipherSuites(new String[] {
                        "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                        "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"
                });

        Mockito.verify(socket, Mockito.times(1)).setNeedClientAuth(true);
        Mockito.verify(socket, Mockito.times(1)).setWantClientAuth(true);
    }
}
