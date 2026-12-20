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
        // Create the bean
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // 1. Set a non‑null provider and verify the internal state
        String providerName = "SUN";
        bean.setProvider(providerName);

        // Use reflection to read the private 'provider' field
        Field providerField = KeyStoreFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actualProvider = providerField.get(bean);
        assertEquals("Provider should be set to the supplied value", providerName, actualProvider);

        // 2. Set the provider to null and verify that the field is cleared
        bean.setProvider(null);
        Object clearedProvider = providerField.get(bean);
        assertNull("Provider should be null after setting null", clearedProvider);
    }
}
