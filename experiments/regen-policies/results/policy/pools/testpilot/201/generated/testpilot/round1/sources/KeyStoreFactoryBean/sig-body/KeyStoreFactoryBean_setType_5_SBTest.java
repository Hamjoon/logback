package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class KeyStoreFactoryBean_setType_5_SBTest {

    @Test
    public void testSetType() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Act
        bean.setType("JKS");

        // Use reflection to read the private 'type' field
        Field typeField = KeyStoreFactoryBean.class.getDeclaredField("type");
        typeField.setAccessible(true);
        Object value = typeField.get(bean);

        // Assert
        assertEquals("JKS", value);

        // Change the type again to ensure the setter updates the field
        bean.setType("PKCS12");
        Object newValue = typeField.get(bean);
        assertEquals("PKCS12", newValue);
    }
}
