package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SecureRandomFactoryBean#getProvider()}.
 */
public class SecureRandomFactoryBean_getProvider_4_SBDTest {

    @Test
    public void testGetProvider() {
        // Create the bean and verify the default provider is null
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        assertNull("Default provider should be null", bean.getProvider());

        // Set a provider name and verify that getProvider returns the same value
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);
        assertThat("Provider should match the value set via setProvider()", bean.getProvider(),
                Matchers.is(expectedProvider));
    }
}
