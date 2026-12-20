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
        // Arrange: create a fresh SSLConfiguration instance and a mocked SSLParametersConfiguration
        SSLConfiguration config = new SSLConfiguration();
        SSLParametersConfiguration params = Mockito.mock(SSLParametersConfiguration.class);

        // Stub all relevant getters on the mock
        Mockito.when(params.getKeyStore()).thenReturn("keystore.jks");
        Mockito.when(params.getKeyStorePassword()).thenReturn("secret");
        Mockito.when(params.getKeyStoreType()).thenReturn("JKS");
        Mockito.when(params.getTrustStore()).thenReturn("truststore.jks");
        Mockito.when(params.getTrustStorePassword()).thenReturn("trustsecret");
        Mockito.when(params.getTrustStoreType()).thenReturn("JKS");
        Mockito.when(params.isVerifyHostname()).thenReturn(false);
        Mockito.when(params.getSslProvider()).thenReturn("JDK");
        Mockito.when(params.getProtocol()).thenReturn("TLSv1.2");
        Mockito.when(params.getEnabledProtocols()).thenReturn(new String[] { "TLSv1.2" });
        Mockito.when(params.getEnabledCipherSuites()).thenReturn(
                new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" });
        Mockito.when(params.getKeyManagerAlgorithm()).thenReturn("SunX509");
        Mockito.when(params.getTrustManagerAlgorithm()).thenReturn("PKIX");
        Mockito.when(params.getSecureRandomAlgorithm()).thenReturn("SHA1PRNG");

        // Act: apply the parameters to the configuration
        config.setParameters(params);

        // Assert: every property should have been copied correctly
        assertEquals("keystore.jks", config.getKeyStore());
        assertEquals("secret", config.getKeyStorePassword());
        assertEquals("JKS", config.getKeyStoreType());

        assertEquals("truststore.jks", config.getTrustStore());
        assertEquals("trustsecret", config.getTrustStorePassword());
        assertEquals("JKS", config.getTrustStoreType());

        assertFalse(config.isVerifyHostname());

        assertEquals("JDK", config.getSslProvider());
        assertEquals("TLSv1.2", config.getProtocol());

        assertArrayEquals(new String[] { "TLSv1.2" }, config.getEnabledProtocols());
        assertArrayEquals(new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" },
                config.getEnabledCipherSuites());

        assertEquals("SunX509", config.getKeyManagerAlgorithm());
        assertEquals("PKIX", config.getTrustManagerAlgorithm());
        assertEquals("SHA1PRNG", config.getSecureRandomAlgorithm());
    }
}
