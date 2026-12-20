package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link SSLConfiguration#setParameters(SSLParametersConfiguration)}.
 */
public class SSLConfiguration_setParameters_2_STest {

    @Test
    public void testSetParameters() {
        // Arrange: create a fresh SSLConfiguration and a real SSLParametersConfiguration
        SSLConfiguration config = new SSLConfiguration();

        SSLParametersConfiguration params = new SSLParametersConfiguration();

        // Sample values to be set on the parameters object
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

        // Populate the SSLParametersConfiguration instance
        params.setKeyStore(keyStore);
        params.setKeyStorePassword(keyStorePassword);
        params.setTrustStore(trustStore);
        params.setTrustStorePassword(trustStorePassword);
        params.setProtocol(protocol);
        params.setProvider(provider);
        params.setCiphers(ciphers);
        params.setProtocols(protocols);
        params.setVerifyHostname(verifyHostname);
        params.setTrustAll(trustAll);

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
