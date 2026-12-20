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

        // Access the private 'type' field via reflection
        Field typeField = KeyStoreFactoryBean.class.getDeclaredField("type");
        typeField.setAccessible(true);

        // Initially the field should be null
        assertNull("type should be null before any call to setType()", typeField.get(bean));

        // Act – set a valid type
        bean.setType("PKCS12");

        // Assert – the field now contains the supplied value
        assertEquals("type should be set to the supplied value", "PKCS12", typeField.get(bean));

        // Act – set another valid type
        bean.setType("JKS");

        // Assert – the field reflects the new value
        assertEquals("type should be updated to the new supplied value", "JKS", typeField.get(bean));

        // Act – set null (allowed by the API contract)
        bean.setType(null);

        // Assert – the field is cleared back to null
        assertNull("type should be null after setting null", typeField.get(bean));
    }
}
