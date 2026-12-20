package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getType_4_SBTest {

    @Test
    public void testGetType() {
        // Arrange: create a bean with no explicit type set
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Act & Assert: when type is null the default should be returned
        assertEquals("When type is null, the default keystore type should be used",
                SSL.DEFAULT_KEYSTORE_TYPE, bean.getType());

        // Arrange: set a custom type
        String customType = "PKCS12";
        bean.setType(customType);

        // Act & Assert: the getter should now return the custom value
        assertEquals("When a custom type is set, getType() should return it",
                customType, bean.getType());
    }
}
