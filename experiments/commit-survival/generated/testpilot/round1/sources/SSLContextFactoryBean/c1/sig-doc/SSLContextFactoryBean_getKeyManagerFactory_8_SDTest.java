package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getKeyManagerFactory()}.
 */
public class SSLContextFactoryBean_getKeyManagerFactory_8_SDTest {

    @Test
    public void testGetKeyManagerFactory() {
        // Arrange – create a bean with a mocked ContextAware (required for internal logging)
        ContextAware mockContext = Mockito.mock(ContextAware.class);
        SSLContextFactoryBean sslBean = new SSLContextFactoryBean();
        sslBean.setContext(mockContext);

        // Act – retrieve the default KeyManagerFactoryFactoryBean (no explicit configuration)
        KeyManagerFactoryFactoryBean defaultKmf = sslBean.getKeyManagerFactory();

        // Assert – a non‑null default instance is returned and it is of the expected type
        assertNotNull("Default KeyManagerFactoryFactoryBean should not be null", defaultKmf);
        assertThat(defaultKmf, instanceOf(KeyManagerFactoryFactoryBean.class));

        // Arrange – set a custom KeyManagerFactoryFactoryBean
        KeyManagerFactoryFactoryBean customKmf = Mockito.mock(KeyManagerFactoryFactoryBean.class);
        sslBean.setKeyManagerFactory(customKmf);

        // Act – retrieve the bean after explicit configuration
        KeyManagerFactoryFactoryBean retrievedKmf = sslBean.getKeyManagerFactory();

        // Assert – the retrieved bean should be the same instance that was set
        assertSame("The bean returned after setting should be the same instance", customKmf, retrievedKmf);
    }
}
