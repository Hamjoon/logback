package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getTrustManagerFactory()}.
 */
public class SSLContextFactoryBean_getTrustManagerFactory_10_STest {

    @Test
    public void testGetTrustManagerFactory() {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // 1. By default the trust manager factory should be non‑null (a default instance is created)
        assertThat("Default trustManagerFactory should not be null",
                bean.getTrustManagerFactory(), notNullValue());

        // 2. Set a mock TrustManagerFactoryFactoryBean and verify the getter returns it
        TrustManagerFactoryFactoryBean mockTmf = Mockito.mock(TrustManagerFactoryFactoryBean.class);
        bean.setTrustManagerFactory(mockTmf);

        assertThat("Getter should return the instance that was set",
                bean.getTrustManagerFactory(), sameInstance(mockTmf));
    }
}
