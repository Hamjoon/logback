package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link SSLConfiguration#setParameters(SSLParametersConfiguration)}.
 */
public class SSLConfiguration_setParameters_2_SDTest {

    @Test
    public void testSetParameters() {
        // Arrange – create a real SSLParametersConfiguration with representative values
        String[] expectedCiphers = new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" };
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };

        SSLParametersConfiguration params = new SSLParametersConfiguration();
        params.setProtocol("TLSv1.2");
        params.setNeedClientAuth(Boolean.TRUE);
        params.setWantClientAuth(Boolean.FALSE);
        params.setEnabledCipherSuites(expectedCiphers);
        params.setEnabledProtocols(expectedProtocols);
        params.setProvider("SunJSSE");
        params.setSecureRandom("SHA1PRNG");
        params.setHostnameVerifier("ALLOW_ALL");
        params.setKeyStore("keystore.jks");
        params.setKeyStorePassword("changeit");
        params.setTrustStore("truststore.jks");
        params.setTrustStorePassword("changeit");
        params.setKeyManagerFactoryAlgorithm("SunX509");
        params.setTrustManagerFactoryAlgorithm("PKIX");

        // Act – apply the parameters to a fresh SSLConfiguration instance
        SSLConfiguration config = new SSLConfiguration();
        config.setParameters(params);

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
