package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.ssl.TrustManagerFactory;
import java.lang.reflect.Method;

/**
 * Tests for {@link TrustManagerFactoryFactoryBean#setProvider(String)}.
 */
public class TrustManagerFactoryFactoryBean_setProvider_5_STest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange: create the factory bean and configure it with a known provider.
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        // The default algorithm used by Logback is "SunX509". Explicitly set it to avoid
        // any environment‑specific defaults that could hide failures.
        bean.setAlgorithm("SunX509");
        // Use a standard JDK provider that is guaranteed to be present.
        bean.setProvider("SUN");

        // Act: initialise the bean (if the bean provides an afterPropertiesSet method).
        try {
            Method afterProps = bean.getClass().getMethod("afterPropertiesSet");
            afterProps.invoke(bean);
        } catch (NoSuchMethodException ignored) {
            // The bean may initialise lazily; ignore if the method does not exist.
        }

        // Obtain the TrustManagerFactory instance (try the standard getObject method,
        // fall back to a possible getTrustManagerFactory method).
        TrustManagerFactory tmf;
        try {
            Method getObject = bean.getClass().getMethod("getObject");
            tmf = (TrustManagerFactory) getObject.invoke(bean);
        } catch (NoSuchMethodException e) {
            // Some versions expose the factory via a differently named accessor.
            Method getTrustMgrFactory = bean.getClass().getMethod("getTrustManagerFactory");
            tmf = (TrustManagerFactory) getTrustMgrFactory.invoke(bean);
        }

        // Assert: the TrustManagerFactory is not null and its provider matches the one set.
        assertNotNull("TrustManagerFactory should have been created", tmf);
        assertEquals("Provider name should match the one set via setProvider",
                     "SUN", tmf.getProvider().getName());
    }
}
