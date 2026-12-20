package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLContextFactoryBean#getTrustManagerFactory()}.
 */
public class SSLContextFactoryBean_getTrustManagerFactory_10_SBTest {

    @Test
    public void testGetTrustManagerFactory() throws Exception {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // -----------------------------------------------------------------
        // 1. When no TrustManagerFactoryFactoryBean has been set, the method
        //    must create a new instance each time it is called.
        // -----------------------------------------------------------------
        Object tmfFirstCall = bean.getTrustManagerFactory();
        assertNotNull("First call should not return null", tmfFirstCall);
        Object tmfSecondCall = bean.getTrustManagerFactory();
        assertNotNull("Second call should not return null", tmfSecondCall);
        // The two calls must return *different* objects because a fresh
        // instance is created when the internal field is null.
        assertNotSame("Two successive calls must return different instances", tmfFirstCall, tmfSecondCall);

        // -----------------------------------------------------------------
        // 2. When a TrustManagerFactoryFactoryBean is explicitly set, the
        //    same instance must be returned.
        // -----------------------------------------------------------------
        // Create a custom TrustManagerFactoryFactoryBean instance.
        // The class is a static inner class of SSLContextFactoryBean, so we
        // instantiate it via reflection to avoid visibility issues.
        Class<?> tmfClass = Class.forName("ch.qos.logback.core.net.ssl.SSLContextFactoryBean$TrustManagerFactoryFactoryBean");
        Object customTmf = tmfClass.getDeclaredConstructor().newInstance();

        // Inject the custom instance into the bean using reflection.
        Field trustManagerFactoryField = SSLContextFactoryBean.class.getDeclaredField("trustManagerFactory");
        trustManagerFactoryField.setAccessible(true);
        trustManagerFactoryField.set(bean, customTmf);

        // Now the getter must return the exact instance we injected.
        Object tmfAfterInjection = bean.getTrustManagerFactory();
        assertSame("Getter should return the injected TrustManagerFactoryFactoryBean", customTmf, tmfAfterInjection);
    }
}
