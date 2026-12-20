package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyStoreFactoryBean#setType(String)}.
 */
public class KeyStoreFactoryBean_setType_5_SBDTest {

    @Test
    public void testSetType() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        // Verify the default state (type should be null before any call)
        Field typeField = KeyStoreFactoryBean.class.getDeclaredField("type");
        typeField.setAccessible(true);
        assertNull("Initial type should be null", typeField.get(bean));

        // Act
        String expectedType = "PKCS12";
        bean.setType(expectedType);

        // Assert
        Object actual = typeField.get(bean);
        assertEquals("The type field should be set to the value passed to setType()", expectedType, actual);
    }
}
