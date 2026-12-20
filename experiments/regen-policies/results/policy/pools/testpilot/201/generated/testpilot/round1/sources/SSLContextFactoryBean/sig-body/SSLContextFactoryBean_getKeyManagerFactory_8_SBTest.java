package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLContextFactoryBean_getKeyManagerFactory_8_SBTest {

    @Test
    public void testGetKeyManagerFactory() {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // 1. When no KeyManagerFactoryFactoryBean has been set, a new instance should be returned
        SSLContextFactoryBean.KeyManagerFactoryFactoryBean kmf1 = bean.getKeyManagerFactory();
        assertNotNull("Returned KeyManagerFactoryFactoryBean should not be null", kmf1);
        assertThat(kmf1, instanceOf(SSLContextFactoryBean.KeyManagerFactoryFactoryBean.class));

        // A second call should produce a *different* instance because the field is still null
        SSLContextFactoryBean.KeyManagerFactoryFactoryBean kmf2 = bean.getKeyManagerFactory();
        assertNotSame("Two calls with a null internal field should return different instances",
                kmf1, kmf2);

        // 2. When a KeyManagerFactoryFactoryBean is explicitly set, the same instance must be returned
        SSLContextFactoryBean.KeyManagerFactoryFactoryBean customKmf = new SSLContextFactoryBean.KeyManagerFactoryFactoryBean();
        bean.setKeyManagerFactory(customKmf);

        SSLContextFactoryBean.KeyManagerFactoryFactoryBean kmfFromBean = bean.getKeyManagerFactory();
        assertSame("When a KeyManagerFactoryFactoryBean is set, getKeyManagerFactory should return that exact instance",
                customKmf, kmfFromBean);
    }
}
