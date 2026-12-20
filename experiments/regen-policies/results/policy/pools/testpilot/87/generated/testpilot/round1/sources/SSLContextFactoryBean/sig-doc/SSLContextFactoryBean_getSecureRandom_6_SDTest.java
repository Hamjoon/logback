package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getSecureRandom()}.
 */
public class SSLContextFactoryBean_getSecureRandom_6_SDTest {

    @Test
    public void testGetSecureRandom() {
        // Create the bean under test.
        SSLContextFactoryBean factoryBean = new SSLContextFactoryBean();

        // 1. When no SecureRandomFactoryBean has been set, a non‑null default
        //    instance must be returned.
        SecureRandomFactoryBean defaultRandom = factoryBean.getSecureRandom();
        assertNotNull("Default SecureRandomFactoryBean should not be null", defaultRandom);
        assertThat("Default SecureRandomFactoryBean should be an instance of SecureRandomFactoryBean",
                defaultRandom, instanceOf(SecureRandomFactoryBean.class));

        // 2. Setting a custom SecureRandomFactoryBean should cause the getter
        //    to return exactly that instance.
        SecureRandomFactoryBean customRandom = Mockito.mock(SecureRandomFactoryBean.class);
        factoryBean.setSecureRandom(customRandom);
        SecureRandomFactoryBean retrieved = factoryBean.getSecureRandom();
        assertSame("Getter should return the custom SecureRandomFactoryBean that was set",
                customRandom, retrieved);
    }
}
