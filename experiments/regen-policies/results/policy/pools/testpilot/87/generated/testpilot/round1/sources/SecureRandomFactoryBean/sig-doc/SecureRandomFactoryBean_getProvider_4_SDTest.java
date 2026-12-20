package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SecureRandomFactoryBean#getProvider()}.
 */
public class SecureRandomFactoryBean_getProvider_4_SDTest {

    @Test
    public void testGetProvider() {
        // Arrange: create a new factory bean
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // Assert: default provider should be null
        assertThat("Default provider should be null", bean.getProvider(),
                Matchers.nullValue());

        // Act: set a specific provider name
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);

        // Assert: getter should return the value that was set
        assertThat("Provider should match the value set via setProvider",
                bean.getProvider(), Matchers.equalTo(expectedProvider));
    }
}
