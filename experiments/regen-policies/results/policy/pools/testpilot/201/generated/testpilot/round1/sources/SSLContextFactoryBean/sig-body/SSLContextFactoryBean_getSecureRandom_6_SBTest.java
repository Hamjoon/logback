package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SSLContextFactoryBean_getSecureRandom_6_SBTest {

    @Test
    public void testGetSecureRandom() throws Exception {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // 1. When no SecureRandomFactoryBean has been set, a new instance should be created
        SecureRandomFactoryBean generated = bean.getSecureRandom();
        assertNotNull("Generated SecureRandomFactoryBean should not be null", generated);
        assertTrue("Generated object should be an instance of SecureRandomFactoryBean",
                generated instanceof SecureRandomFactoryBean);

        // 2. Inject a custom SecureRandomFactoryBean via reflection
        SecureRandomFactoryBean custom = new SecureRandomFactoryBean();
        Field secureRandomField = SSLContextFactoryBean.class.getDeclaredField("secureRandom");
        secureRandomField.setAccessible(true);
        secureRandomField.set(bean, custom);

        // 3. The getter should now return the injected instance
        SecureRandomFactoryBean returned = bean.getSecureRandom();
        assertSame("Getter should return the custom SecureRandomFactoryBean that was set",
                custom, returned);
    }
}
