package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_getProtocol_12_STest {

    @Test
    public void testGetProtocol() {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // 1. Verify the default protocol is null (or whatever the implementation defines)
        assertNull("Default protocol should be null", bean.getProtocol());

        // 2. Set a specific protocol and verify the getter returns the same value
        String expectedProtocol = "TLSv1.2";
        bean.setProtocol(expectedProtocol);
        assertEquals("Getter should return the protocol that was set", expectedProtocol, bean.getProtocol());
    }
}
