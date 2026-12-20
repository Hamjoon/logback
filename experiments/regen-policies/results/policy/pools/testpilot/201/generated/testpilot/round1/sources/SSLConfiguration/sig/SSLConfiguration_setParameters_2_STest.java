package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLConfiguration#setParameters(SSLParametersConfiguration)}.
 */
public class SSLConfiguration_setParameters_2_STest {

    @Test
    public void testSetParameters() {
        // Arrange: create a fresh SSLConfiguration and a mocked SSLParametersConfiguration
        SSLConfiguration config = new SSLConfiguration();

        SSLParametersConfiguration params = Mockito.mock(SSLParametersConfiguration.class);

        // Sample values to be returned by the mock
        String keyStore = "keystore.jks";
        String keyStorePassword = "secret";
        String trustStore = "truststore.jks";
        String trustStorePassword = "trustsecret";
        String protocol = "TLSv1.2";
        String provider = "SunJSSE";
        String[] ciphers = new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" };
        String[] protocols = new String[] { "TLSv1.2" };
        boolean verifyHostname = true;
        boolean trustAll = false;

        // Configure mock behaviour
        Mockito.when(params.getKeyStore()).thenReturn(keyStore);
        Mockito.when(params.getKeyStorePassword()).thenReturn(keyStorePassword);
        Mockito.when(params.getTrustStore()).thenReturn(trustStore);
        Mockito.when(params.getTrustStorePassword()).thenReturn(trustStorePassword);
        Mockito.when(params.getProtocol()).thenReturn(protocol);
        Mockito.when(params.getProvider()).thenReturn(provider);
        Mockito.when(params.getCiphers()).thenReturn(ciphers);
        Mockito.when(params.getProtocols()).thenReturn(protocols);
        Mockito.when(params.isVerifyHostname()).thenReturn(verifyHostname);
        Mockito.when(params.isTrustAll()).thenReturn(trustAll);

        // Act: apply the parameters to the configuration
        config.setParameters(params);

        // Assert: each property has been copied correctly
        assertEquals(keyStore, config.getKeyStore());
        assertEquals(keyStorePassword, config.getKeyStorePassword());
        assertEquals(trustStore, config.getTrustStore());
        assertEquals(trustStorePassword, config.getTrustStorePassword());
        assertEquals(protocol, config.getProtocol());
        assertEquals(provider, config.getProvider());
        assertArrayEquals(ciphers, config.getCiphers());
        assertArrayEquals(protocols, config.getProtocols());
        assertEquals(verifyHostname, config.isVerifyHostname());
        assertEquals(trustAll, config.isTrustAll());
    }
}
