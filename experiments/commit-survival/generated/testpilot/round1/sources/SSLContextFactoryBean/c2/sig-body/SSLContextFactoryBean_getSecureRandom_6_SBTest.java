package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SSLContextFactoryBean#getSecureRandom()}.
 */
public class SSLContextFactoryBean_getSecureRandom_6_SBTest {

    @Test
    public void testGetSecureRandom() throws Exception {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // 1. When no SecureRandomFactoryBean has been set, a new instance should be created
        SecureRandomFactoryBean defaultRandom = bean.getSecureRandom();
        assertNotNull("Default SecureRandomFactoryBean should not be null", defaultRandom);
        assertThat("Default SecureRandomFactoryBean should be of the correct type",
                defaultRandom, instanceOf(SecureRandomFactoryBean.class));

        // 2. When a SecureRandomFactoryBean is explicitly set, the same instance must be returned
        SecureRandomFactoryBean customRandom = Mockito.mock(SecureRandomFactoryBean.class);

        // Use reflection to inject the mock into the private 'secureRandom' field
        Field secureRandomField = SSLContextFactoryBean.class.getDeclaredField("secureRandom");
        secureRandomField.setAccessible(true);
        secureRandomField.set(bean, customRandom);

        // Verify that getSecureRandom now returns the injected mock
        SecureRandomFactoryBean returnedRandom = bean.getSecureRandom();
        assertSame("The bean should return the explicitly set SecureRandomFactoryBean",
                customRandom, returnedRandom);
    }
}
