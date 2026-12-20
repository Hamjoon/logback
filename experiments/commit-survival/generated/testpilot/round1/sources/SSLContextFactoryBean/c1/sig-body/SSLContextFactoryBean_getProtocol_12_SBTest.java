package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_getProtocol_12_SBTest {

    @Test
    public void testGetProtocol() {
        // Create the bean without setting a protocol – should return the default.
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        assertEquals("When protocol is not set, the default should be returned",
                SSL.DEFAULT_PROTOCOL, bean.getProtocol());

        // Set a custom protocol and verify that the getter returns it.
        String customProtocol = "TLSv1.3";
        bean.setProtocol(customProtocol);
        assertEquals("When protocol is set, the same value should be returned",
                customProtocol, bean.getProtocol());
    }
}
