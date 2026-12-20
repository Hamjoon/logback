package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getSecureRandom()}.
 */
public class SSLContextFactoryBean_getSecureRandom_6_SBDTest {

    @Test
    public void testGetSecureRandom() {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Provide a dummy ContextAware (required by many Logback beans)
        ContextAware dummyContext = Mockito.mock(ContextAware.class);
        bean.setContextAware(dummyContext);

        // -----------------------------------------------------------------
        // 1) When no SecureRandomFactoryBean has been set, a default instance
        //    must be returned.
        // -----------------------------------------------------------------
        SecureRandomFactoryBean defaultSecureRandom = bean.getSecureRandom();
        assertNotNull("Default SecureRandomFactoryBean should not be null", defaultSecureRandom);
        assertTrue("Returned object should be a SecureRandomFactoryBean",
                defaultSecureRandom instanceof SecureRandomFactoryBean);

        // -----------------------------------------------------------------
        // 2) After explicitly setting a SecureRandomFactoryBean, the same
        //    instance must be returned.
        // -----------------------------------------------------------------
        SecureRandomFactoryBean customSecureRandom = Mockito.mock(SecureRandomFactoryBean.class);
        bean.setSecureRandom(customSecureRandom);

        SecureRandomFactoryBean retrievedSecureRandom = bean.getSecureRandom();
        assertSame("The bean should return the custom SecureRandomFactoryBean that was set",
                customSecureRandom, retrievedSecureRandom);
    }
}
