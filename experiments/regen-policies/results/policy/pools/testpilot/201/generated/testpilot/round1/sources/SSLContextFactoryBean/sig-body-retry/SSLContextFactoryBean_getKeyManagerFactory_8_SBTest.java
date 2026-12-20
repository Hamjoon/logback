package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLContextFactoryBean_getKeyManagerFactory_8_SBTest {

    @Test
    public void testGetKeyManagerFactory() {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // 1. When no KeyManagerFactory has been set, a new instance should be returned
        SSLContextFactoryBean.KeyManagerFactoryBean kmf1 = bean.getKeyManagerFactory();
        assertNotNull("Returned KeyManagerFactory should not be null", kmf1);
        assertThat(kmf1, instanceOf(SSLContextFactoryBean.KeyManagerFactoryBean.class));

        // A second call should produce a *different* instance because the field is still null
        SSLContextFactoryBean.KeyManagerFactoryBean kmf2 = bean.getKeyManagerFactory();
        assertNotSame(
                "Two calls with a null internal field should return different instances",
                kmf1, kmf2);

        // 2. When a KeyManagerFactory is explicitly set, the same instance must be returned
        SSLContextFactoryBean.KeyManagerFactoryBean customKmf = new SSLContextFactoryBean.KeyManagerFactoryBean();
        bean.setKeyManagerFactory(customKmf);

        SSLContextFactoryBean.KeyManagerFactoryBean kmfFromBean = bean.getKeyManagerFactory();
        assertSame(
                "When a KeyManagerFactory is set, getKeyManagerFactory should return that exact instance",
                customKmf, kmfFromBean);
    }
}
