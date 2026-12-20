package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getType_4_SBDTest {

    @Test
    public void testGetType() {
        // Arrange: create a fresh bean with no type configured
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Act & Assert: when no type is set, the default from SSL should be returned
        assertEquals("When type is not configured, the default key store type must be returned",
                SSL.DEFAULT_KEYSTORE_TYPE, bean.getType());

        // Arrange: configure a custom type
        String customType = "PKCS12";
        bean.setType(customType);

        // Act & Assert: the getter must now return the configured value
        assertEquals("When a type is configured, the same value must be returned",
                customType, bean.getType());
    }
}
