package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;

import static org.junit.Assert.*;

public class SSLContextFactoryBean_getTrustManagerFactory_10_SBTest {

    @Test
    public void testGetTrustManagerFactory() {
        // Create the bean under test
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();

        // -----------------------------------------------------------------
        // 1. When no TrustManagerFactoryFactoryBean has been set, the method
        //    should return a *new* instance each time it is called.
        // -----------------------------------------------------------------
        TrustManagerFactoryFactoryBean tmfFirstCall = sslContextFactoryBean.getTrustManagerFactory();
        assertNotNull("First call should not return null", tmfFirstCall);

        TrustManagerFactoryFactoryBean tmfSecondCall = sslContextFactoryBean.getTrustManagerFactory();
        assertNotNull("Second call should not return null", tmfSecondCall);

        // Because the internal field is still null, each call must create a new object.
        assertNotSame("Two successive calls must return distinct instances when the internal field is null",
                tmfFirstCall, tmfSecondCall);

        // -----------------------------------------------------------------
        // 2. When a TrustManagerFactoryFactoryBean is explicitly set, the
        //    same instance must be returned on subsequent calls.
        // -----------------------------------------------------------------
        TrustManagerFactoryFactoryBean customTmf = new TrustManagerFactoryFactoryBean();
        sslContextFactoryBean.setTrustManagerFactory(customTmf);

        TrustManagerFactoryFactoryBean tmfAfterSet = sslContextFactoryBean.getTrustManagerFactory();
        assertNotNull("After setting, the returned instance must not be null", tmfAfterSet);
        assertSame("The instance returned after setting must be the exact same object",
                customTmf, tmfAfterSet);
    }
}
