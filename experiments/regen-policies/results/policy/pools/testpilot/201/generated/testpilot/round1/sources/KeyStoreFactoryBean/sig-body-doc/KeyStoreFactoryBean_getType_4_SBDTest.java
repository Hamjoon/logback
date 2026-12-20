package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getType_4_SBDTest {

    @Test
    public void testGetType() {
        // Create a bean without configuring a type.
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // When no type is set, the default key store type defined in SSL should be returned.
        assertEquals("When type is null, getType() should return SSL.DEFAULT_KEYSTORE_TYPE",
                SSL.DEFAULT_KEYSTORE_TYPE, bean.getType());

        // Configure a custom type and verify that getType() returns the configured value.
        String customType = "PKCS12";
        bean.setType(customType);
        assertEquals("When a custom type is set, getType() should return that value",
                customType, bean.getType());
    }
}
