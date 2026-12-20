package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.SSLContextFactoryBean.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getTrustManagerFactory()}.
 */
public class SSLContextFactoryBean_getTrustManagerFactory_10_SBTest {

    @Test
    public void testGetTrustManagerFactory() {
        // -----------------------------------------------------------------
        // 1. When no TrustManagerFactoryFactoryBean has been set, a new
        //    instance must be created on each call.
        // -----------------------------------------------------------------
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        TrustManagerFactoryFactoryBean tmf1 = bean.getTrustManagerFactory();
        TrustManagerFactoryFactoryBean tmf2 = bean.getTrustManagerFactory();

        assertNotNull("Factory should never be null", tmf1);
        assertNotNull("Factory should never be null", tmf2);
        // Two successive calls must return *different* objects when the
        // internal field is still null.
        assertThat(tmf1, not(sameInstance(tmf2)));
        assertThat(tmf1, instanceOf(TrustManagerFactoryFactoryBean.class));

        // -----------------------------------------------------------------
        // 2. When a TrustManagerFactoryFactoryBean is explicitly set, the
        //    same instance must be returned.
        // -----------------------------------------------------------------
        TrustManagerFactoryFactoryBean mockTmf = Mockito.mock(TrustManagerFactoryFactoryBean.class);
        bean.setTrustManagerFactory(mockTmf);

        TrustManagerFactoryFactoryBean tmf3 = bean.getTrustManagerFactory();

        assertThat("Returned instance must be the one that was set", tmf3, sameInstance(mockTmf));
    }
}
