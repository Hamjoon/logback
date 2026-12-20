package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getType_4_SDTest {

    @Test
    public void testGetType() {
        // When no type is configured, the default type defined in SSL should be returned
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        assertEquals("Default key store type should be SSL.DEFAULT_KEYSTORE_TYPE",
                SSL.DEFAULT_KEYSTORE_TYPE, bean.getType());

        // Configure a custom key store type and verify that getType returns it
        String customType = "PKCS12";
        bean.setType(customType);
        assertEquals("Custom key store type should be returned after being set",
                customType, bean.getType());
    }
}
