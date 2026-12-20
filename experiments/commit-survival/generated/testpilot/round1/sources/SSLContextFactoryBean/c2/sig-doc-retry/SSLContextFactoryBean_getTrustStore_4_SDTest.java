package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLContextFactoryBean_getTrustStore_4_SDTest {

    @Test
    public void testGetTrustStore() {
        // Arrange: create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // The bean requires a Context; provide a mock to avoid NPEs
        Context mockContext = Mockito.mock(Context.class);
        bean.setContext(mockContext);

        // Initially no trust store should be configured
        assertThat("Trust store should be null before configuration", bean.getTrustStore(), nullValue());

        // Act: set a mock trust store
        KeyStoreFactoryBean mockTrustStore = Mockito.mock(KeyStoreFactoryBean.class);
        bean.setTrustStore(mockTrustStore);

        // Assert: the getter returns the exact instance that was set
        assertThat("Getter should return the configured trust store", bean.getTrustStore(),
                sameInstance(mockTrustStore));
    }
}
