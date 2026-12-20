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
        // Arrange – create a mock SSLParametersConfiguration with known values
        SSLParametersConfiguration params = Mockito.mock(SSLParametersConfiguration.class);
        Mockito.when(params.getKeyStore()).thenReturn("keystore.jks");
        Mockito.when(params.getKeyStorePassword()).thenReturn("secret");
        Mockito.when(params.getKeyStoreType()).thenReturn("JKS");
        Mockito.when(params.getTrustStore()).thenReturn("truststore.jks");
        Mockito.when(params.getTrustStorePassword()).thenReturn("trustsecret");
        Mockito.when(params.getTrustStoreType()).thenReturn("JKS");
        Mockito.when(params.getProtocol()).thenReturn("TLSv1.2");
        Mockito.when(params.getProvider()).thenReturn("SunJSSE");
        Mockito.when(params.getCiphers()).thenReturn(new String[]{"TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"});
        Mockito.when(params.getProtocols()).thenReturn(new String[]{"TLSv1.2"});
        Mockito.when(params.isVerifyHostName()).thenReturn(true);
        Mockito.when(params.isTrustAll()).thenReturn(false);
        Mockito.when(params.isEnableOCSP()).thenReturn(true);
        Mockito.when(params.isEnableCRLDP()).thenReturn(false);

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
