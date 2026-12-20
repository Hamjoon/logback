package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getSecureRandom()}.
 */
public class SSLContextFactoryBean_getSecureRandom_6_SBDTest {

    @Test
    public void testGetSecureRandom() {
        // Create a bean with no SecureRandomFactoryBean configured.
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // The default behaviour should return a non‑null SecureRandomFactoryBean instance.
        SecureRandomFactoryBean defaultSecureRandom = bean.getSecureRandom();
        assertNotNull("Default SecureRandomFactoryBean should not be null", defaultSecureRandom);
        // The default instance should be of the expected type.
        assertTrue("Default instance should be a SecureRandomFactoryBean",
                defaultSecureRandom instanceof SecureRandomFactoryBean);

        // Now configure a custom SecureRandomFactoryBean and verify that the same instance is returned.
        SecureRandomFactoryBean customSecureRandom = Mockito.mock(SecureRandomFactoryBean.class);
        bean.setSecureRandom(customSecureRandom);
        SecureRandomFactoryBean retrieved = bean.getSecureRandom();
        assertSame("When a SecureRandomFactoryBean is set, getSecureRandom should return that exact instance",
                customSecureRandom, retrieved);
    }
}
