package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link SSLConfiguration#setParameters(SSLParametersConfiguration)}.
 */
public class SSLConfiguration_setParameters_2_STest {

    @Test
    public void testSetParameters() {
        // Arrange: create a fresh SSLConfiguration instance and a real SSLParametersConfiguration
        SSLConfiguration config = new SSLConfiguration();
        SSLParametersConfiguration params = new SSLParametersConfiguration();

        // Populate the parameters configuration using its public setters
        params.setKeyStore("keystore.jks");
        params.setKeyStorePassword("secret");
        params.setKeyStoreType("JKS");

        params.setTrustStore("truststore.jks");
        params.setTrustStorePassword("trustsecret");
        params.setTrustStoreType("JKS");

        params.setVerifyHostname(false);

        params.setSslProvider("JDK");
        params.setProtocol("TLSv1.2");
        params.setEnabledProtocols(new String[] { "TLSv1.2" });
        params.setEnabledCipherSuites(new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" });

        params.setKeyManagerAlgorithm("SunX509");
        params.setTrustManagerAlgorithm("PKIX");
        params.setSecureRandomAlgorithm("SHA1PRNG");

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
