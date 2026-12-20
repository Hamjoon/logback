package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getTrustManagerFactory()}.
 */
public class SSLContextFactoryBean_getTrustManagerFactory_10_SBDTest {

    @Test
    public void testGetTrustManagerFactory() throws Exception {
        // 1. When no TrustManagerFactoryFactoryBean has been set, a default instance must be returned.
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        TrustManagerFactoryFactoryBean defaultFactory = bean.getTrustManagerFactory();
        assertNotNull("Default TrustManagerFactoryFactoryBean should not be null", defaultFactory);
        // The default instance should be of the expected type.
        assertTrue("Returned object must be a TrustManagerFactoryFactoryBean",
                defaultFactory instanceof TrustManagerFactoryFactoryBean);

        // 2. When a custom TrustManagerFactoryFactoryBean is supplied, the same instance must be returned.
        TrustManagerFactoryFactoryBean customFactory = Mockito.mock(TrustManagerFactoryFactoryBean.class);

        // Try to set the custom factory via a public setter if it exists; otherwise use reflection.
        try {
            // Assume a conventional setter exists.
            bean.getClass()
                .getMethod("setTrustManagerFactory", TrustManagerFactoryFactoryBean.class)
                .invoke(bean, customFactory);
        } catch (NoSuchMethodException e) {
            // Fallback to direct field injection.
            Field field = SSLContextFactoryBean.class.getDeclaredField("trustManagerFactory");
            field.setAccessible(true);
            field.set(bean, customFactory);
        }

        TrustManagerFactoryFactoryBean retrievedFactory = bean.getTrustManagerFactory();
        assertSame("The custom TrustManagerFactoryFactoryBean should be returned unchanged",
                customFactory, retrievedFactory);
    }
}
