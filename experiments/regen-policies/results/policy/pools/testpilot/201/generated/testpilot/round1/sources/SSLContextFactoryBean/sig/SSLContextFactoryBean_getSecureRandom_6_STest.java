package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_getSecureRandom_6_STest {

    @Test
    public void testGetSecureRandom() {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // 1. By default the secureRandom property should be non‑null and of the expected type
        SecureRandomFactoryBean defaultSecureRandom = bean.getSecureRandom();
        assertNotNull("Default SecureRandomFactoryBean should not be null", defaultSecureRandom);
        assertTrue("Default SecureRandomFactoryBean should be an instance of SecureRandomFactoryBean",
                defaultSecureRandom instanceof SecureRandomFactoryBean);

        // 2. When a custom SecureRandomFactoryBean is supplied, getSecureRandom should return that exact instance
        SecureRandomFactoryBean customSecureRandom = new SecureRandomFactoryBean();
        bean.setSecureRandom(customSecureRandom);
        SecureRandomFactoryBean retrieved = bean.getSecureRandom();
        assertSame("getSecureRandom should return the custom SecureRandomFactoryBean that was set",
                customSecureRandom, retrieved);
    }
}
