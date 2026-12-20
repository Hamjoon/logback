package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class KeyManagerFactoryFactoryBean_setProvider_5_SBDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String expectedProvider = "TestProvider";

        // Act – set a non‑null provider
        bean.setProvider(expectedProvider);

        // Assert – the private field 'provider' should contain the value we set
        Field providerField = KeyManagerFactoryFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actualProvider = providerField.get(bean);
        assertEquals("Provider should be set to the supplied value", expectedProvider, actualProvider);

        // Act – set a null provider
        bean.setProvider(null);

        // Assert – the field should now be null
        Object nullProvider = providerField.get(bean);
        assertNull("Provider should be null after setting null", nullProvider);
    }
}
