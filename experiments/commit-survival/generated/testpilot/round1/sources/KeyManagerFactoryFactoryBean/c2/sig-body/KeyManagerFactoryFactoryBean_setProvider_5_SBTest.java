package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class KeyManagerFactoryFactoryBean_setProvider_5_SBTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // Act – set a non‑null provider
        String expectedProvider = "MyCustomProvider";
        bean.setProvider(expectedProvider);

        // Assert – the private field 'provider' should contain the value we set
        Field providerField = KeyManagerFactoryFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actualProvider = providerField.get(bean);
        assertEquals("Provider should be set to the value passed to setProvider()", expectedProvider, actualProvider);

        // Act – set a null provider
        bean.setProvider(null);

        // Assert – the field should now be null
        Object nullProvider = providerField.get(bean);
        assertNull("Provider should be null after setting null", nullProvider);
    }
}
