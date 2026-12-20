package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLConfiguration#setParameters(SSLParametersConfiguration)}.
 */
public class SSLConfiguration_setParameters_2_SDTest {

    @Test
    public void testSetParameters() {
        // Arrange – create a mock SSLParametersConfiguration with known values
        SSLParametersConfiguration source = Mockito.mock(SSLParametersConfiguration.class);
        Mockito.when(source.getKeyStore()).thenReturn("myKeystore");
        Mockito.when(source.getKeyStorePassword()).thenReturn("myPass");
        Mockito.when(source.getTrustStore()).thenReturn("myTruststore");
        Mockito.when(source.getTrustStorePassword()).thenReturn("trustPass");
        Mockito.when(source.getProtocol()).thenReturn("TLSv1.2");
        Mockito.when(source.getEnabledCipherSuites())
               .thenReturn(new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" });
        Mockito.when(source.getEnabledProtocols())
               .thenReturn(new String[] { "TLSv1.2" });
        Mockito.when(source.isNeedClientAuth()).thenReturn(true);
        Mockito.when(source.isWantClientAuth()).thenReturn(false);
        Mockito.when(source.isVerifyHostname()).thenReturn(true);
        Mockito.when(source.getSslProvider()).thenReturn("JDK");

        // Act – apply the parameters to a fresh SSLConfiguration instance
        SSLConfiguration config = new SSLConfiguration();
        config.setParameters(source);

        // Assert – the configuration should now reflect the source values
        assertEquals("myKeystore", config.getKeyStore());
        assertEquals("myPass", config.getKeyStorePassword());
        assertEquals("myTruststore", config.getTrustStore());
        assertEquals("trustPass", config.getTrustStorePassword());
        assertEquals("TLSv1.2", config.getProtocol());
        assertArrayEquals(
                new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" },
                config.getEnabledCipherSuites());
        assertArrayEquals(
                new String[] { "TLSv1.2" },
                config.getEnabledProtocols());
        assertTrue(config.isNeedClientAuth());
        assertFalse(config.isWantClientAuth());
        assertTrue(config.isVerifyHostname());
        assertEquals("JDK", config.getSslProvider());
    }
}
