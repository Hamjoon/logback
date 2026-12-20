package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_getProtocol_12_SBTest {

    @Test
    public void testGetProtocol() {
        // Create the bean with default state (protocol == null)
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // When protocol is not set, it should return the default protocol defined in SSL
        assertEquals("Expected default protocol when none is set",
                SSL.DEFAULT_PROTOCOL, bean.getProtocol());

        // Set a custom protocol and verify that getProtocol returns the value we set
        String customProtocol = "TLSv1.2";
        bean.setProtocol(customProtocol);
        assertEquals("Expected the custom protocol after it is set",
                customProtocol, bean.getProtocol());
    }
}
