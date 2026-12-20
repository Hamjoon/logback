package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class KeyStoreFactoryBean_getProvider_6_SBTest {

    @Test
    public void testGetProvider() throws Exception {
        // Create the bean and verify the default provider is null
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        assertNull("Default provider should be null", bean.getProvider());

        // Use reflection to set the private 'provider' field
        String expectedProvider = "TestProvider";
        Field providerField = KeyStoreFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        providerField.set(bean, expectedProvider);

        // Verify that getProvider returns the value we set
        assertEquals("Provider should match the value set via reflection",
                     expectedProvider, bean.getProvider());
    }
}
