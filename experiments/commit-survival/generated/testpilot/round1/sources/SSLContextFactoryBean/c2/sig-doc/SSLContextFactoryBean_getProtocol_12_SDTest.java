package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.SSL;

/**
 * Tests for {@link SSLContextFactoryBean#getProtocol()}.
 */
public class SSLContextFactoryBean_getProtocol_12_SDTest {

    @Test
    public void testGetProtocol() {
        // Create a bean without configuring a protocol.
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // When no protocol is set, the default protocol defined by SSL#DEFAULT_PROTOCOL must be returned.
        assertEquals("Default protocol should be SSL.DEFAULT_PROTOCOL",
                     SSL.DEFAULT_PROTOCOL, bean.getProtocol());

        // Configure a custom protocol and verify that the getter returns the configured value.
        String customProtocol = "TLSv1.2";
        bean.setProtocol(customProtocol);
        assertEquals("Custom protocol should be returned after being set",
                     customProtocol, bean.getProtocol());
    }
}
