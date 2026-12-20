package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests for {@link SecureRandomFactoryBean#getProvider()}.
 */
public class SecureRandomFactoryBean_getProvider_4_SBTest {

    @Test
    public void testGetProvider() throws Exception {
        // Create a fresh bean instance.
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // By default the provider should be {@code null}.
        assertNull("Provider should be null before any configuration", bean.getProvider());

        // Use reflection to set the private 'provider' field – this works even if a
        // public setter is not present.
        Field providerField = SecureRandomFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        String expectedProvider = "MySecureProvider";
        providerField.set(bean, expectedProvider);

        // Verify that the getter returns the value we injected.
        assertEquals("Getter should return the value set via reflection", expectedProvider, bean.getProvider());

        // Also demonstrate a Hamcrest style assertion.
        assertThat("Getter should match the expected provider", bean.getProvider(), Matchers.is(expectedProvider));
    }
}
