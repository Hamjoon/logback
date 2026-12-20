package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class KeyStoreFactoryBean_setProvider_7_SBTest {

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

        // Assert
        assertNotNull("Provider field should not be null after setProvider", actualProvider);
        assertEquals("Provider field should contain the value passed to setProvider",
                expectedProvider, actualProvider);
    }
}
