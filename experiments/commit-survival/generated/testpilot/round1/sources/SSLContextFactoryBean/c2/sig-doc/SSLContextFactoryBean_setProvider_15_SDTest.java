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

        // Act – set a non‑null provider name
        String providerName = "MyTestProvider";
        bean.setProvider(providerName);

        // Assert – the private field 'provider' must contain the supplied value
        Field providerField = SSLContextFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actual = providerField.get(bean);
        assertEquals("Provider should be stored correctly", providerName, actual);

        // Act – set a null provider name (reset)
        bean.setProvider(null);

        // Assert – the field should now be null
        Object afterReset = providerField.get(bean);
        assertNull("Provider should be null after resetting with null", afterReset);
    }
}
