package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.net.ssl.SSLConfigurable;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLParametersConfiguration_configure_1_SDTest {

    @Test
    public void testConfigure() {
        // Arrange – create a configuration and populate it with known values
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        config.setEnabledProtocols("TLSv1.2,TLSv1.3");
        config.setEnabledCipherSuites(
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256,TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384");
        config.setNeedClientAuth("true");
        config.setWantClientAuth("false");
        config.setEndpointIdentificationAlgorithm("HTTPS");

        // Mock the SSLConfigurable that will receive the configuration
        SSLConfigurable socket = Mockito.mock(SSLConfigurable.class);

        // Act – apply the configuration
        config.configure(socket);

        // Assert – verify that the socket received the expected calls
        Mockito.verify(socket).setEnabledProtocols(new String[]{"TLSv1.2", "TLSv1.3"});
        Mockito.verify(socket).setEnabledCipherSuites(new String[]{
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"
        });
        Mockito.verify(socket).setNeedClientAuth(true);
        Mockito.verify(socket).setWantClientAuth(false);
        Mockito.verify(socket).setEndpointIdentificationAlgorithm("HTTPS");

        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(socket);
    }
}
