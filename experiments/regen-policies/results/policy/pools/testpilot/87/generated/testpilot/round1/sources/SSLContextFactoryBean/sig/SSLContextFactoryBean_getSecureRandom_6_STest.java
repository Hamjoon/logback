package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getSecureRandom()}.
 */
public class SSLContextFactoryBean_getSecureRandom_6_STest {

    @Test
    public void testGetSecureRandom() {
        // Create the bean under test
        SSLContextFactoryBean factoryBean = new SSLContextFactoryBean();

        // 1. Verify that the default SecureRandomFactoryBean is created lazily and is not null
        SecureRandomFactoryBean defaultRandom = factoryBean.getSecureRandom();
        assertNotNull("Default SecureRandomFactoryBean should not be null", defaultRandom);

        // 2. Verify that a custom SecureRandomFactoryBean can be injected and retrieved
        SecureRandomFactoryBean customRandom = Mockito.mock(SecureRandomFactoryBean.class);
        // Assuming a standard setter exists; if not, use reflection as a fallback
        try {
            factoryBean.getClass()
                       .getMethod("setSecureRandom", SecureRandomFactoryBean.class)
                       .invoke(factoryBean, customRandom);
        } catch (Exception e) {
            fail("Failed to set custom SecureRandomFactoryBean via reflection: " + e);
        }

        SecureRandomFactoryBean retrievedRandom = factoryBean.getSecureRandom();
        assertSame("The retrieved SecureRandomFactoryBean should be the one that was set",
                   customRandom, retrievedRandom);
    }
}
