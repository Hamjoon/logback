package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_getProtocol_12_SBDTest {

    @Test
    public void testGetProtocol() {
        // Create the bean with default configuration (no protocol set)
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // When no protocol is configured, the default protocol should be returned
        assertEquals("Expected default protocol when none is set",
                SSL.DEFAULT_PROTOCOL, bean.getProtocol());

        // Set a custom protocol and verify that the getter returns it
        String customProtocol = "TLSv1.2";
        bean.setProtocol(customProtocol);
        assertEquals("Expected the custom protocol to be returned after setting it",
                customProtocol, bean.getProtocol());
    }
}
