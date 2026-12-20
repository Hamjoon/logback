package ch.qos.logback.core.net.ssl;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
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
        // 1. When no SecureRandomFactoryBean has been set, a default instance should be returned.
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        SecureRandomFactoryBean defaultRandom = bean.getSecureRandom();
        assertNotNull("Default SecureRandomFactoryBean should not be null", defaultRandom);
        // The default instance should be a fresh object (i.e., not a shared singleton).
        // We simply verify its class to be SecureRandomFactoryBean.
        assertEquals("Returned object should be of type SecureRandomFactoryBean",
                SecureRandomFactoryBean.class, defaultRandom.getClass());

        // 2. When a SecureRandomFactoryBean is explicitly set, the same instance should be returned.
        SecureRandomFactoryBean customRandom = Mockito.mock(SecureRandomFactoryBean.class);
        bean.setSecureRandom(customRandom);
        SecureRandomFactoryBean retrievedRandom = bean.getSecureRandom();
        assertSame("The bean should return the custom SecureRandomFactoryBean that was set",
                customRandom, retrievedRandom);
    }
}
