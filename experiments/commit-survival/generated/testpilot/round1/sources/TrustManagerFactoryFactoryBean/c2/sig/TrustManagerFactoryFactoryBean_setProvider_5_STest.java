package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.TrustManagerFactory;

/**
 * Tests for {@link TrustManagerFactoryFactoryBean#setProvider(String)}.
 */
public class TrustManagerFactoryFactoryBean_setProvider_5_STest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange: create the factory bean and configure it with a known provider.
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        // The default algorithm used by Logback is "SunX509". Explicitly set it to avoid
        // any environment‑specific defaults that could hide failures.
        bean.setAlgorithm("SunX509");
        // Use a standard JDK provider that is guaranteed to be present.
        bean.setProvider("SUN");

        // Act: initialise the bean (this will create the TrustManagerFactory instance).
        bean.afterPropertiesSet();
        TrustManagerFactory tmf = bean.getObject();

        // Assert: the TrustManagerFactory is not null and its provider matches the one set.
        assertNotNull("TrustManagerFactory should have been created", tmf);
        assertEquals("Provider name should match the one set via setProvider",
                     "SUN", tmf.getProvider().getName());
    }
}
