package ch.qos.logback.core.net.ssl;

import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SSLContextFactoryBean_getKeyManagerFactory_8_SBTest {

    @Test
    public void testGetKeyManagerFactory() throws Exception {
        // -----------------------------------------------------------------
        // 1. When no KeyManagerFactoryFactoryBean has been set, the method
        //    must return a *new* instance each time it is invoked.
        // -----------------------------------------------------------------
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        javax.net.ssl.KeyManagerFactory kmf1 = bean.getKeyManagerFactory();
        javax.net.ssl.KeyManagerFactory kmf2 = bean.getKeyManagerFactory();

        assertNotNull("First call should not return null", kmf1);
        assertNotNull("Second call should not return null", kmf2);
        // Because the internal field is still null, each call creates a fresh object
        assertNotSame("Two successive calls must return different instances", kmf1, kmf2);

        // -----------------------------------------------------------------
        // 2. After a custom KeyManagerFactoryFactoryBean is supplied via the
        //    setter, the same instance must be returned on every call.
        // -----------------------------------------------------------------
        // The inner bean class is not public, so we obtain it via reflection.
        Class<?> kmfBeanClass = Class.forName(
                "ch.qos.logback.core.net.ssl.SSLContextFactoryBean$KeyManagerFactoryFactoryBean");

        // instantiate the inner bean (it has a public no‑arg constructor)
        Object customKmfBean = kmfBeanClass.getDeclaredConstructor().newInstance();

        // invoke the setter using reflection (the setter expects the exact inner type)
        Method setter = SSLContextFactoryBean.class.getMethod("setKeyManagerFactory", kmfBeanClass);
        setter.invoke(bean, customKmfBean);

        // now the bean should delegate to the custom factory and return the same
        // KeyManagerFactory instance on each call
        javax.net.ssl.KeyManagerFactory kmf3 = bean.getKeyManagerFactory();
        javax.net.ssl.KeyManagerFactory kmf4 = bean.getKeyManagerFactory();

        assertSame("When a custom factory is set, the returned instance must be the same on each call",
                kmf3, kmf4);
    }
}
