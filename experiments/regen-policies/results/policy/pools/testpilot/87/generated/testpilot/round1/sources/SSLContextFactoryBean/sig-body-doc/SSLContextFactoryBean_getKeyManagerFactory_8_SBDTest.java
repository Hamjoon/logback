package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_getKeyManagerFactory_8_SBDTest {

    @Test
    public void testGetKeyManagerFactory() {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // 1. When no KeyManagerFactoryFactoryBean has been set, a new default instance
        //    should be returned each time.
        KeyManagerFactoryFactoryBean defaultFirst = bean.getKeyManagerFactory();
        assertNotNull("Default KeyManagerFactoryFactoryBean should not be null", defaultFirst);
        KeyManagerFactoryFactoryBean defaultSecond = bean.getKeyManagerFactory();
        assertNotNull("Second default KeyManagerFactoryFactoryBean should not be null", defaultSecond);
        assertNotSame("Two successive defaults should be distinct instances", defaultFirst, defaultSecond);

        // 2. When a custom KeyManagerFactoryFactoryBean is supplied, the same instance
        //    should be returned.
        KeyManagerFactoryFactoryBean custom = new KeyManagerFactoryFactoryBean();
        bean.setKeyManagerFactory(custom);
        KeyManagerFactoryFactoryBean retrieved = bean.getKeyManagerFactory();
        assertSame("Retrieved KeyManagerFactoryFactoryBean should be the custom instance set earlier", custom, retrieved);
    }
}
