package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLConfiguration_setParameters_2_SDTest {

    @Test
    public void testSetParameters() {
        // -----------------------------------------------------------------
        // 1. Prepare a configuration with known initial values
        // -----------------------------------------------------------------
        SSLConfiguration config = new SSLConfiguration();
        config.setProtocol("TLSv1");
        config.setCiphers(new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" });
        config.setEnabledCipherSuites(new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" });
        config.setEnabledProtocols(new String[] { "TLSv1" });
        config.setNeedClientAuth(false);
        config.setWantClientAuth(false);

        // -----------------------------------------------------------------
        // 2. Call setParameters with null – the configuration must stay unchanged
        // -----------------------------------------------------------------
        config.setParameters(null);

        assertEquals("TLSv1", config.getProtocol());
        assertArrayEquals(new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" }, config.getCiphers());
        assertArrayEquals(new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" }, config.getEnabledCipherSuites());
        assertArrayEquals(new String[] { "TLSv1" }, config.getEnabledProtocols());
        assertFalse(config.isNeedClientAuth());
        assertFalse(config.isWantClientAuth());

        // -----------------------------------------------------------------
        // 3. Prepare a full SSLParametersConfiguration with different values
        // -----------------------------------------------------------------
        SSLParametersConfiguration params = new SSLParametersConfiguration();
        params.setProtocol("TLSv1.2");
        params.setCiphers(new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" });
        params.setEnabledCipherSuites(new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" });
        params.setEnabledProtocols(new String[] { "TLSv1.2", "TLSv1.3" });
        params.setNeedClientAuth(true);
        params.setWantClientAuth(true);

        // -----------------------------------------------------------------
        // 4. Apply the parameters to the configuration
        // -----------------------------------------------------------------
        config.setParameters(params);

        // -----------------------------------------------------------------
        // 5. Verify that every property has been copied correctly
        // -----------------------------------------------------------------
        assertEquals("TLSv1.2", config.getProtocol());
        assertArrayEquals(new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" }, config.getCiphers());
        assertArrayEquals(new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" }, config.getEnabledCipherSuites());
        assertArrayEquals(new String[] { "TLSv1.2", "TLSv1.3" }, config.getEnabledProtocols());
        assertTrue(config.isNeedClientAuth());
        assertTrue(config.isWantClientAuth());

        // -----------------------------------------------------------------
        // 6. Additional sanity check using Hamcrest matchers
        // -----------------------------------------------------------------
        assertThat(config.getProtocol(), is("TLSv1.2"));
        assertThat(config.getCiphers(), arrayContaining("TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"));
        assertThat(config.getEnabledProtocols(), hasItems("TLSv1.2", "TLSv1.3"));
    }
}
