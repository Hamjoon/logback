package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.SecureRandom;

/**
 * Tests for {@link SecureRandomFactoryBean#setProvider(String)}.
 */
public class SecureRandomFactoryBean_setProvider_5_SDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange: create the factory bean and set a known JCA provider.
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setProvider("SUN");               // "SUN" is guaranteed to exist on the JDK

        // Act: obtain the SecureRandom instance from the bean.
        // Some implementations require afterPropertiesSet() to be called; invoke it if present.
        try {
            bean.afterPropertiesSet();
        } catch (NoSuchMethodError | NoSuchMethodException ignored) {
            // ignore – the bean may not implement InitializingBean in older versions
        }
        SecureRandom random = bean.getObject();

        // Assert: the SecureRandom instance is not null and uses the requested provider.
        assertNotNull("SecureRandom instance should not be null", random);
        assertNotNull("Provider of SecureRandom should not be null", random.getProvider());
        assertEquals("Provider name should match the one set via setProvider",
                     "SUN", random.getProvider().getName());
    }
}
