package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class SSLConfiguration_setParameters_2_SDTest {

    @Test
    public void testSetParameters() {
        // Arrange: create a real SSLConfiguration instance
        SSLConfiguration cfg = new SSLConfiguration();

        // Create a mock SSLParametersConfiguration and stub its getters
        SSLParametersConfiguration params = mock(SSLParametersConfiguration.class);
        when(params.getProtocol()).thenReturn("TLSv1.3");
        when(params.getCipherSuites()).thenReturn(new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" });
        when(params.getEnabledProtocols()).thenReturn(new String[] { "TLSv1.2", "TLSv1.3" });
        when(params.getNeedClientAuth()).thenReturn(Boolean.TRUE);
        when(params.getWantClientAuth()).thenReturn(Boolean.FALSE);
        when(params.getProvider()).thenReturn("SunJSSE");
        when(params.getSecureRandom()).thenReturn("NativePRNG");
        when(params.getKeyStore()).thenReturn("/path/to/keystore.jks");
        when(params.getKeyStorePassword()).thenReturn("keystorePass");
        when(params.getKeyStoreType()).thenReturn("JKS");
        when(params.getTrustStore()).thenReturn("/path/to/truststore.jks");
        when(params.getTrustStorePassword()).thenReturn("truststorePass");
        when(params.getTrustStoreType()).thenReturn("JKS");
        when(params.getHostnameVerifier()).thenReturn("DefaultHostnameVerifier");
        when(params.getTrustManagerFactoryAlgorithm()).thenReturn("PKIX");
        when(params.getKeyManagerFactoryAlgorithm()).thenReturn("SunX509");

        // Act: apply the parameters to the configuration
        cfg.setParameters(params);

        // Assert: all fields have been copied correctly
        assertThat(cfg.getProtocol(), is("TLSv1.3"));
        assertArrayEquals(new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" }, cfg.getCipherSuites());
        assertArrayEquals(new String[] { "TLSv1.2", "TLSv1.3" }, cfg.getEnabledProtocols());
        assertTrue(cfg.isNeedClientAuth());
        assertFalse(cfg.isWantClientAuth());
        assertThat(cfg.getProvider(), is("SunJSSE"));
        assertThat(cfg.getSecureRandom(), is("NativePRNG"));
        assertThat(cfg.getKeyStore(), is("/path/to/keystore.jks"));
        assertThat(cfg.getKeyStorePassword(), is("keystorePass"));
        assertThat(cfg.getKeyStoreType(), is("JKS"));
        assertThat(cfg.getTrustStore(), is("/path/to/truststore.jks"));
        assertThat(cfg.getTrustStorePassword(), is("truststorePass"));
        assertThat(cfg.getTrustStoreType(), is("JKS"));
        assertThat(cfg.getHostnameVerifier(), is("DefaultHostnameVerifier"));
        assertThat(cfg.getTrustManagerFactoryAlgorithm(), is("PKIX"));
        assertThat(cfg.getKeyManagerFactoryAlgorithm(), is("SunX509"));
    }
}
