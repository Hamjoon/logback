package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getTrustManagerFactory()}.
 */
public class SSLContextFactoryBean_getTrustManagerFactory_10_SBDTest {

    @Test
    public void testGetTrustManagerFactory() {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // --------------------------------------------------------------------
        // 1. Default behaviour – no TrustManagerFactoryFactoryBean has been set.
        // --------------------------------------------------------------------
        TrustManagerFactoryFactoryBean defaultFactory = bean.getTrustManagerFactory();

        // The method must never return null.
        assertNotNull("Default TrustManagerFactoryFactoryBean should not be null", defaultFactory);
        // It must be an instance of the expected type.
        assertThat("Default object should be a TrustManagerFactoryFactoryBean",
                defaultFactory, Matchers.instanceOf(TrustManagerFactoryFactoryBean.class));

        // --------------------------------------------------------------------
        // 2. When a custom TrustManagerFactoryFactoryBean is supplied, the same
        //    instance must be returned.
        // --------------------------------------------------------------------
        TrustManagerFactoryFactoryBean customFactory = new TrustManagerFactoryFactoryBean();
        bean.setTrustManagerFactory(customFactory);

        TrustManagerFactoryFactoryBean retrievedFactory = bean.getTrustManagerFactory();

        // The retrieved instance must be exactly the one we set.
        assertSame("The bean should return the custom TrustManagerFactoryFactoryBean that was set",
                customFactory, retrievedFactory);
    }
}
