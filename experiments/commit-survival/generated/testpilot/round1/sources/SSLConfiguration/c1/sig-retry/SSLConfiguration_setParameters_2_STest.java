package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link SSLConfiguration#setParameters(SSLParametersConfiguration)}.
 */
public class SSLConfiguration_setParameters_2_STest {

    @Test
    public void testSetParameters() {
        // Arrange – create a real SSLParametersConfiguration with known values
        SSLParametersConfiguration params = new SSLParametersConfiguration();
        params.setKeyStore("keystore.jks");
        params.setKeyStorePassword("secret");
        params.setKeyStoreType("JKS");
        params.setTrustStore("truststore.jks");
        params.setTrustStorePassword("trustsecret");
        params.setTrustStoreType("JKS");
        params.setProtocol("TLSv1.2");
        params.setProvider("SunJSSE");
        params.setCiphers(new String[]{"TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"});
        params.setProtocols(new String[]{"TLSv1.2"});
        params.setVerifyHostName(true);
        params.setTrustAll(false);
        params.setEnableOCSP(true);
        params.setEnableCRLDP(false);

        // Act – apply the parameters to a fresh SSLConfiguration instance
        SSLConfiguration config = new SSLConfiguration();
        config.setParameters(params);

        // Assert – each property should have been copied correctly
        assertEquals("keystore.jks", config.getKeyStore());
        assertEquals("secret", config.getKeyStorePassword());
        assertEquals("JKS", config.getKeyStoreType());

        assertEquals("truststore.jks", config.getTrustStore());
        assertEquals("trustsecret", config.getTrustStorePassword());
        assertEquals("JKS", config.getTrustStoreType());

        assertEquals("TLSv1.2", config.getProtocol());
        assertEquals("SunJSSE", config.getProvider());

        assertArrayEquals(new String[]{"TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"}, config.getCiphers());
        assertArrayEquals(new String[]{"TLSv1.2"}, config.getProtocols());

        assertTrue(config.isVerifyHostName());
        assertFalse(config.isTrustAll());
        assertTrue(config.isEnableOCSP());
        assertFalse(config.isEnableCRLDP());
    }
}
