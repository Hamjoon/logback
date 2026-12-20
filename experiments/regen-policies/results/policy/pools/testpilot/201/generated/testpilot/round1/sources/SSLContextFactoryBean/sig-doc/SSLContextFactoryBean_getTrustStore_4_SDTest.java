package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getTrustStore()}.
 */
public class SSLContextFactoryBean_getTrustStore_4_SDTest {

    @Test
    public void testGetTrustStore() {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // 1. By default no trust store is configured → should return null
        assertNull("Trust store should be null before it is set", bean.getTrustStore());

        // 2. Set a mock trust store and verify the getter returns the same instance
        KeyStoreFactoryBean mockTrustStore = Mockito.mock(KeyStoreFactoryBean.class);
        bean.setTrustStore(mockTrustStore);

        // The getter must return the exact instance we set
        assertThat("Getter should return the configured trust store",
                bean.getTrustStore(),
                Matchers.sameInstance(mockTrustStore));
    }
}
