package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyStoreFactoryBean#setType(String)}.
 */
public class KeyStoreFactoryBean_setType_5_SBTest {

    @Test
    public void testSetType() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String expectedType = "PKCS12";

        // Act
        bean.setType(expectedType);

        // Assert – use reflection to read the private 'type' field
        Field typeField = KeyStoreFactoryBean.class.getDeclaredField("type");
        typeField.setAccessible(true);
        String actualType = (String) typeField.get(bean);

        assertEquals("The type field should be set to the value passed to setType()", expectedType, actualType);
    }
}
