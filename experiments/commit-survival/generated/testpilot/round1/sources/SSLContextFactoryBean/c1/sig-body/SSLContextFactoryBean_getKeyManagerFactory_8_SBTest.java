package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLContextFactoryBean#getKeyManagerFactory()}.
 */
public class SSLContextFactoryBean_getKeyManagerFactory_8_SBTest {

    @Test
    public void testGetKeyManagerFactory() throws Exception {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // -----------------------------------------------------------------
        // 1. When no KeyManagerFactoryFactoryBean has been set, the method
        //    must create a new instance.
        // -----------------------------------------------------------------
        Object firstResult = bean.getKeyManagerFactory();
        assertNotNull("The returned KeyManagerFactoryFactoryBean should not be null", firstResult);
        assertTrue("The returned object should be an instance of KeyManagerFactoryFactoryBean",
                firstResult instanceof KeyManagerFactoryFactoryBean);

        // -----------------------------------------------------------------
        // 2. When a KeyManagerFactoryFactoryBean is already present, the same
        //    instance must be returned.
        // -----------------------------------------------------------------
        // Create a mock to act as the pre‑configured factory.
        KeyManagerFactoryFactoryBean mockFactory = Mockito.mock(KeyManagerFactoryFactoryBean.class);

        // Inject the mock into the bean via reflection (the field is private).
        Field field = SSLContextFactoryBean.class.getDeclaredField("keyManagerFactory");
        field.setAccessible(true);
        field.set(bean, mockFactory);

        // Retrieve the factory again and verify that the exact mock instance is returned.
        Object secondResult = bean.getKeyManagerFactory();
        assertSame("When a factory is already set, getKeyManagerFactory() must return that exact instance",
                mockFactory, secondResult);
    }
}
