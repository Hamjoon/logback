package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getSecureRandom()}.
 */
public class SSLContextFactoryBean_getSecureRandom_6_SDTest {

    @Test
    public void testGetSecureRandom() {
        // Arrange – create the bean and a mock ContextAware (required by the bean)
        SSLContextFactoryBean factoryBean = new SSLContextFactoryBean();
        ContextAware mockContext = Mockito.mock(ContextAware.class);
        factoryBean.setContextAware(mockContext);

        // Act – obtain the SecureRandomFactoryBean when none has been set
        SecureRandomFactoryBean defaultSecureRandom = factoryBean.getSecureRandom();

        // Assert – a non‑null default instance is returned
        assertNotNull("Default SecureRandomFactoryBean should not be null", defaultSecureRandom);
        assertEquals("Default instance should be of type SecureRandomFactoryBean",
                SecureRandomFactoryBean.class, defaultSecureRandom.getClass());

        // Arrange – set a custom SecureRandomFactoryBean
        SecureRandomFactoryBean customSecureRandom = new SecureRandomFactoryBean();
        factoryBean.setSecureRandom(customSecureRandom);

        // Act – retrieve the SecureRandomFactoryBean after setting a custom one
        SecureRandomFactoryBean retrievedSecureRandom = factoryBean.getSecureRandom();

        // Assert – the same instance that was set is returned
        assertSame("The SecureRandomFactoryBean returned should be the one that was set",
                customSecureRandom, retrievedSecureRandom);
    }
}
