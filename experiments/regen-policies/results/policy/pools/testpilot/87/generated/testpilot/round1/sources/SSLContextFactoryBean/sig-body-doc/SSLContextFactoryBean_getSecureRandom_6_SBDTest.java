package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_getSecureRandom_6_SBDTest {

    @Test
    public void testGetSecureRandom() {
        // Create a fresh factory bean – no SecureRandomFactoryBean has been set yet.
        SSLContextFactoryBean factory = new SSLContextFactoryBean();

        // The default behaviour should return a newly created SecureRandomFactoryBean.
        SecureRandomFactoryBean defaultSecureRandom = factory.getSecureRandom();
        assertNotNull("Default SecureRandomFactoryBean should not be null", defaultSecureRandom);
        assertTrue("Default instance should be of type SecureRandomFactoryBean",
                defaultSecureRandom instanceof SecureRandomFactoryBean);

        // Now inject a custom SecureRandomFactoryBean and verify that the same instance is returned.
        SecureRandomFactoryBean customSecureRandom = new SecureRandomFactoryBean();
        factory.setSecureRandom(customSecureRandom);

        SecureRandomFactoryBean retrievedSecureRandom = factory.getSecureRandom();
        assertSame("When a SecureRandomFactoryBean is set, getSecureRandom should return the same instance",
                customSecureRandom, retrievedSecureRandom);
    }
}
