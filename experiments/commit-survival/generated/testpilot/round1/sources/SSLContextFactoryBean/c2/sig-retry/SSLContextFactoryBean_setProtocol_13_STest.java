package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_setProtocol_13_STest {

    @Test
    public void testSetProtocol() {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // The default protocol should be "SSL" as defined by SSLContextFactoryBean.
        assertEquals("Default protocol should be SSL", "SSL", bean.getProtocol());

        // Set a concrete protocol value.
        String expected = "TLSv1.2";
        bean.setProtocol(expected);

        // Verify that the bean now returns the protocol that was set.
        assertEquals("Protocol should be set to the provided value", expected, bean.getProtocol());
    }
}
