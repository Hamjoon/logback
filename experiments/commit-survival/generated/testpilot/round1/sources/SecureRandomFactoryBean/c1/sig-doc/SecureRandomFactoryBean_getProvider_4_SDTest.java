package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SecureRandomFactoryBean_getProvider_4_SDTest {

    @Test
    public void testGetProvider() {
        // Arrange: create a new factory bean
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // Assert the default provider is null (or empty) before any configuration
        assertThat("Default provider should be null", bean.getProvider(), Matchers.nullValue());

        // Act: set a specific provider name
        String expectedProvider = "TestProvider";
        bean.setProvider(expectedProvider);

        // Assert: the getter should return the value that was set
        assertThat("Provider should match the value set via setProvider", bean.getProvider(),
                Matchers.is(expectedProvider));
    }
}
