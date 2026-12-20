package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getSecureRandom()}.
 */
public class SSLContextFactoryBean_getSecureRandom_6_STest {

    @Test
    public void testGetSecureRandom() {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // 1. Verify that the default SecureRandomFactoryBean is non‑null
        SecureRandomFactoryBean defaultSecureRandom = bean.getSecureRandom();
        assertNotNull("The default SecureRandomFactoryBean should not be null", defaultSecureRandom);

        // 2. Replace the SecureRandomFactoryBean with a mock and verify that the getter returns the same instance
        SecureRandomFactoryBean mockSecureRandom = Mockito.mock(SecureRandomFactoryBean.class);
        bean.setSecureRandom(mockSecureRandom);

        SecureRandomFactoryBean retrievedSecureRandom = bean.getSecureRandom();
        assertThat("The SecureRandomFactoryBean returned by getSecureRandom() should be the one that was set",
                retrievedSecureRandom, Matchers.sameInstance(mockSecureRandom));
    }
}
