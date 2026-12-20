package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SSLContextFactoryBean_getTrustManagerFactory_10_SBDTest {

    @Test
    public void testGetTrustManagerFactory() throws Exception {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // -----------------------------------------------------------------
        // 1. Verify the default behaviour (no TrustManagerFactory set)
        // -----------------------------------------------------------------
        TrustManagerFactoryFactoryBean defaultFactory = bean.getTrustManagerFactory();
        assertNotNull("Default TrustManagerFactoryFactoryBean should not be null", defaultFactory);
        assertTrue("Default instance should be of type TrustManagerFactoryFactoryBean",
                defaultFactory instanceof TrustManagerFactoryFactoryBean);

        // -----------------------------------------------------------------
        // 2. Verify that a user‑supplied TrustManagerFactoryFactoryBean is returned
        // -----------------------------------------------------------------
        TrustManagerFactoryFactoryBean customFactory = new TrustManagerFactoryFactoryBean();

        // The SSLContextFactoryBean does not expose a public setter for the
        // 'trustManagerFactory' field, so we set it via reflection.
        Field trustMgrField = SSLContextFactoryBean.class.getDeclaredField("trustManagerFactory");
        trustMgrField.setAccessible(true);
        trustMgrField.set(bean, customFactory);

        TrustManagerFactoryFactoryBean returnedFactory = bean.getTrustManagerFactory();
        assertSame("The bean should return the custom TrustManagerFactoryFactoryBean that was set",
                customFactory, returnedFactory);
    }
}
