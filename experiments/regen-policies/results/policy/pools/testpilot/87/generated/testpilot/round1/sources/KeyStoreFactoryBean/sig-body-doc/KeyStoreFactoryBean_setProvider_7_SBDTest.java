package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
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

        // Act – set a non‑null provider
        String expectedProvider = "MyCustomProvider";
        bean.setProvider(expectedProvider);

        // Assert – verify the private field was updated
        Field providerField = KeyStoreFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actualProvider = providerField.get(bean);
        assertEquals("Provider should be set to the value passed to setProvider()", expectedProvider, actualProvider);

        // Act – set a null provider
        bean.setProvider(null);

        // Assert – verify the field is now null
        Object nullProvider = providerField.get(bean);
        assertNull("Provider should be null after setting null", nullProvider);
    }
}
