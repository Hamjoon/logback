package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link SSLConfiguration#setParameters(SSLParametersConfiguration)}.
 *
 * The original test used a Mockito mock of {@code SSLParametersConfiguration}
 * and called getter methods that do not exist in the version of Logback
 * bundled with the kata.  To make the test compile and verify the behaviour
 * we create a real {@code SSLConfiguration} instance (which is a concrete
 * implementation of {@code SSLParametersConfiguration}), populate it via the
 * available setter methods and then pass it to {@code setParameters(...)}.
 */
public class SSLConfiguration_setParameters_2_SDTest {

    @Test
    public void testSetParameters() {
        // Arrange – create a source SSLConfiguration and fill it with known values
        SSLConfiguration source = new SSLConfiguration();
        source.setKeyStore("myKeystore");
        source.setKeyStorePassword("myPass");
        source.setTrustStore("myTruststore");
        source.setTrustStorePassword("trustPass");
        source.setProtocol("TLSv1.2");
        source.setEnabledCipherSuites(new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" });
        source.setEnabledProtocols(new String[] { "TLSv1.2" });
        source.setNeedClientAuth(true);
        source.setWantClientAuth(false);
        source.setVerifyHostname(true);
        source.setSslProvider("JDK");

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
