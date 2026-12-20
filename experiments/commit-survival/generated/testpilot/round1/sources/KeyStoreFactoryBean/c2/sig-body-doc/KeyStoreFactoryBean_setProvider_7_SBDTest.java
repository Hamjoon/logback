package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class KeyStoreFactoryBean_setProvider_7_SBDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Act – set a non‑null provider name
        String providerName = "SUN";
        bean.setProvider(providerName);

        // Assert – the private field 'provider' should contain the value we set
        Field providerField = KeyStoreFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actual = providerField.get(bean);
        assertEquals("Provider should be set to the supplied name", providerName, actual);

        // Act – set the provider to null
        bean.setProvider(null);

        // Assert – the field should now be null
        Object actualNull = providerField.get(bean);
        assertNull("Provider should be null after setting null", actualNull);
    }
}
