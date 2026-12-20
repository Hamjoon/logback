package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyStoreFactoryBean#setType(String)}.
 */
public class KeyStoreFactoryBean_setType_5_STest {

    @Test
    public void testSetType() throws Exception {
        // Arrange: create a fresh bean instance
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Act: set a non‑default keystore type
        String expectedType = "PKCS12";
        bean.setType(expectedType);

        // Assert: the private 'type' field now holds the value we set
        Field typeField = KeyStoreFactoryBean.class.getDeclaredField("type");
        typeField.setAccessible(true);
        String actualType = (String) typeField.get(bean);
        assertEquals("The type field should be updated by setType()", expectedType, actualType);
    }
}
