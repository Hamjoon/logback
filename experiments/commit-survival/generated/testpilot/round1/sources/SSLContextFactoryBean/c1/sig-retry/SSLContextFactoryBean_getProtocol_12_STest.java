package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_getProtocol_12_STest {

    @Test
    public void testGetProtocol() {
        // Create the bean with default settings
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // By default the protocol should be the standard SSL value (as defined by the bean)
        assertEquals("SSL", bean.getProtocol());

        // Set a custom protocol and verify that the getter returns it
        bean.setProtocol("SSLv3");
        assertEquals("SSLv3", bean.getProtocol());
    }
}
