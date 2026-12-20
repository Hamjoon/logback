package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLConfiguration_setParameters_2_STest {

    @Test
    public void testSetParameters() {
        // Prepare a fully‑populated SSLParametersConfiguration instance
        SSLParametersConfiguration params = new SSLParametersConfiguration();
        params.setKeyStore("myKeystore");
        params.setKeyStorePassword("keystorePass");
        params.setTrustStore("myTruststore");
        params.setTrustStorePassword("truststorePass");
        params.setProtocol("TLSv1.2");
        params.setProvider("SunJSSE");
        params.setCiphers(new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" });
        params.setProtocols(new String[] { "TLSv1.2", "TLSv1.3" });
        params.setVerifyHostName(true);
        params.setTrustAll(false);

        // Apply the parameters to a fresh SSLConfiguration instance
        SSLConfiguration cfg = new SSLConfiguration();
        cfg.setParameters(params);

        // Verify that every property has been copied correctly
        assertEquals("myKeystore", cfg.getKeyStore());
        assertEquals("keystorePass", cfg.getKeyStorePassword());
        assertEquals("myTruststore", cfg.getTrustStore());
        assertEquals("truststorePass", cfg.getTrustStorePassword());
        assertEquals("TLSv1.2", cfg.getProtocol());
        assertEquals("SunJSSE", cfg.getProvider());
        assertArrayEquals(new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" }, cfg.getCiphers());
        assertArrayEquals(new String[] { "TLSv1.2", "TLSv1.3" }, cfg.getProtocols());
        assertTrue(cfg.isVerifyHostName());
        assertFalse(cfg.isTrustAll());
    }
}
