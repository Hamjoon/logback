package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link KeyStoreFactoryBean#setProvider(String)}.
 */
public class KeyStoreFactoryBean_setProvider_7_SDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String expectedProvider = "SUN";

        // Act
        bean.setProvider(expectedProvider);

        // Assert
        // Prefer the public getter if it exists; otherwise fall back to reflection.
        try {
            // If a getter is present, use it.
            String actual = (String) bean.getClass()
                                         .getMethod("getProvider")
                                         .invoke(bean);
            assertEquals("Provider should be stored via setProvider", expectedProvider, actual);
        } catch (NoSuchMethodException e) {
            // No public getter – inspect the private field directly.
            Field providerField = bean.getClass().getDeclaredField("provider");
            providerField.setAccessible(true);
            String actual = (String) providerField.get(bean);
            assertEquals("Provider field should contain the value set via setProvider", expectedProvider, actual);
        }
    }
}
