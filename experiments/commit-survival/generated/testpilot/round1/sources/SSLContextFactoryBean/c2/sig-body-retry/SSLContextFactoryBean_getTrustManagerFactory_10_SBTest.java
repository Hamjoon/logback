package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getTrustManagerFactory()}.
 *
 * The method has two distinct behaviours:
 * <ul>
 *   <li>If the {@code trustManagerFactory} property is {@code null},
 *       a new {@link SSLContextFactoryBean.TrustManagerFactoryFactoryBean} instance is created
 *       and returned on each call.</li>
 *   <li>If the property has been set (via the public setter), the same
 *       instance is returned.</li>
 * </ul>
 */
public class SSLContextFactoryBean_getTrustManagerFactory_10_SBTest {

    @Test
    public void testGetTrustManagerFactory() {
        // -----------------------------------------------------------------
        // 1. Default behaviour – property not set (null)
        // -----------------------------------------------------------------
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // First call – should create a new TrustManagerFactoryFactoryBean
        SSLContextFactoryBean.TrustManagerFactoryFactoryBean tmf1 = bean.getTrustManagerFactory();
        assertNotNull("The returned TrustManagerFactoryFactoryBean must not be null", tmf1);

        // Second call – because the internal field is still null, a *different*
        // instance must be created.
        SSLContextFactoryBean.TrustManagerFactoryFactoryBean tmf2 = bean.getTrustManagerFactory();
        assertNotNull("The second returned TrustManagerFactoryFactoryBean must not be null", tmf2);
        assertNotSame(
                "Two consecutive calls should return different instances when the property is null",
                tmf1, tmf2);

        // -----------------------------------------------------------------
        // 2. Behaviour after the property has been set
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        SSLContextFactoryBean.TrustManagerFactoryFactoryBean mockTmf =
                Mockito.mock(SSLContextFactoryBean.TrustManagerFactoryFactoryBean.class);

        // The bean provides a public setter – we use it to inject the mock.
        bean.setTrustManagerFactory(mockTmf);

        // Now the getter must return exactly the instance we set.
        SSLContextFactoryBean.TrustManagerFactoryFactoryBean tmfFromGetter = bean.getTrustManagerFactory();
        assertSame(
                "When the trustManagerFactory property is set, the getter must return the same instance",
                mockTmf, tmfFromGetter);
    }
}
