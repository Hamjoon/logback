package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.SSLContextFactoryBean.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SSLContextFactoryBean#getKeyManagerFactory()}.
 */
public class SSLContextFactoryBean_getKeyManagerFactory_8_SBTest {

    @Test
    public void testGetKeyManagerFactory() {
        // Create the bean under test
        SSLContextFactoryBean sslFactoryBean = new SSLContextFactoryBean();

        // 1. When no KeyManagerFactoryFactoryBean has been set, the method should create a new one.
        KeyManagerFactoryFactoryBean defaultKmf = sslFactoryBean.getKeyManagerFactory();
        assertNotNull("Default KeyManagerFactoryFactoryBean should not be null", defaultKmf);
        assertThat("Default instance should be of the correct inner type",
                defaultKmf, instanceOf(KeyManagerFactoryFactoryBean.class));

        // 2. When a custom KeyManagerFactoryFactoryBean is supplied, the same instance must be returned.
        KeyManagerFactoryFactoryBean customKmf = new SSLContextFactoryBean.KeyManagerFactoryFactoryBean();
        // (Optionally configure the custom bean – not required for this test)
        sslFactoryBean.setKeyManagerFactory(customKmf);

        KeyManagerFactoryFactoryBean retrievedKmf = sslFactoryBean.getKeyManagerFactory();
        assertSame("The bean should return the custom KeyManagerFactoryFactoryBean that was set",
                customKmf, retrievedKmf);
    }
}
