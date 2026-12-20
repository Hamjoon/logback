package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.net.ssl.SSLConfigurable;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class SSLParametersConfiguration_configure_1_STest {

    @Test
    public void testConfigure() {
        // Arrange: create a configuration with explicit values
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        config.setEnabledProtocols("TLSv1.2,TLSv1.3");
        config.setEnabledCipherSuites("TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256");
        config.setNeedClientAuth(true);
        config.setWantClientAuth(false);

        // Mock the SSLConfigurable that will receive the configuration
        SSLConfigurable socket = mock(SSLConfigurable.class);

        // Act: apply the configuration
        config.configure(socket);

        // Assert: verify that the socket received the expected settings
        verify(socket).setEnabledProtocols(new String[] { "TLSv1.2", "TLSv1.3" });
        verify(socket).setEnabledCipherSuites(new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" });
        verify(socket).setNeedClientAuth(true);
        verify(socket).setWantClientAuth(false);
        verifyNoMoreInteractions(socket);
    }
}
