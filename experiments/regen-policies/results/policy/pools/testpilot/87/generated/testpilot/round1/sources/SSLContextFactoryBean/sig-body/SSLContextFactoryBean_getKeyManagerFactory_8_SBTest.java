package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.SSLContextFactoryBean.KeyManagerFactoryFactoryBean;
import org.junit.Test;

import static org.junit.Assert.*;

public class SSLContextFactoryBean_getKeyManagerFactory_8_SBTest {

    @Test
    public void testGetKeyManagerFactory() {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // -----------------------------------------------------------------
        // 1. When no KeyManagerFactoryFactoryBean has been set, the method
        //    must return a *new* instance each time it is invoked.
        // -----------------------------------------------------------------
        KeyManagerFactoryFactoryBean kmf1 = bean.getKeyManagerFactory();
        KeyManagerFactoryFactoryBean kmf2 = bean.getKeyManagerFactory();

        assertNotNull("First call should not return null", kmf1);
        assertNotNull("Second call should not return null", kmf2);
        // Because the internal field is still null, each call creates a fresh object
        assertNotSame("Two successive calls must return different instances", kmf1, kmf2);

        // -----------------------------------------------------------------
        // 2. After a custom KeyManagerFactoryFactoryBean is supplied via the
        //    setter, the same instance must be returned on every call.
        // -----------------------------------------------------------------
        KeyManagerFactoryFactoryBean customKmf = new SSLContextFactoryBean.KeyManagerFactoryFactoryBean();
        bean.setKeyManagerFactory(customKmf);

        KeyManagerFactoryFactoryBean kmf3 = bean.getKeyManagerFactory();
        KeyManagerFactoryFactoryBean kmf4 = bean.getKeyManagerFactory();

        assertSame("When a custom factory is set, the returned instance must be the same as the one set",
                customKmf, kmf3);
        assertSame("Subsequent calls must keep returning the same custom instance",
                customKmf, kmf4);
    }
}
