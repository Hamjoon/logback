package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class KeyStoreFactoryBean_setType_5_SBDTest {

    @Test
    public void testSetType() throws Exception {
        // Arrange: create the bean instance
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Act: set a specific key‑store type
        String expectedType = "PKCS12";
        bean.setType(expectedType);

        // Assert: the private field 'type' must contain the value we set
        Field typeField = KeyStoreFactoryBean.class.getDeclaredField("type");
        typeField.setAccessible(true);
        String actualType = (String) typeField.get(bean);
        assertEquals("The type field should be set to the value passed to setType()", expectedType, actualType);
    }
}
