package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_getProtocol_12_SDTest {

    @Test
    public void testGetProtocol() {
        // Create the bean with no protocol configured.
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // The default protocol should be SSL.DEFAULT_PROTOCOL (normally "TLS").
        assertEquals("Default protocol should be SSL.DEFAULT_PROTOCOL",
                SSL.DEFAULT_PROTOCOL, bean.getProtocol());

        // Configure a custom protocol and verify that the getter returns it.
        String customProtocol = "SSLv3";
        bean.setProtocol(customProtocol);
        assertEquals("Custom protocol should be returned after being set",
                customProtocol, bean.getProtocol());
    }
}
