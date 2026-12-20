package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link SSLContextFactoryBean#getProtocol()}.
 */
public class SSLContextFactoryBean_getProtocol_12_SDTest {

    @Test
    public void testGetProtocol() {
        // Create a bean without configuring a protocol.
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // When no protocol is set, the default protocol defined by the bean must be returned.
        // The default protocol for Logback's SSLContextFactoryBean is "TLS".
        assertEquals("Default protocol should be TLS",
                     "TLS", bean.getProtocol());

        // Configure a custom protocol and verify that the getter returns the configured value.
        String customProtocol = "TLSv1.2";
        bean.setProtocol(customProtocol);
        assertEquals("Custom protocol should be returned after being set",
                     customProtocol, bean.getProtocol());
    }
}
