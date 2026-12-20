package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_getSecureRandom_6_SDTest {

    @Test
    public void testGetSecureRandom() {
        // Create the bean under test
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();

        // 1. Verify the default behaviour – a non‑null SecureRandomFactoryBean is returned
        SecureRandomFactoryBean defaultSecureRandom = sslContextFactoryBean.getSecureRandom();
        assertNotNull("Default SecureRandomFactoryBean should not be null", defaultSecureRandom);
        assertTrue("Default SecureRandomFactoryBean should be an instance of SecureRandomFactoryBean",
                defaultSecureRandom instanceof SecureRandomFactoryBean);

        // 2. Set a custom SecureRandomFactoryBean and verify that the same instance is returned
        SecureRandomFactoryBean customSecureRandom = new SecureRandomFactoryBean();
        sslContextFactoryBean.setSecureRandom(customSecureRandom);
        SecureRandomFactoryBean retrievedSecureRandom = sslContextFactoryBean.getSecureRandom();
        assertSame("The SecureRandomFactoryBean returned should be the one that was set",
                customSecureRandom, retrievedSecureRandom);
    }
}
