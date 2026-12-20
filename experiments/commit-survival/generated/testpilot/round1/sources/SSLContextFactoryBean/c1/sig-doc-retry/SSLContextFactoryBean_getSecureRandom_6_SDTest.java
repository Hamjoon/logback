package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SSLContextFactoryBean_getSecureRandom_6_SDTest {

    @Test
    public void testGetSecureRandom() {
        // Arrange – create the bean and a mock Context (required by the bean)
        SSLContextFactoryBean factoryBean = new SSLContextFactoryBean();
        Context mockContext = mock(Context.class);
        factoryBean.setContext(mockContext);

        // Act & Assert – default behaviour (no SecureRandomFactoryBean set)
        SecureRandomFactoryBean defaultRandom = factoryBean.getSecureRandom();
        assertNotNull("Default SecureRandomFactoryBean should not be null", defaultRandom);

        // Arrange – set a custom SecureRandomFactoryBean
        SecureRandomFactoryBean customRandom = mock(SecureRandomFactoryBean.class);
        factoryBean.setSecureRandom(customRandom);

        // Act – retrieve the SecureRandomFactoryBean after setting a custom one
        SecureRandomFactoryBean retrieved = factoryBean.getSecureRandom();

        // Assert – the retrieved instance must be the same as the one we set
        assertSame(
                "getSecureRandom should return the custom SecureRandomFactoryBean that was set",
                customRandom,
                retrieved
        );
    }
}
