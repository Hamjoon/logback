package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_getSecureRandom_6_SBTest {

    @Test
    public void testGetSecureRandom() {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // 1. When no SecureRandomFactoryBean has been set, the getter should create a new instance
        SecureRandomFactoryBean generated = bean.getSecureRandom();
        assertNotNull("Generated SecureRandomFactoryBean should not be null", generated);
        assertTrue("Generated object should be an instance of SecureRandomFactoryBean",
                generated instanceof SecureRandomFactoryBean);

        // 2. Set a custom SecureRandomFactoryBean and verify the getter returns the same instance
        SecureRandomFactoryBean custom = new SecureRandomFactoryBean();
        bean.setSecureRandom(custom);
        SecureRandomFactoryBean returned = bean.getSecureRandom();
        assertSame("Getter should return the custom SecureRandomFactoryBean that was set", custom, returned);

        // 3. Ensure the previously generated instance is not the same as the custom one
        assertNotSame("Generated instance and custom instance must be different objects", generated, custom);
    }
}
