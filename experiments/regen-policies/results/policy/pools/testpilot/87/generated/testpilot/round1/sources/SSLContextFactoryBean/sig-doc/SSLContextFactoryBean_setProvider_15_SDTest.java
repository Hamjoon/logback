package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLContextFactoryBean#setProvider(String)}.
 */
public class SSLContextFactoryBean_setProvider_15_SDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Act & Assert 1: set a non‑null provider name
        String providerName = "MyCustomProvider";
        bean.setProvider(providerName);

        // Use reflection to read the private 'provider' field
        Field providerField = SSLContextFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actualProvider = providerField.get(bean);
        assertEquals("Provider should be set to the supplied value", providerName, actualProvider);

        // Act & Assert 2: set a null provider name (allowed by the API)
        bean.setProvider(null);
        Object actualProviderAfterNull = providerField.get(bean);
        assertNull("Provider should be null after setting null", actualProviderAfterNull);
    }
}
