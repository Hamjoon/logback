package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLConfiguration#setParameters(SSLParametersConfiguration)}.
 */
public class SSLConfiguration_setParameters_2_SDTest {

    @Test
    public void testSetParameters() {
        // Arrange – create a mock SSLParametersConfiguration with a few representative values
        SSLParametersConfiguration mockParams = Mockito.mock(SSLParametersConfiguration.class);
        Mockito.when(mockParams.getProtocol()).thenReturn("TLSv1.2");
        Mockito.when(mockParams.getNeedClientAuth()).thenReturn(Boolean.TRUE);
        Mockito.when(mockParams.getWantClientAuth()).thenReturn(Boolean.FALSE);
        String[] expectedCiphers = new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" };
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        Mockito.when(mockParams.getEnabledCipherSuites()).thenReturn(expectedCiphers);
        Mockito.when(mockParams.getEnabledProtocols()).thenReturn(expectedProtocols);
        Mockito.when(mockParams.getProvider()).thenReturn("SunJSSE");
        Mockito.when(mockParams.getSecureRandom()).thenReturn("SHA1PRNG");
        Mockito.when(mockParams.getHostnameVerifier()).thenReturn("ALLOW_ALL");
        Mockito.when(mockParams.getKeyStore()).thenReturn("keystore.jks");
        Mockito.when(mockParams.getKeyStorePassword()).thenReturn("changeit");
        Mockito.when(mockParams.getTrustStore()).thenReturn("truststore.jks");
        Mockito.when(mockParams.getTrustStorePassword()).thenReturn("changeit");
        Mockito.when(mockParams.getKeyManagerFactoryAlgorithm()).thenReturn("SunX509");
        Mockito.when(mockParams.getTrustManagerFactoryAlgorithm()).thenReturn("PKIX");

        // Act – apply the parameters to a fresh SSLConfiguration instance
        SSLConfiguration config = new SSLConfiguration();
        config.setParameters(mockParams);

        // Assert – verify that the configuration now reflects the supplied parameters
        assertEquals("TLSv1.2", config.getProtocol());
        assertTrue(config.isNeedClientAuth());
        assertFalse(config.isWantClientAuth());
        assertArrayEquals(expectedCiphers, config.getEnabledCipherSuites());
        assertArrayEquals(expectedProtocols, config.getEnabledProtocols());
        assertEquals("SunJSSE", config.getProvider());
        assertEquals("SHA1PRNG", config.getSecureRandom());
        assertEquals("ALLOW_ALL", config.getHostnameVerifier());
        assertEquals("keystore.jks", config.getKeyStore());
        assertEquals("changeit", config.getKeyStorePassword());
        assertEquals("truststore.jks", config.getTrustStore());
        assertEquals("changeit", config.getTrustStorePassword());
        assertEquals("SunX509", config.getKeyManagerFactoryAlgorithm());
        assertEquals("PKIX", config.getTrustManagerFactoryAlgorithm());
    }
}
