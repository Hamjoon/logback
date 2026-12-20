package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link SSLContextFactoryBean#setTrustManagerFactory(TrustManagerFactoryFactoryBean)}.
 * The test verifies that the supplied {@code TrustManagerFactoryFactoryBean} instance is
 * stored correctly inside the {@code SSLContextFactoryBean}. It also checks that a {@code null}
 * argument clears the previously stored reference.
 */
public class SSLContextFactoryBean_setTrustManagerFactory_11_SBDTest {

    @Test
    public void testSetTrustManagerFactory() throws Exception {
        // Arrange
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        TrustManagerFactoryFactoryBean mockFactory = new TrustManagerFactoryFactoryBean();

        // Act – set a non‑null factory
        bean.setTrustManagerFactory(mockFactory);

        // Assert – the private field must now reference the same instance
        Field f = SSLContextFactoryBean.class.getDeclaredField("trustManagerFactory");
        f.setAccessible(true);
        Object stored = f.get(bean);
        assertSame("The trustManagerFactory field should contain the instance passed to setTrustManagerFactory",
                mockFactory, stored);

        // Act – set null to clear the reference
        bean.setTrustManagerFactory(null);

        // Assert – the field should now be null
        Object cleared = f.get(bean);
        assertNull("The trustManagerFactory field should be null after setting null", cleared);
    }
}
