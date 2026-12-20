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

        // -----------------------------------------------------------------
        // 1. When no KeyManagerFactoryFactoryBean has been set, the method
        //    must return a *new* default instance each time it is called.
        // -----------------------------------------------------------------
        KeyManagerFactoryFactoryBean firstCall = bean.getKeyManagerFactory();
        KeyManagerFactoryFactoryBean secondCall = bean.getKeyManagerFactory();

        assertNotNull("The default KeyManagerFactoryFactoryBean must not be null", firstCall);
        assertNotNull("The default KeyManagerFactoryFactoryBean must not be null on second call", secondCall);
        // The two instances should be different objects (the implementation creates a new one each call)
        assertNotSame("Two successive calls without a configured bean should return different instances",
                firstCall, secondCall);

        // -----------------------------------------------------------------
        // 2. When a custom KeyManagerFactoryFactoryBean is supplied via the
        //    setter, the same instance must be returned.
        // -----------------------------------------------------------------
        KeyManagerFactoryFactoryBean customFactory = new KeyManagerFactoryFactoryBean();
        bean.setKeyManagerFactory(customFactory);

        KeyManagerFactoryFactoryBean returnedFactory = bean.getKeyManagerFactory();

        assertSame("When a custom factory is set, getKeyManagerFactory must return that exact instance",
                customFactory, returnedFactory);
    }
}
