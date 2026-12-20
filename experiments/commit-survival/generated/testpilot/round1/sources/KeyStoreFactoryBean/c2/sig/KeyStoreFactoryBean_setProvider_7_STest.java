package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class KeyStoreFactoryBean_setProvider_7_STest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String expectedProvider = "TestProvider";

        // Act
        bean.setProvider(expectedProvider);

        // Use reflection to access the private 'provider' field
        Field providerField = KeyStoreFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actualProvider = providerField.get(bean);

        // Assert that the provider was correctly stored
        assertEquals("The provider field should contain the value set via setProvider()", 
                     expectedProvider, actualProvider);

        // Additional check: setting the provider to null should result in a null field value
        bean.setProvider(null);
        Object nullProvider = providerField.get(bean);
        assertNull("The provider field should be null after setting null via setProvider()", nullProvider);
    }
}
