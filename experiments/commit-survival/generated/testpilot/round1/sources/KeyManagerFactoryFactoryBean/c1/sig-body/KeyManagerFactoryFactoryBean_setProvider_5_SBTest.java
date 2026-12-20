package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class KeyManagerFactoryFactoryBean_setProvider_5_SBTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // Act
        bean.setProvider("MyProvider");

        // Use reflection to access the private 'provider' field
        Field providerField = KeyManagerFactoryFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actualProvider = providerField.get(bean);

        // Assert
        assertEquals("MyProvider", actualProvider);

        // Additional check: setting to null should store null
        bean.setProvider(null);
        Object nullProvider = providerField.get(bean);
        assertNull(nullProvider);
    }
}
