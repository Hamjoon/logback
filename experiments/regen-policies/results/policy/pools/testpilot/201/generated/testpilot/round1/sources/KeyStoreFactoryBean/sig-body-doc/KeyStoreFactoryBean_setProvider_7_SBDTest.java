package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class KeyStoreFactoryBean_setProvider_7_SBDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Act – set a non‑null provider
        bean.setProvider("MyProvider");

        // Assert – the private field 'provider' should contain the value we set
        Field providerField = KeyStoreFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        assertEquals("MyProvider", providerField.get(bean));

        // Act – set a null provider
        bean.setProvider(null);

        // Assert – the field should now be null
        assertNull(providerField.get(bean));
    }
}
