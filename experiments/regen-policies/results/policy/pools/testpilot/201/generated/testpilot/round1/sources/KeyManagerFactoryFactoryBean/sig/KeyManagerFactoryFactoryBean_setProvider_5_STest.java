package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#setProvider(String)}.
 */
public class KeyManagerFactoryFactoryBean_setProvider_5_STest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // Act – set a non‑null provider name
        String providerName = "TestProvider";
        bean.setProvider(providerName);

        // Assert – the private field 'provider' must contain the value we set
        Field providerField = bean.getClass().getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actual = providerField.get(bean);
        assertEquals("Provider should be stored correctly", providerName, actual);

        // Act – set a null provider name (some implementations allow this)
        bean.setProvider(null);

        // Assert – the field should now be null
        actual = providerField.get(bean);
        assertNull("Provider should be null after setting null", actual);
    }
}
