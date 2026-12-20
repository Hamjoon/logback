package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyStoreFactoryBean#setProvider(String)}.
 */
public class KeyStoreFactoryBean_setProvider_7_SBDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String providerName = "MyTestProvider";

        // Act – set a non‑null provider
        bean.setProvider(providerName);

        // Assert – the private field "provider" should contain the value we set
        Field providerField = KeyStoreFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actual = providerField.get(bean);
        assertEquals("Provider should be set to the given name", providerName, actual);

        // Act – set a null provider
        bean.setProvider(null);

        // Assert – the field should now be null
        Object actualNull = providerField.get(bean);
        assertNull("Provider should be null after setting null", actualNull);
    }
}
