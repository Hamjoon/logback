package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.net.ssl.SSLConfigurable;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Unit test for {@link SSLParametersConfiguration#configure(SSLConfigurable)}.
 */
public class SSLParametersConfiguration_configure_1_SDTest {

    @Test
    public void testConfigure() {
        // Arrange – create a configuration with explicit values
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // The configuration API expects comma‑separated strings, not arrays.
        String protocols = "TLSv1.2";
        String cipherSuites = "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256";
        boolean needClientAuth = true;
        boolean wantClientAuth = false;

        config.setEnabledProtocols(protocols);
        config.setEnabledCipherSuites(cipherSuites);
        config.setNeedClientAuth(needClientAuth);
        config.setWantClientAuth(wantClientAuth);

        // Mock the SSLConfigurable that will receive the configuration
        SSLConfigurable socket = Mockito.mock(SSLConfigurable.class);

        // Act – apply the configuration
        config.configure(socket);

        // Assert – verify that the socket received the exact values
        Mockito.verify(socket).setEnabledProtocols(eq(new String[]{protocols}));
        Mockito.verify(socket).setEnabledCipherSuites(eq(new String[]{cipherSuites}));
        Mockito.verify(socket).setNeedClientAuth(eq(needClientAuth));
        Mockito.verify(socket).setWantClientAuth(eq(wantClientAuth));

        // No other interactions should have happened
        Mockito.verifyNoMoreInteractions(socket);
    }
}
