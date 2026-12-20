package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyStoreFactoryBean#setProvider(String)}.
 */
public class KeyStoreFactoryBean_setProvider_7_SBTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Act – set a non‑null provider
        String expectedProvider = "MyCustomProvider";
        bean.setProvider(expectedProvider);

        // Assert – the private field 'provider' must contain the value we set
        Field providerField = KeyStoreFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actual = providerField.get(bean);
        assertEquals("Provider should be set to the supplied value", expectedProvider, actual);

        // Act – set a null provider
        bean.setProvider(null);

        // Assert – the field should now be null
        actual = providerField.get(bean);
        assertNull("Provider should be null after setting null", actual);
    }
}
