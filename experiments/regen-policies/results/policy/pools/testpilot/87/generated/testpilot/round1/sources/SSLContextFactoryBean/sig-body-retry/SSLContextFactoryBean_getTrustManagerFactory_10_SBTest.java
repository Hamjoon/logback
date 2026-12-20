package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link SSLContextFactoryBean#getTrustManagerFactory()}.
 */
public class SSLContextFactoryBean_getTrustManagerFactory_10_SBTest {

    @Test
    public void testGetTrustManagerFactory() throws Exception {
        // -----------------------------------------------------------------
        // 1. When no TrustManagerFactoryFactoryBean has been set, the method
        //    must create a new instance each time it is called.
        // -----------------------------------------------------------------
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        Object tmfFirstCall = bean.getTrustManagerFactory();
        assertNotNull("First call should not return null", tmfFirstCall);
        Object tmfSecondCall = bean.getTrustManagerFactory();
        assertNotNull("Second call should not return null", tmfSecondCall);
        // The two calls must return *different* objects because a fresh
        // instance is created when the internal field is null.
        assertNotSame("Two successive calls must return different instances",
                tmfFirstCall, tmfSecondCall);

        // -----------------------------------------------------------------
        // 2. When a TrustManagerFactoryFactoryBean is explicitly set, the
        //    same instance must be returned.
        // -----------------------------------------------------------------
        // Locate the inner class that represents the TrustManagerFactory
        // factory bean.  Different Logback versions use slightly different
        // names (e.g. TrustManagerFactoryFactoryBean or TrustManagerFactoryBean)
        // and the class may be static or non‑static, so we discover it
        // reflectively.
        Class<?> tmfClass = null;
        for (Class<?> inner : SSLContextFactoryBean.class.getDeclaredClasses()) {
            String simple = inner.getSimpleName().toLowerCase();
            if (simple.contains("trustmanagerfactory")) {
                tmfClass = inner;
                break;
            }
        }
        assertNotNull("Unable to locate TrustManagerFactory inner class", tmfClass);
        tmfClass.setAccessible(true);

        // Instantiate the inner class.  If it is static we can use the no‑arg
        // constructor; otherwise we need to pass the outer bean instance.
        Object customTmf;
        if (Modifier.isStatic(tmfClass.getModifiers())) {
            customTmf = tmfClass.getDeclaredConstructor().newInstance();
        } else {
            customTmf = tmfClass.getDeclaredConstructor(SSLContextFactoryBean.class)
                               .newInstance(bean);
        }

        // Inject the custom instance into the bean using reflection.
        Field trustManagerFactoryField = SSLContextFactoryBean.class
                .getDeclaredField("trustManagerFactory");
        trustManagerFactoryField.setAccessible(true);
        trustManagerFactoryField.set(bean, customTmf);

        // Now the getter must return the exact instance we injected.
        Object tmfAfterInjection = bean.getTrustManagerFactory();
        assertSame("Getter should return the injected TrustManagerFactoryFactoryBean",
                customTmf, tmfAfterInjection);
    }
}
