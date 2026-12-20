package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

public class SecureRandomFactoryBean_setProvider_5_SBTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange: create the bean and obtain the private 'provider' field via reflection
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        Field providerField = SecureRandomFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);

        // Pre‑condition: the provider should be null before any call
        assertNull("Provider should be null initially", providerField.get(bean));

        // Act 1: set a non‑null provider name
        String expectedProvider = "MyProvider";
        bean.setProvider(expectedProvider);

        // Assert 1: the private field now holds the expected value
        assertEquals("Provider should be set to the supplied value", expectedProvider,
                providerField.get(bean));

        // Act 2: set the provider to null
        bean.setProvider(null);

        // Assert 2: the private field should be null again
        assertNull("Provider should be null after setting null", providerField.get(bean));
    }
}
